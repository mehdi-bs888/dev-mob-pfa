package com.example.foodscore_bsaila;

import com.google.gson.annotations.SerializedName;

public class OllamaRequest {
    private String model = "llama2"; 
    private String prompt;
    
    @SerializedName("rag_context")
    private String ragContext;
    
    private double latitude;
    private double longitude;
    
    private boolean stream = false;

    public OllamaRequest(String prompt, String ragContext, double latitude, double longitude) {
        this.prompt = prompt;
        this.ragContext = ragContext;
        this.latitude = latitude;
        this.longitude = longitude;
        this.model = "llama2";
    }

    public OllamaRequest(String prompt, String ragContext) {
        this(prompt, ragContext, 0, 0);
    }

    public OllamaRequest(String prompt) {
        this(prompt, "", 0, 0);
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getPrompt() {
        return prompt;
    }

    public String getRagContext() {
        return ragContext;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public boolean isStream() {
        return stream;
    }
}
