package common.ramlabs.namespace.location;

import android.location.Location;

public class LocationTools {

    public static Location NewLocation(double lat, double lon, int alt, int acc) {
        Location loc = new Location("");
        loc.setLatitude(lat);
        loc.setLongitude(lon);
        loc.setAltitude(alt);
        loc.setAccuracy(acc);
        return loc;
    }

    public static double CalculateBearing(Location latLng1, double lat, double Lng) {
        double deltaLong = deg2rad(Lng - latLng1.getLongitude());

        double lat1 = deg2rad(latLng1.getLatitude());
        double lat2 = deg2rad(lat);

        double y = Math.sin(deltaLong) * Math.cos(lat2);
        double x = Math.cos(lat1) * Math.sin(lat2) - Math.sin(lat1) * Math.cos(lat2) * Math.cos(deltaLong);
        double result = rad2deg(Math.atan2(y, x));
        return (result + 360.0) % 360.0;
    }

    public static double Distance(double lat1, double lon1, double lat2, double lon2, char unit) {
        try {
            double dist = Math.sin(deg2rad(lat1)) * Math.sin(deg2rad(lat2)) + Math.cos(deg2rad(lat1)) * Math.cos(deg2rad(lat2)) * Math.cos(deg2rad(lon1 - lon2));
            dist = Math.acos(dist);
            dist = rad2deg(dist);
            dist = dist * 60 * 1.1515;
            if (unit == 'K') {
                dist = dist * 1.609344;
            } else if (unit == 'N') {
                dist = dist * 0.8684;
            }

            return (dist);
        } catch (Exception ex) {
            return -1;
        }
    }

    private static double deg2rad(double deg) {
        return (deg * Math.PI / 180.0);
    }

    private static double rad2deg(double rad) {
        return (rad * 180.0 / Math.PI);
    }
}
