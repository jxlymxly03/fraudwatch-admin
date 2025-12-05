<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://struts.apache.org/tags-html" prefix="html" %>
<%@ taglib uri="http://struts.apache.org/tags-logic" prefix="logic" %>
<%@ taglib uri="http://struts.apache.org/tags-bean" prefix="bean" %>

<!DOCTYPE html>
<html>
<head>
    <title>FraudWatch Login</title>
    <style>
        body {
            font-family: system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
            margin: 0;
            padding: 0;
            background: radial-gradient(circle at top, #e0ecff 0, #f5f5f7 42%, #f5f5f7 100%);
            color: #111827;
        }

        .page {
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 16px;
        }

        .card {
            background: #ffffff;
            border-radius: 14px;
            box-shadow: 0 18px 40px rgba(15, 23, 42, 0.18);
            padding: 24px 26px 22px;
            width: 100%;
            max-width: 360px;
        }

        .title {
            font-size: 22px;
            font-weight: 600;
            margin-bottom: 4px;
        }

        .subtitle {
            font-size: 13px;
            color: #6b7280;
            margin-bottom: 16px;
        }

        .errors {
            margin-bottom: 10px;
            padding: 8px 10px;
            border-radius: 8px;
            background: #fef2f2;
            color: #b91c1c;
            font-size: 13px;
        }

        /* Struts html:errors renders a <ul> with <li>, style that: */
        .errors ul {
            margin: 0;
            padding-left: 18px;
        }

        .errors li {
            display: block;
            margin-bottom: 4px;
        }


        table {
            width: 100%;
        }

        td {
            padding: 4px 0;
            font-size: 13px;
        }

        label {
            font-size: 13px;
            font-weight: 500;
            color: #374151;
        }

        input[type="text"],
        input[type="password"] {
            width: 100%;
            box-sizing: border-box;
            padding: 7px 8px;
            border-radius: 8px;
            border: 1px solid #d1d5db;
            font-size: 13px;
        }

        input[type="text"]:focus,
        input[type="password"]:focus {
            outline: none;
            border-color: #2563eb;
            box-shadow: 0 0 0 1px rgba(37,99,235,0.1);
        }

        .submit-row {
            padding-top: 10px;
        }

        input[type="submit"] {
            width: 100%;
            padding: 8px;
            border-radius: 999px;
            border: none;
            background: #2563eb;
            color: #fff;
            font-size: 14px;
            font-weight: 500;
            cursor: pointer;
        }

        input[type="submit"]:hover {
            background: #1d4ed8;
        }

        .footnote {
            margin-top: 12px;
            font-size: 11px;
            color: #9ca3af;
            text-align: center;
        }
    </style>
</head>
<body>

<div class="page">
    <div class="card">
        <div class="title">FraudWatch Admin</div>
        <div class="subtitle">Sign in to view login activity and suspicious events.</div>

        <!-- Error block wrapper; html:errors itself must be empty -->
        <logic:messagesPresent>
            <div class="errors">
                <html:errors/>
            </div>
        </logic:messagesPresent>


        <html:form action="/login.do" focus="username">
            <!-- carry debugIp from GET into POST for dev testing -->
            <input type="hidden" name="debugIp" value="${param.debugIp}"/>

            <table>
                <tr>
                    <td><label for="username">Username</label></td>
                </tr>
                <tr>
                    <td><html:text property="username" styleId="username"/></td>
                </tr>
                <tr>
                    <td><label for="password">Password</label></td>
                </tr>
                <tr>
                    <td><html:password property="password" styleId="password"/></td>
                </tr>
                <tr>
                    <td class="submit-row">
                        <input type="submit" value="Sign in"/>
                    </td>
                </tr>
            </table>
        </html:form>

        <div class="footnote">
            For demo use, logins are audited with IP, Geo, and suspicious flags.
        </div>
    </div>
</div>

</body>
</html>
