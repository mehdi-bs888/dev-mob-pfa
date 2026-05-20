package com.example.foodscore_bsaila;

public class PlacesRequest {
    private LocationRestriction locationRestriction;
    private String[] includedTypes;

    public PlacesRequest(double lat, double lng, int radius, String[] types) {
        this.locationRestriction = new LocationRestriction(lat, lng, radius);
        this.includedTypes = types;
    }

    public LocationRestriction getLocationRestriction() {
        return locationRestriction;
    }

    public String[] getIncludedTypes() {
        return includedTypes;
    }

    public static class LocationRestriction {
        private Circle circle;

        public LocationRestriction(double lat, double lng, int radius) {
            this.circle = new Circle(lat, lng, radius);
        }

        public Circle getCircle() {
            return circle;
        }

        public static class Circle {
            private Center center;
            private int radius;

            public Circle(double lat, double lng, int radius) {
                this.center = new Center(lat, lng);
                this.radius = radius;
            }

            public Center getCenter() {
                return center;
            }

            public int getRadius() {
                return radius;
            }

            public static class Center {
                private double latitude;
                private double longitude;

                public Center(double latitude, double longitude) {
                    this.latitude = latitude;
                    this.longitude = longitude;
                }

                public double getLatitude() {
                    return latitude;
                }

                public double getLongitude() {
                    return longitude;
                }
            }
        }
    }
}
