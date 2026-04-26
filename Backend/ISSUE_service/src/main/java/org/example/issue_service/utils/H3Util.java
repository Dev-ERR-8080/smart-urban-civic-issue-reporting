package org.example.issue_service.utils;

import com.uber.h3core.H3Core;
import java.io.IOException;

public class H3Util {
    private static final H3Core h3;

    static {
        try {
            h3 = H3Core.newInstance();
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize H3 library", e);
        }
    }

    public static String getH3Index(double lat, double lon) {
        // We use Resolution 9 for ward-level precision
        return h3.latLngToCellAddress(lat, lon, 9);
    }
}