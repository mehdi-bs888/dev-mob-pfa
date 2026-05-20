package com.example.foodscore_bsaila;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Locale;

public class SearchManager {
    private static final String PREFS_NAME = "search_prefs";
    private static final String KEY_LAST_RESULTS = "last_results";
    private static final String KEY_LAST_LAT = "last_lat";
    private static final String KEY_LAST_LNG = "last_lng";

    private SharedPreferences preferences;
    private Gson gson;

    public SearchManager(Context context) {
        preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public void saveLastSearch(double lat, double lng, List<Place> results) {
        preferences.edit()
                .putString(KEY_LAST_RESULTS, gson.toJson(results))
                .putLong(KEY_LAST_LAT, Double.doubleToRawLongBits(lat))
                .putLong(KEY_LAST_LNG, Double.doubleToRawLongBits(lng))
                .apply();
    }

    public List<Place> getLastResults() {
        String json = preferences.getString(KEY_LAST_RESULTS, null);
        if (json != null) {
            Type type = new TypeToken<List<Place>>() {}.getType();
            return gson.fromJson(json, type);
        }
        return null;
    }

    public double getLastLatitude() {
        return Double.longBitsToDouble(preferences.getLong(KEY_LAST_LAT, Double.doubleToRawLongBits(0.0)));
    }

    public double getLastLongitude() {
        return Double.longBitsToDouble(preferences.getLong(KEY_LAST_LNG, Double.doubleToRawLongBits(0.0)));
    }

    public String getResultsAsTextSummary() {
        List<Place> results = getLastResults();
        double userLat = getLastLatitude();
        double userLng = getLastLongitude();

        if (results == null || results.isEmpty()) return "No restaurants found yet.";

        StringBuilder summary = new StringBuilder();
        if (userLat != 0 || userLng != 0) {
            summary.append("User's Last Known Location: ").append(String.format(Locale.US, "%.4f, %.4f", userLat, userLng)).append("\n\n");
        }
        
        summary.append("List of Nearby Restaurants:\n");
        for (int i = 0; i < results.size() && i < 20; i++) {
            Place p = results.get(i);
            summary.append(i + 1).append(". ").append(p.getName()).append("\n")
                   .append("   - Rating: ").append(p.getRating()).append("/5 (").append(p.getUser_ratings_total()).append(" reviews)\n")
                   .append("   - Address: ").append(p.getFormattedAddress()).append("\n");
            
            if (userLat != 0 && userLng != 0) {
                double distance = DistanceCalculator.calculateDistanceKm(userLat, userLng, p.getLat(), p.getLng());
                summary.append("   - Distance from user: ").append(String.format(Locale.US, "%.2f km", distance)).append("\n");
            }
            summary.append("\n");
        }
        return summary.toString();
    }

    public boolean hasLastSearch() {
        return preferences.getString(KEY_LAST_RESULTS, null) != null;
    }
}
