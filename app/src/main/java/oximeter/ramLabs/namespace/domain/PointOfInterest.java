package oximeter.ramLabs.namespace.domain;

import android.location.Location;

import common.ramlabs.namespace.location.LocationTools;

public class PointOfInterest {

    public final String Id;
    public final String Name;
    public final double Latitude;
    public final double Longitude;
    public final int Altitude;
    public final int Type;

    public PointOfInterest(CharSequence id, CharSequence name, double latitude, double longitude, int altitude, int type) {
        Id = id.toString();
        Name = name.toString();
        Latitude = latitude;
        Longitude = longitude;
        Altitude = altitude;
        Type = type;
    }

    public boolean equals(PointOfInterest poi) {
        return this.Id.equals(poi.Id);
    }

    public String GetName() {
        return Name + " ( " + Altitude + "m )";
    }

    public Location getLocation() {
        return LocationTools.NewLocation(Latitude, Longitude, Altitude, 0);
    }
}

