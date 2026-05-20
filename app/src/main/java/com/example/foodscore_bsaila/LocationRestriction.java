package com.example.foodscore_bsaila;

public class LocationRestriction {
    private Circle circle;

    public Circle getCircle() {
        return circle;
    }

    public void setCircle(Circle circle) {
        this.circle = circle;
    }

    public static LocationRestriction createCircle(double lat, double lng, double radius) {
        LocationRestriction lr = new LocationRestriction();
        Circle c = new Circle();
        c.setCenter(new LatLng(lat, lng));
        c.setRadius(radius);
        lr.setCircle(c);
        return lr;
    }
}
