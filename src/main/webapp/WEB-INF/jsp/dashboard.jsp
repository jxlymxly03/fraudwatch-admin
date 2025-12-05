<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://struts.apache.org/tags-bean" prefix="bean" %>
<%@ taglib uri="http://struts.apache.org/tags-logic" prefix="logic" %>

<%@ page import="com.melly.fraudwatch.model.LoginEvent" %>

<!DOCTYPE html>
<html>
<head>
    <title>FraudWatch Admin Dashboard</title>
    <style>
        body {
            font-family: system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
            margin: 0;
            padding: 0;
            background: #f5f5f7;
            color: #222;
        }

        .page {
            max-width: 1100px;
            margin: 32px auto;
            padding: 0 16px;
        }

        .header {
            display: flex;
            align-items: center;
            justify-content: space-between;
            margin-bottom: 16px;
        }

        .title {
            font-size: 24px;
            font-weight: 600;
        }

        .subtitle {
            font-size: 13px;
            color: #666;
        }

        .user-info {
            text-align: right;
            font-size: 13px;
            color: #555;
        }

        .user-info a {
            color: #d11a2a;
            text-decoration: none;
            font-weight: 500;
        }

        .user-info a:hover {
            text-decoration: underline;
        }

        .card {
            background: #ffffff;
            border-radius: 10px;
            box-shadow: 0 6px 18px rgba(15, 23, 42, 0.08);
            padding: 16px 18px 18px;
            margin-bottom: 20px;
        }

        .card-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 10px;
        }

        .card-title {
            font-size: 16px;
            font-weight: 600;
        }

        .filters form {
            display: flex;
            flex-wrap: wrap;
            gap: 10px 16px;
            align-items: center;
            font-size: 13px;
        }

        .filters label {
            display: flex;
            align-items: center;
            gap: 6px;
        }

        .filters input[type="text"],
        .filters select {
            padding: 4px 6px;
            border-radius: 6px;
            border: 1px solid #d0d0d7;
            font-size: 13px;
        }

        .filters input[type="submit"] {
            padding: 5px 10px;
            border-radius: 6px;
            border: none;
            background: #2563eb;
            color: #fff;
            font-size: 13px;
            cursor: pointer;
        }

        .filters input[type="submit"]:hover {
            background: #1d4ed8;
        }

        table {
            border-collapse: collapse;
            width: 100%;
            font-size: 13px;
            margin-top: 6px;
        }

        th, td {
            border: 1px solid #e2e2ea;
            padding: 6px 8px;
            text-align: left;
        }

        th {
            background-color: #f9fafb;
            font-weight: 600;
            font-size: 12px;
            color: #555;
        }

        tr:nth-child(even):not(.suspicious-row) {
            background-color: #fafafa;
        }

        tr.suspicious-row {
            background-color: #fff3f3;
        }

        .badge {
            display: inline-flex;
            align-items: center;
            padding: 2px 7px;
            border-radius: 999px;
            font-size: 11px;
            font-weight: 500;
        }

        .badge-success {
            background: #ecfdf3;
            color: #166534;
        }

        .badge-failure {
            background: #fef2f2;
            color: #b91c1c;
        }

        .badge-logout {
            background: #eff6ff;
            color: #1d4ed8;
        }

        .badge-suspicious {
            background: #f97316;
            color: #fff;
        }

        .badge-safe {
            background: #e5e7eb;
            color: #374151;
        }

        .empty {
            text-align: center;
            padding: 18px 0;
            color: #777;
            font-size: 13px;
        }

        @media (max-width: 768px) {
            .filters form {
                flex-direction: column;
                align-items: flex-start;
            }
            table {
                font-size: 12px;
            }
            th, td {
                padding: 4px 6px;
            }
        }
    </style>
</head>
<body>

