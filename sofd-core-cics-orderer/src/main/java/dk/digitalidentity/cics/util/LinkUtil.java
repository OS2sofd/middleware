package dk.digitalidentity.cics.util;

import org.springframework.util.StringUtils;

public final class LinkUtil {
    private static final String HTTP = "http://";
    private static final String HTTPS = "https://";

    private LinkUtil() { }

    /**
     * Normalizes a base URL: trims it, forces https and ensures a trailing slash.
     * Returns null for blank input.
     */
    public static String normalizeBaseUrl(String url) {
        if (!StringUtils.hasText(url)) {
            return null;
        }

        String result = url.trim();

        if (startsWithIgnoreCase(result, HTTP)) {
            result = HTTPS + result.substring(HTTP.length());
        }
        else if (!startsWithIgnoreCase(result, HTTPS)) {
            result = HTTPS + result;
        }

        if (!result.endsWith("/")) {
            result += "/";
        }

        return result;
    }

    private static boolean startsWithIgnoreCase(String value, String prefix) {
        return value.regionMatches(true, 0, prefix, 0, prefix.length());
    }
}
