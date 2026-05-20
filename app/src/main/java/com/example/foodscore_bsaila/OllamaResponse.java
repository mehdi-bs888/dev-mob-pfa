package com.example.foodscore_bsaila;

public class OllamaResponse {
    private String response;
    private String model;
    private boolean done;
    private String error; // Added to capture Ollama error messages

    public String getResponse() {
        return response;
    }

    public String getModel() {
        return model;
    }

    public boolean isDone() {
        return done;
    }

    public String getError() {
        return error;
    }
}
