package com.melly.fraudwatch.util;

import javax.servlet.http.HttpServletRequest;

public class IpAddressUtils {

    /**
     * Extract the client IP address.
     *
     * Behavior:
     * - If ?debugIp=1.2.3.4 is present → ALWAYS use that (dev override).
     * - Else check proxy headers.
     * - Else use request.getRemoteAddr().
     * - Normalize ::1 → 127.0.0.1
     */
    public static String getClientIp(HttpServletRequest request) {

        // ✅ DEV OVERRIDE FOR TESTING
        String debugIp = request.getParameter("debugIp");
        if (debugIp != null && !debugIp.trim().isEmpty()) {
            return debugIp.trim();
        }

        // Normal extraction
        String ip = headerFirstNonEmpty(request,
                "X-Forwarded-For",
                "Proxy-Client-IP",
                "WL-Proxy-Client-IP",
                "HTTP_CLIENT_IP",
                "HTTP_X_FORWARDED_FOR");

        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        // Some proxy chains return "client1, proxy1, proxy2"
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }

        // Normalize IPv6 loopback to more readable IPv4 loopback
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            ip = "127.0.0.1";
        }

        return ip;
    }

    private static String headerFirstNonEmpty(HttpServletRequest request, String... headerNames) {
        for (String name : headerNames) {
            String value = request.getHeader(name);
            if (value != null && !value.isEmpty() && !"unknown".equalsIgnoreCase(value)) {
                return value;
            }
        }
        return null;
    }

    /**
     * Utility to check if an IP is private/local — treated as not suspicious.
     */
    public static boolean isPrivateOrLocal(String ip) {
        if (ip == null) return true;

        ip = ip.trim();

        // localhost
        if ("127.0.0.1".equals(ip) || "localhost".equalsIgnoreCase(ip)) return true;

        // Private IPv4
        if (ip.startsWith("10.")) return true;
        if (ip.startsWith("192.168.")) return true;

        // 172.16.0.0 – 172.31.255.255
        if (ip.startsWith("172.")) {
            String[] parts = ip.split("\\.");
            if (parts.length >= 2) {
                try {
                    int second = Integer.parseInt(parts[1]);
                    if (second >= 16 && second <= 31) return true;
                } catch (NumberFormatException ignored) {}
            }
        }

        return false;
    }
}
