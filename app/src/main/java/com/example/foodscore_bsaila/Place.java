package com.example.foodscore_bsaila;

import java.io.Serializable;

public class Place implements Serializable {
    private DisplayName displayName;
    private double rating;
    private int userRatingCount;
    private String photoReference;
    private double lat;
    private double lng;
    private String formattedAddress;
    private String placeId;

    public Place() {}

    public DisplayName getDisplayName() {
        return displayName;
    }

    public void setDisplayName(DisplayName displayName) {
        this.displayName = displayName;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public int getUserRatingCount() {
        return userRatingCount;
    }

    public void setUserRatingCount(int userRatingCount) {
        this.userRatingCount = userRatingCount;
    }

    public String getName() {
        return displayName != null ? displayName.getText() : "";
    }

    public void setName(String name) {
        if (displayName == null) displayName = new DisplayName();
        displayName.setText(name);
    }

    public int getUser_ratings_total() {
        return getUserRatingCount();
    }

    public void setUser_ratings_total(int user_ratings_total) {
        setUserRatingCount(user_ratings_total);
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

    public static class DisplayName implements Serializable {
        private String text;
        private String languageCode;

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }

        public String getLanguageCode() {
            return languageCode;
        }

        public void setLanguageCode(String languageCode) {
            this.languageCode = languageCode;
        }
    }
}
