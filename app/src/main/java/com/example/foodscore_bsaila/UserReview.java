package com.example.foodscore_bsaila;

import java.io.Serializable;

public class UserReview implements Serializable {
    private String id;
    private String placeId;
    private String userId;
    private String userName;
    private String userEmail;
    private String text;
    private double rating; // Changed to double to match Firestore storage
    private long timestamp;
    private String photoPath; // Local file path to photo (stored on device)

    public UserReview() {
    }

    public UserReview(String placeId, String userId, String userName, String userEmail, String text, double rating, String photoPath) {
        this.placeId = placeId;
        this.userId = userId;
        this.userName = userName;
        this.userEmail = userEmail;
        this.text = text;
        this.rating = rating;
        this.timestamp = System.currentTimeMillis();
        this.photoPath = photoPath;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPlaceId() {
        return placeId;
    }

    public void setPlaceId(String placeId) {
        this.placeId = placeId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    // Backward compatibility method
    public String getPhotoUrl() {
        return photoPath;
    }

    // Backward compatibility method
    public void setPhotoUrl(String photoUrl) {
        this.photoPath = photoUrl;
    }
}
