package com.example.foodscore_bsaila;

import java.util.List;

public class SearchNearbyRequest {
    private LocationRestriction locationRestriction;
    private List<String> includedTypes;

    public LocationRestriction getLocationRestriction() {
        return locationRestriction;
    }

    public void setLocationRestriction(LocationRestriction locationRestriction) {
        this.locationRestriction = locationRestriction;
    }

    public List<String> getIncludedTypes() {
        return includedTypes;
    }

    public void setIncludedTypes(List<String> includedTypes) {
        this.includedTypes = includedTypes;
    }
}
