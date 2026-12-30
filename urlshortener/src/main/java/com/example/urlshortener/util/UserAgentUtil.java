package com.example.urlshortener.util;

public class UserAgentUtil {

    public static String detectBrowser(
            String userAgent) {

        if (userAgent == null) {
            return "Unknown";
        }

        if (userAgent.contains("Chrome")) {
            return "Chrome";
        }

        if (userAgent.contains("Firefox")) {
            return "Firefox";
        }

        if (userAgent.contains("Safari")) {
            return "Safari";
        }

        return "Other";
    }
    public static String detectDevice(
            String userAgent) {

        if (userAgent == null) {
            return "Unknown";
        }

        if (userAgent.contains("Mobile")) {
            return "Mobile";
        }

        return "Desktop";
    }
}