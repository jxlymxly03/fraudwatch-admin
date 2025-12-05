package com.melly.fraudwatch.auth;

import java.time.OffsetDateTime;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

import com.melly.fraudwatch.audit.KafkaAuditProducer;
import com.melly.fraudwatch.fraud.IpGeoService;
import com.melly.fraudwatch.fraud.SuspiciousLoginEvaluator;
import com.melly.fraudwatch.model.LoginEvent;
import com.melly.fraudwatch.model.User;
import com.melly.fraudwatch.persistence.LoginEventDao;
import com.melly.fraudwatch.util.IpAddressUtils;

public class LogoutAction extends Action {

    private final LoginEventDao loginEventDao = new LoginEventDao();

    @Override
    public ActionForward execute(ActionMapping mapping,
                                 ActionForm form,
                                 HttpServletRequest request,
                                 HttpServletResponse response) throws Exception {

        HttpSession session = request.getSession(false);
        User user = null;
        if (session != null) {
            user = (User) session.getAttribute("loggedInUser");
        }

        if (user != null) {
            String ip = IpAddressUtils.getClientIp(request);
            boolean suspicious = SuspiciousLoginEvaluator.isIpOutsideContinentalUs(ip);
            IpGeoService.GeoResult geo = IpGeoService.lookup(ip);
            String countryCode = geo != null ? geo.getCountryCode() : null;
            String region = geo != null ? geo.getRegion() : null;

            // Persist logout event
            LoginEvent evt = new LoginEvent();
            evt.setUsername(user.getUsername());
            evt.setEventType("LOGOUT");
            evt.setTimestamp(OffsetDateTime.now());
            evt.setIp(ip);
            evt.setCountryCode(countryCode);
            evt.setRegion(region);
            evt.setSuspicious(suspicious);
            loginEventDao.save(evt);

            // Kafka audit
            try {
                KafkaAuditProducer.sendLogout(user, ip, suspicious);
            } catch (Exception e) {
                System.err.println("Failed to send Kafka logout event: " + e.getMessage());
            }
        }

        if (session != null) {
            session.invalidate();
        }

        return mapping.findForward("success"); // -> login.do redirect
    }
}
