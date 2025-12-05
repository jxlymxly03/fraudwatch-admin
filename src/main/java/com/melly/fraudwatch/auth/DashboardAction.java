package com.melly.fraudwatch.auth;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

import com.melly.fraudwatch.model.LoginEvent;
import com.melly.fraudwatch.model.User;
import com.melly.fraudwatch.persistence.LoginEventDao;

public class DashboardAction extends Action {

    private final LoginEventDao loginEventDao = new LoginEventDao();

    @Override
    public ActionForward execute(ActionMapping mapping,
                                 ActionForm form,
                                 HttpServletRequest request,
                                 HttpServletResponse response) throws Exception {

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("loggedInUser") : null;

        if (user == null) {
            // Not logged in -> redirect to login
            return mapping.findForward("login"); // global-forward to /login.do redirect
        }

        // Read filters from query params
        String suspiciousParam = request.getParameter("suspiciousOnly");
        boolean suspiciousOnly = "true".equalsIgnoreCase(suspiciousParam) ||
                                 "on".equalsIgnoreCase(suspiciousParam);

        String ipFilter = request.getParameter("ipFilter");
        if (ipFilter != null && ipFilter.trim().isEmpty()) {
            ipFilter = null;
        }

        String eventType = request.getParameter("eventType");
        if (eventType != null && eventType.trim().isEmpty()) {
            eventType = null;
        }

        List<LoginEvent> events = loginEventDao.findRecent(
                suspiciousOnly,
                ipFilter,
                eventType,
                100 // max rows
        );

        request.setAttribute("events", events);
        request.setAttribute("suspiciousOnly", suspiciousOnly);
        request.setAttribute("ipFilter", ipFilter != null ? ipFilter : "");
        request.setAttribute("eventType", eventType != null ? eventType : "");

        return mapping.findForward("success"); // -> dashboard.jsp
    }
}
