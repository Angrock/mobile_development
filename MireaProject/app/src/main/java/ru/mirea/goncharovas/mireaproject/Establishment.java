package ru.mirea.goncharovas.mireaproject;

import org.osmdroid.util.GeoPoint;

public class Establishment {
    private final String name;
    private final String address;
    private final String description;
    private final GeoPoint location;

    public Establishment(String name, String address, String description, double lat, double lon) {
        this.name = name;
        this.address = address;
        this.description = description;
        this.location = new GeoPoint(lat, lon);
    }

    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getDescription() { return description; }
    public GeoPoint getLocation() { return location; }
}