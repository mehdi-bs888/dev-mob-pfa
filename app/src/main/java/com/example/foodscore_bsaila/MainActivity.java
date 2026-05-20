package com.example.foodscore_bsaila;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.ViewGroup;
import android.view.View;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends BaseActivity {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private FusedLocationProviderClient fusedLocationClient;
    private Button findButton;
    private Spinner cuisineSpinner;
    private PlacesApiService apiService;
    private String apiKey;
    private SearchManager searchManager;
    private SettingsManager settingsManager;

    private TextView locationTextView;
    private TextView radiusTextView;

    private String selectedCuisine = "restaurants";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setToolbarTitle("FoodScore");
        setBottomNavigationSelectedItem(R.id.nav_home);

        searchManager = new SearchManager(this);
        settingsManager = new SettingsManager(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        locationTextView = findViewById(R.id.locationTextView);
        radiusTextView = findViewById(R.id.radiusTextView);
        updateRadiusDisplay();

        // Setup cuisine type spinner
        cuisineSpinner = findViewById(R.id.cuisineSpinner);
        setupCuisineSpinner();

        findButton = findViewById(R.id.findButton);
        findButton.setOnClickListener(v -> {
            if (checkLocationPermission()) {
                getCurrentLocation();
            } else {
                requestLocationPermission();
            }
        });

        apiKey = getString(R.string.google_places_api_key);
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://maps.googleapis.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(PlacesApiService.class);
    }

    private void setupCuisineSpinner() {
        String[] cuisines = {
            "All Restaurants",
            "Italian",
            "Chinese",
            "Japanese",
            "Indian",
            "Mexican",
            "American",
            "Thai",
            "Mediterranean",
            "Korean",
            "Vietnamese",
            "French",
            "Spanish",
            "Turkish",
            "Pizza",
            "Seafood",
            "Steakhouse",
            "Vegetarian",
            "Cafe",
            "Fast Food"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this,
            android.R.layout.simple_spinner_item, cuisines) {
            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                if (view instanceof TextView) {
                    ((TextView) view).setTextColor(getColor(R.color.obsidian));
                    ((TextView) view).setBackgroundColor(getColor(R.color.obsidian_3));
                }
                return view;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        cuisineSpinner.setAdapter(adapter);

        cuisineSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                String selected = cuisines[position];
                selectedCuisine = selected.equals("All Restaurants") ? "restaurants" : selected;
                if (view instanceof TextView) {
                    ((TextView) view).setTextColor(getColor(R.color.text_on_dark));
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                selectedCuisine = "restaurants";
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateRadiusDisplay();
    }

    private void updateRadiusDisplay() {
        int radius = settingsManager.getSearchRadius();
        if (radiusTextView != null) {
            radiusTextView.setText("Within " + radius + " km radius");
        }
    }

    private boolean checkLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestLocationPermission() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void getCurrentLocation() {
        if (!isLocationEnabled()) {
            Toast.makeText(this, "Please enable location services", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            startActivity(intent);
            return;
        }
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, new com.google.android.gms.tasks.OnSuccessListener<Location>() {
                    @Override
                    public void onSuccess(Location location) {
                        if (location != null) {
                            if (locationTextView != null) {
                                locationTextView.setText("GPS Active · " + String.format("%.4f, %.4f", location.getLatitude(), location.getLongitude()));
                            }
                            fetchNearbyRestaurants(location.getLatitude(), location.getLongitude());
                        } else {
                            Toast.makeText(MainActivity.this, "Unable to get location", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private boolean isLocationEnabled() {
        LocationManager locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
               locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
    }

    private void fetchNearbyRestaurants(double lat, double lng) {
        int radiusMeters = settingsManager.getSearchRadius() * 1000;
        fetchRestaurantsPage(lat, lng, radiusMeters, null, new ArrayList<>());
    }

    private void fetchRestaurantsPage(double lat, double lng, int radiusMeters, String pageToken, List<Place> accumulatedResults) {
        Callback<PlacesResponse> callback = new Callback<PlacesResponse>() {
            @Override
            public void onResponse(Call<PlacesResponse> call, Response<PlacesResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Result> results = response.body().getResults();
                    if (results != null) {
                        for (Result r : results) {
                            // Calculate distance from user location
                            double distance = DistanceCalculator.calculateDistanceMeters(lat, lng, r.getLat(), r.getLng());
                            
                            // Only include restaurants within the specified radius
                            if (distance <= radiusMeters) {
                                Place p = new Place();
                                p.setName(r.getName());
                                p.setRating(r.getRating());
                                p.setUser_ratings_total(r.getUser_ratings_total());
                                if (r.getPhotos() != null && !r.getPhotos().isEmpty()) {
                                    p.setPhotoReference(r.getPhotos().get(0).getPhoto_reference());
                                }
                                p.setLat(r.getLat());
                                p.setLng(r.getLng());
                                p.setFormattedAddress(r.getFormatted_address());
                                p.setPlaceId(r.getPlace_id());
                                accumulatedResults.add(p);
                            }
                        }
                    }
                    
                    // Check if there are more pages
                    String nextPageToken = response.body().getNextPageToken();
                    if (nextPageToken != null && !nextPageToken.isEmpty() && accumulatedResults.size() < 60) {
                        // Wait a bit before fetching next page (API requirement)
                        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                            fetchRestaurantsPage(lat, lng, radiusMeters, nextPageToken, accumulatedResults);
                        }, 1500);
                    } else {
                        // Done fetching all pages
                        if (!accumulatedResults.isEmpty()) {
                            searchManager.saveLastSearch(lat, lng, accumulatedResults);
                            Intent intent = new Intent(MainActivity.this, RestaurantListActivity.class);
                            intent.putExtra("places", new ArrayList<>(accumulatedResults));
                            startActivity(intent);
                        } else {
                            Toast.makeText(MainActivity.this, "No restaurants found within " + settingsManager.getSearchRadius() + " km", Toast.LENGTH_SHORT).show();
                        }
                    }
                } else {
                    String errorMsg = "API call failed: " + response.code() + " " + response.message();
                    if (response.errorBody() != null) {
                        try {
                            errorMsg += " - " + response.errorBody().string();
                        } catch (Exception e) {
                            errorMsg += " - Error reading body";
                        }
                    }
                    Toast.makeText(MainActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<PlacesResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "API call failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };
        
        // Make the API call with or without page token
        if (pageToken == null) {
            apiService.searchPlaces(selectedCuisine, lat + "," + lng, radiusMeters, apiKey).enqueue(callback);
        } else {
            apiService.searchPlacesWithPageToken(selectedCuisine, lat + "," + lng, radiusMeters, pageToken, apiKey).enqueue(callback);
        }
    }
}
