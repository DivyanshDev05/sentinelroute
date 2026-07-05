package com.sentinelroute.backend.util;

import java.util.ArrayList;
import java.util.List;

public class GeoMathUtils {
    
    // Approximate radius of the Earth in kilometers
    private static final double EARTH_RADIUS_KM = 6371.0;

    /**
     * Calculates the absolute distance between two coordinates using the Haversine formula
     */
    public static double calculateHaversineDistance(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a),  Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }

    //Simple inner data structure representing an unpacked map node
    public record Coordinate(double latitude, double longitude) {}

    /**
     * Decodes a Google Encoded Polyline string back to an array list of coordinate nodes.
     * Bypasses the need for heavy third-party mapping dependencies.
     */
    public static List<Coordinate> decodePolyline(String encoded) {
        List<Coordinate> poly = new ArrayList<>();
        int index = 0, len = encoded.length();
        int lat = 0, lng = 0;

        while (index < len) {
            int b, shift = 0, result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dlat = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            lat += dlat;

            shift = 0;
            result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dlng = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            lng += dlng;

            poly.add(new Coordinate(lat / 1E5, lng / 1E5));
        }
        return poly;
    }

   /**
     * Finds the minimum distance (in kilometers) from a current position to the closest 
     * point along the entire expected polyline track array.
     */
    public static double calculateCrossTrackDistance(Coordinate currentPos, List<Coordinate> routeSegments) {
        double minDistance = Double.MAX_VALUE;

        for(Coordinate segmentNode : routeSegments) {
            double distance = calculateHaversineDistance(currentPos.latitude(), currentPos.longitude(), segmentNode.latitude(), segmentNode.longitude());
            if(distance < minDistance) {
                minDistance = distance;
            }
        }
        return minDistance;
    } 
}
