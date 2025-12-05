package com.melly.fraudwatch.fraud;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import com.melly.fraudwatch.util.IpAddressUtils;

/**
 * Suspicious IP evaluator using free ip-api.com GeoIP.
 *
 * Logic:
 * - Local/private IPs: not suspicious.
 * - Geo lookup via IpGeoService.
 * - If countryCode != "US": suspicious.
 * - If countryCode == "US" but region in NON_CONTINENTAL_US: suspicious.
 * - Else: not suspicious (continental US).
 */
public class SuspiciousLoginEvaluator {

    // Non-continental US regions/state codes
    private static final Set<String> NON_CONTINENTAL_US_SUBDIVISIONS = new HashSet<>(
            Arrays.asList("AK", "HI", "PR", "GU", "VI", "AS", "MP")
    );

    public static boolean isIpOutsideContinentalUs(String ip) {
        if (ip == null || ip.trim().isEmpty()) {
            return false;
        }
        ip = ip.trim();

        // Local / private networks (127.0.0.1, 192.168.x.x, etc.) are not suspicious
        if (IpAddressUtils.isPrivateOrLocal(ip)) {
            return false;
        }

        IpGeoService.GeoResult geo = IpGeoService.lookup(ip);
        if (geo == null) {
            // If we can't geolocate at all, be conservative and treat as suspicious.
            return true;
        }

        String countryCode = safeUpper(geo.getCountryCode());
        String region = safeUpper(geo.getRegion());

        if (countryCode == null) {
            return true;
        }

        if (!"US".equals(countryCode)) {
            // Any non-US IP is outside continental US
            return true;
        }

        // If region is one of the non-continental US areas, also treat as outside
        if (region != null && NON_CONTINENTAL_US_SUBDIVISIONS.contains(region)) {
            return true;
        }

        // US + not in excluded states => continental US
        return false;
    }

    private static String safeUpper(String s) {
        return (s == null) ? null : s.toUpperCase();
    }
}
