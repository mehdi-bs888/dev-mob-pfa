package com.example.foodscore_bsaila;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

public class ChatMessage {
    public static final int TYPE_USER = 0;
    public static final int TYPE_BOT = 1;

    private int type;
    private String message;
    private String userId;
    @ServerTimestamp
    private Date timestamp;

    public ChatMessage() {
        // Empty constructor for Firestore
    }

    public ChatMessage(int type, String message) {
        this.type = type;
        this.message = message;
        this.timestamp = new Date();
    }

    public ChatMessage(int type, String message, String userId) {
        this.type = type;
        this.message = message;
        this.userId = userId;
        this.timestamp = new Date();
    }

    public int getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
}
