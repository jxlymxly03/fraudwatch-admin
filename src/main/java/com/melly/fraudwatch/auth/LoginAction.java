package com.melly.fraudwatch.auth;

import java.time.OffsetDateTime;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.struts.action.Action;
import org.apache.struts.action.ActionErrors;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.ActionMessage;
import org.apache.struts.action.ActionMessages;

import com.melly.fraudwatch.audit.KafkaAuditProducer;
import com.melly.fraudwatch.fraud.IpGeoService;
import com.melly.fraudwatch.fraud.SuspiciousLoginEvaluator;
import com.melly.fraudwatch.model.LoginEvent;
import com.melly.fraudwatch.model.User;
import com.melly.fraudwatch.persistence.LoginEventDao;
import com.melly.fraudwatch.persistence.UserDao;
import com.melly.fraudwatch.util.IpAddressUtils;

public class LoginAction extends Action {

    private final UserDao userDao = new UserDao();
    private final LoginEventDao loginEventDao = new LoginEventDao();

    @Override
    public ActionForward execute(ActionMapping mapping,
                                 ActionForm form,
                                 HttpServletRequest request,
                                 HttpServletResponse response) throws Exception {

        HttpSession session = request.getSession(false);

        // If it's a GET, either show login page or redirect to dashboard if already logged in
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            if (session != null && session.getAttribute("loggedInUser") != null) {
                // Already logged in -> redirect to dashboard
                return new ActionForward("/dashboard.do", true);
            }
            return mapping.getInputForward(); // /WEB-INF/jsp/login.jsp
        }

        LoginForm loginForm = (LoginForm) form;

        String username = loginForm.getUsername();
        String password = loginForm.getPassword();

        User user = userDao.validateCredentials(username, password);

        // Capture IP & Geo info (works for both success/failure)
        String ip = IpAddressUtils.getClientIp(request);
        boolean suspicious = SuspiciousLoginEvaluator.isIpOutsideContinentalUs(ip);
        IpGeoService.GeoResult geo = IpGeoService.lookup(ip);
        String countryCode = geo != null ? geo.getCountryCode() : null;
        String region = geo != null ? geo.getRegion() : null;

        if (user == null) {
            // Persist failed login event
            LoginEvent evt = new LoginEvent();
            evt.setUsername(username != null ? username : "UNKNOWN");
            evt.setEventType("LOGIN_FAILURE");
            evt.setTimestamp(OffsetDateTime.now());
            evt.setIp(ip);
            evt.setCountryCode(countryCode);
            evt.setRegion(region);
            evt.setSuspicious(suspicious);
            loginEventDao.save(evt);

            // Send Kafka audit for login failure
            try {
                KafkaAuditProducer.sendLoginFailure(
                        username != null ? username : "UNKNOWN",
                        ip,
                        suspicious
                );
            } catch (Exception e) {
                System.err.println("Failed to send Kafka login FAILURE event: " + e.getMessage());
            }

            ActionErrors errors = new ActionErrors();
            errors.add(ActionMessages.GLOBAL_MESSAGE,
                    new ActionMessage("error.login.invalid"));
            saveErrors(request, errors);
            return mapping.findForward("failure");
        }

        // Put user in session
        session = request.getSession(true);
        session.setAttribute("loggedInUser", user);
        session.setAttribute("lastLoginIp", ip);
        session.setAttribute("lastLoginSuspicious", suspicious);

        // Persist successful login event
        LoginEvent evt = new LoginEvent();
        evt.setUsername(user.getUsername());
        evt.setEventType("LOGIN_SUCCESS");
        evt.setTimestamp(OffsetDateTime.now());
        evt.setIp(ip);
        evt.setCountryCode(countryCode);
        evt.setRegion(region);
        evt.setSuspicious(suspicious);
        loginEventDao.save(evt);

        // Send login audit event (Kafka)
        try {
            KafkaAuditProducer.sendLoginSuccess(user, ip, suspicious);
        } catch (Exception e) {
            System.err.println("Failed to send Kafka login SUCCESS event: " + e.getMessage());
        }

        return mapping.findForward("success"); // -> redirect to /dashboard.do
    }
}
