package com.melly.fraudwatch.fraud;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Simple GeoIP lookup using the free ip-api.com service.
 * NOTE: Free tier of ip-api.com is for non-commercial use and has rate limits.
 * This is fine for a demo / POC.
 */
public class IpGeoService {

    private static final String API_URL = "http://ip-api.com/json/";

    private static final ObjectMapper mapper = new ObjectMapper();

    public static GeoResult lookup(String ip) {
        if (ip == null || ip.trim().isEmpty()) {
            return null;
        }
        ip = ip.trim();

        HttpURLConnection conn = null;
        InputStream in = null;
        try {
            URL url = new URL(API_URL + ip + "?fields=status,country,countryCode,region,regionName,query,message");
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(1000);  // 1 second connect timeout
            conn.setReadTimeout(1000);     // 1 second read timeout
            conn.setRequestMethod("GET");

            int statusCode = conn.getResponseCode();
            if (statusCode != 200) {
                System.err.println("IpGeoService: non-200 status for " + ip + ": " + statusCode);
                return null;
            }

            in = conn.getInputStream();
            JsonNode root = mapper.readTree(in);

            String status = root.path("status").asText();
            if (!"success".equalsIgnoreCase(status)) {
                String message = root.path("message").asText();
                System.err.println("IpGeoService: lookup failed for " + ip + " status=" + status + " msg=" + message);
                return null;
            }

            GeoResult result = new GeoResult();
            result.setCountry(root.path("country").asText(null));
            result.setCountryCode(root.path("countryCode").asText(null));
            result.setRegion(root.path("region").asText(null));         // e.g., "CA"
            result.setRegionName(root.path("regionName").asText(null)); // e.g., "California"
            result.setQuery(root.path("query").asText(null));

            return result;

        } catch (Exception e) {
            System.err.println("IpGeoService: exception during lookup for " + ip + ": " + e.getMessage());
            return null;
        } finally {
            try {
                if (in != null) in.close();
            } catch (Exception ignored) {}
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    public static class GeoResult {
        private String country;
        private String countryCode;
        private String region;
        private String regionName;
        private String query;

        public String getCountry() {
            return country;
        }
        public void setCountry(String country) {
            this.country = country;
        }

        public String getCountryCode() {
            return countryCode;
        }
        public void setCountryCode(String countryCode) {
            this.countryCode = countryCode;
        }

        public String getRegion() {
            return region;
        }
        public void setRegion(String region) {
            this.region = region;
        }

        public String getRegionName() {
            return regionName;
        }
        public void setRegionName(String regionName) {
            this.regionName = regionName;
        }

        public String getQuery() {
            return query;
        }
        public void setQuery(String query) {
            this.query = query;
        }

        @Override
        public String toString() {
            return "GeoResult{" +
                    "country='" + country + '\'' +
                    ", countryCode='" + countryCode + '\'' +
                    ", region='" + region + '\'' +
                    ", regionName='" + regionName + '\'' +
                    ", query='" + query + '\'' +
                    '}';
        }
    }
}
