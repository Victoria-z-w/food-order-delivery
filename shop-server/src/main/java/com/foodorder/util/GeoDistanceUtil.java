package com.foodorder.util;

/**
 * 地理距离计算（Haversine，单位：米）
 */
public final class GeoDistanceUtil {

    private static final double EARTH_RADIUS_M = 6371000.0;

    private GeoDistanceUtil() {
    }

    public static double distanceMeters(double lat1, double lon1, double lat2, double lon2) {
        double radLat1 = Math.toRadians(lat1);
        double radLat2 = Math.toRadians(lat2);
        double deltaLat = Math.toRadians(lat2 - lat1);
        double deltaLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(radLat1) * Math.cos(radLat2) * Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_M * c;
    }

    public static String formatDistanceText(int distanceMeters) {
        if (distanceMeters < 1000) {
            return distanceMeters + "m";
        }
        double km = distanceMeters / 1000.0;
        return String.format("%.1fkm", km);
    }
}