<div class="page">

    <div class="header">
        <div>
            <div class="title">FraudWatch Admin Dashboard</div>
            <div class="subtitle">Login activity · IP &amp; country · suspicious flag</div>
        </div>
        <div class="user-info">
            <%
                com.melly.fraudwatch.model.User loggedUser =
                        (com.melly.fraudwatch.model.User) session.getAttribute("loggedInUser");
                if (loggedUser != null) {
            %>
                Logged in as <strong><%= loggedUser.getUsername() %></strong><br/>
            <% } %>
            <a href="<%= request.getContextPath() %>/logout.do">Logout</a>
        </div>
    </div>

    <div class="card filters">
        <div class="card-header">
            <div class="card-title">Filters</div>
        </div>
        <form method="get" action="<%= request.getContextPath() %>/dashboard.do">
            <%
                Boolean suspiciousOnly = (Boolean) request.getAttribute("suspiciousOnly");
                String ipFilter = (String) request.getAttribute("ipFilter");
                String eventType = (String) request.getAttribute("eventType");
                if (ipFilter == null) ipFilter = "";
                if (eventType == null) eventType = "";
                boolean suspiciousChecked = Boolean.TRUE.equals(suspiciousOnly);
            %>

            <label>
                <input type="checkbox" name="suspiciousOnly" value="true"
                    <%= suspiciousChecked ? "checked" : "" %> />
                Suspicious only
            </label>

            <label>
                IP:
                <input type="text" name="ipFilter" placeholder="e.g. 192.168."
                       value="<%= ipFilter %>"/>
            </label>

            <label>
                Event type:
                <select name="eventType">
                    <option value="" <%= eventType.isEmpty() ? "selected" : "" %>>All</option>
                    <option value="LOGIN_SUCCESS" <%= "LOGIN_SUCCESS".equals(eventType) ? "selected" : "" %>>Login Success</option>
                    <option value="LOGIN_FAILURE" <%= "LOGIN_FAILURE".equals(eventType) ? "selected" : "" %>>Login Failure</option>
                    <option value="LOGOUT" <%= "LOGOUT".equals(eventType) ? "selected" : "" %>>Logout</option>
                </select>
            </label>

            <input type="submit" value="Apply filters"/>
        </form>
    </div>

    <div class="card">
        <div class="card-header">
            <div class="card-title">Recent Login Events</div>
        </div>

        <logic:empty name="events">
            <div class="empty">No login events found.</div>
        </logic:empty>

        <logic:notEmpty name="events">
            <table>
                <thead>
                <tr>
                    <th>Timestamp</th>
                    <th>Username</th>
                    <th>Event</th>
                    <th>IP</th>
                    <th>Country</th>
                    <th>Region</th>
                    <th>Suspicious</th>
                </tr>
                </thead>
                <tbody>
                <logic:iterate id="event" name="events" type="com.melly.fraudwatch.model.LoginEvent">
                    <%
                        LoginEvent ev = (LoginEvent) pageContext.getAttribute("event");
                        boolean susp = ev.isSuspicious();
                        String type = ev.getEventType();
                        String eventBadgeClass;
                        String eventBadgeLabel;

                        if ("LOGIN_SUCCESS".equals(type)) {
                            eventBadgeClass = "badge badge-success";
                            eventBadgeLabel = "Login success";
                        } else if ("LOGIN_FAILURE".equals(type)) {
                            eventBadgeClass = "badge badge-failure";
                            eventBadgeLabel = "Login failure";
                        } else if ("LOGOUT".equals(type)) {
                            eventBadgeClass = "badge badge-logout";
                            eventBadgeLabel = "Logout";
                        } else {
                            eventBadgeClass = "badge";
                            eventBadgeLabel = type;
                        }
                    %>
                    <tr class="<%= susp ? "suspicious-row" : "" %>">
                        <td><bean:write name="event" property="timestamp"/></td>
                        <td><bean:write name="event" property="username"/></td>
                        <td><span class="<%= eventBadgeClass %>"><%= eventBadgeLabel %></span></td>
                        <td><bean:write name="event" property="ip"/></td>
                        <td><bean:write name="event" property="countryCode"/></td>
                        <td><bean:write name="event" property="region"/></td>
                        <td>
                            <span class="<%= susp ? "badge badge-suspicious" : "badge badge-safe" %>">
                                <%= susp ? "Suspicious" : "Normal" %>
                            </span>
                        </td>
                    </tr>
                </logic:iterate>
                </tbody>
            </table>
        </logic:notEmpty>
    </div>

</div>

</body>
</html>
