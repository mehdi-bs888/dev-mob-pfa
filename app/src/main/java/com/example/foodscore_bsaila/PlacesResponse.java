package com.example.foodscore_bsaila;

import java.util.List;
import com.google.gson.annotations.SerializedName;

public class PlacesResponse {
    private List<Result> results;

    @SerializedName("next_page_token")
    private String nextPageToken;

    public List<Result> getResults() {
        return results;
    }

    public void setResults(List<Result> results) {
        this.results = results;
    }

    public String getNextPageToken() {
        return nextPageToken;
    }

    public void setNextPageToken(String nextPageToken) {
        this.nextPageToken = nextPageToken;
    }
}
