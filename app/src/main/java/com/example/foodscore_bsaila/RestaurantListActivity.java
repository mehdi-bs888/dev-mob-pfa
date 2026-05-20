package com.example.foodscore_bsaila;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RestaurantListActivity extends BaseActivity {

    private RecyclerView recyclerView;
    private RestaurantAdapter adapter;
    private List<Restaurant> restaurantList;
    private SearchManager searchManager;
    private TextView sortScore, sortRating, sortDistance, sortReviews;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurant_list);

        setToolbarTitle("Nearby Restaurants");
        setBottomNavigationSelectedItem(R.id.nav_restaurants);

        searchManager = new SearchManager(this);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        restaurantList = new ArrayList<>();
        adapter = new RestaurantAdapter(restaurantList);
        recyclerView.setAdapter(adapter);

        // Initialize sort buttons
        sortScore = findViewById(R.id.sortScore);
        sortRating = findViewById(R.id.sortRating);
        sortDistance = findViewById(R.id.sortDistance);
        sortReviews = findViewById(R.id.sortReviews);

        sortScore.setOnClickListener(v -> sortByScore());
        sortRating.setOnClickListener(v -> sortByRating());
        sortDistance.setOnClickListener(v -> sortByDistance());
        sortReviews.setOnClickListener(v -> sortByReviews());

        // Check for saved search results first
        List<Place> savedPlaces = searchManager.getLastResults();
        if (savedPlaces != null && !savedPlaces.isEmpty()) {
            loadPlaces(savedPlaces);
        }

        // Also check for new search results from intent
        List<Place> places = (List<Place>) getIntent().getSerializableExtra("places");
        if (places != null && !places.isEmpty()) {
            loadPlaces(places);
            // Save the new search
            double lat = searchManager.getLastLatitude();
            double lng = searchManager.getLastLongitude();
            if (lat == 0 && lng == 0 && !places.isEmpty()) {
                // If no saved location, use the first place's location as approximate
                lat = places.get(0).getLat();
                lng = places.get(0).getLng();
            }
            searchManager.saveLastSearch(lat, lng, places);
        } else if (savedPlaces == null || savedPlaces.isEmpty()) {
            Toast.makeText(this, "No restaurants found", Toast.LENGTH_SHORT).show();
        }

        // Handle item click to open restaurant details
        adapter.setOnItemClickListener(restaurant -> {
            Intent intent = new Intent(RestaurantListActivity.this, RestaurantDetailActivity.class);
            intent.putExtra("restaurant", restaurant);
            startActivity(intent);
        });
    }

    private void sortByScore() {
        setActiveSort(sortScore);
        Collections.sort(restaurantList, (r1, r2) -> Double.compare(r2.getScore(), r1.getScore()));
        adapter.notifyDataSetChanged();
    }

    private void sortByRating() {
        setActiveSort(sortRating);
        Collections.sort(restaurantList, (r1, r2) -> Double.compare(r2.getRating(), r1.getRating()));
        adapter.notifyDataSetChanged();
    }

    private void sortByDistance() {
        setActiveSort(sortDistance);
        Collections.sort(restaurantList, (r1, r2) -> Double.compare(r1.getDistanceKm(), r2.getDistanceKm()));
        adapter.notifyDataSetChanged();
    }

    private void sortByReviews() {
        setActiveSort(sortReviews);
        Collections.sort(restaurantList, (r1, r2) -> Integer.compare(r2.getUserRatingsTotal(), r1.getUserRatingsTotal()));
        adapter.notifyDataSetChanged();
    }

    private void setActiveSort(TextView activeSort) {
        sortScore.setBackgroundResource(R.drawable.chip_background);
        sortScore.setTextColor(getColor(R.color.muted));
        sortRating.setBackgroundResource(R.drawable.chip_background);
        sortRating.setTextColor(getColor(R.color.muted));
        sortDistance.setBackgroundResource(R.drawable.chip_background);
        sortDistance.setTextColor(getColor(R.color.muted));
        sortReviews.setBackgroundResource(R.drawable.chip_background);
        sortReviews.setTextColor(getColor(R.color.muted));

        activeSort.setBackgroundResource(R.drawable.chip_background_active);
        activeSort.setTextColor(getColor(R.color.gold));
    }

    private void loadPlaces(List<Place> places) {
        restaurantList.clear();

        // Get the user's location from SearchManager
        double userLat = searchManager.getLastLatitude();
        double userLng = searchManager.getLastLongitude();

        // Save restaurant data for ChatActivity
        saveRestaurantsForChat(places);

        for (Place place : places) {
            Restaurant restaurant = new Restaurant(place.getName(), place.getRating(), place.getUser_ratings_total());
            restaurant.setPhotoReference(place.getPhotoReference());
            restaurant.setLat(place.getLat());
            restaurant.setLng(place.getLng());
            restaurant.setFormattedAddress(place.getFormattedAddress());
            restaurant.setPlaceId(place.getPlaceId());

            // Calculate and store distance
            double distance = DistanceCalculator.calculateDistanceKm(userLat, userLng, place.getLat(), place.getLng());
            restaurant.setDistanceKm(distance);

            restaurantList.add(restaurant);
        }
        // Sort by score descending initially
        sortByScore();
        adapter.notifyDataSetChanged();

        TextView resultsCount = findViewById(R.id.resultsCount);
        if (resultsCount != null) {
            resultsCount.setText(restaurantList.size() + " found");
        }
    }

    private void saveRestaurantsForChat(List<Place> places) {
        try {
            org.json.JSONArray jsonArray = new org.json.JSONArray();

            for (Place place : places) {
                org.json.JSONObject obj = new org.json.JSONObject();
                obj.put("name", place.getName());
                obj.put("rating", place.getRating());
                obj.put("reviews", place.getUser_ratings_total());
                obj.put("address", place.getFormattedAddress());
                jsonArray.put(obj);
            }

            android.content.SharedPreferences prefs = getSharedPreferences("restaurant_prefs", MODE_PRIVATE);
            android.content.SharedPreferences.Editor editor = prefs.edit();
            editor.putString("nearby_restaurants", jsonArray.toString());
            editor.apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
