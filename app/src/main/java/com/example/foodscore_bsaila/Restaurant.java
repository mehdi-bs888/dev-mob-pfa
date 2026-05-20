package com.example.foodscore_bsaila;

import java.io.Serializable;

public class Restaurant implements Serializable {
    private String name;
    private double rating;
    private int userRatingsTotal;
    private double score;
    private String classification;
    private String photoReference;
    private double lat;
    private double lng;
    private String formattedAddress;
    private String placeId;
    private double distanceKm;

    public Restaurant(String name, double rating, int userRatingsTotal) {
        this.name = name;
        this.rating = rating;
        this.userRatingsTotal = userRatingsTotal;
        this.score = calculateScore();
        this.classification = classify();
    }

    private double calculateScore() {
        return 0.7 * rating + 0.3 * Math.log(userRatingsTotal + 1);
    }

    private String classify() {
        if (score >= 4.0) {
            return "Excellent";
        } else if (score >= 3.0) {
            return "Good";
        } else {
            return "Average";
        }
    }

    // ...existing code...
    public String getName() {
        return name;
    }

    public double getRating() {
        return rating;
    }

    public int getUserRatingsTotal() {
        return userRatingsTotal;
    }

    public double getScore() {
        return score;
    }

    public String getClassification() {
        return classification;
    }

    public String getPhotoReference() {
        return photoReference;
    }

    public void setPhotoReference(String photoReference) {
        this.photoReference = photoReference;
    }

    public double getLat() {
        return lat;
    }

    public void setLat(double lat) {
        this.lat = lat;
    }

    public double getLng() {
        return lng;
    }

    public void setLng(double lng) {
        this.lng = lng;
    }

    public String getFormattedAddress() {
        return formattedAddress;
    }

    public void setFormattedAddress(String formattedAddress) {
        this.formattedAddress = formattedAddress;
    }

    public String getPlaceId() {
        return placeId;
    }

    public void setPlaceId(String placeId) {
        this.placeId = placeId;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }
}
