package com.example.foodscore_bsaila;

import java.util.List;

public class PlaceDetailsResponse {
    private PlaceDetailsResult result;

    public PlaceDetailsResult getResult() {
        return result;
    }

    public void setResult(PlaceDetailsResult result) {
        this.result = result;
    }

    public static class PlaceDetailsResult {
        private List<Review> reviews;

        public List<Review> getReviews() {
            return reviews;
        }

        public void setReviews(List<Review> reviews) {
            this.reviews = reviews;
        }
    }
}
