package com.example.foodscore_bsaila;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RestaurantDetailActivity extends BaseActivity implements OnMapReadyCallback, ReviewDialogFragment.ReviewSubmitCallback {

    private static final String TAG = "RestaurantDetail";
    private Restaurant restaurant;
    private GoogleMap mMap;
    private List<UserReview> userReviews;
    private ReviewPostAdapter userReviewAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurant_detail);

        restaurant = (Restaurant) getIntent().getSerializableExtra("restaurant");

        setToolbarTitle(restaurant != null ? restaurant.getName() : "Restaurant Details");

        if (restaurant != null) {
            TextView nameTextView = findViewById(R.id.detailNameTextView);
            TextView ratingTextView = findViewById(R.id.detailRatingTextView);
            TextView reviewsTextView = findViewById(R.id.detailReviewsTextView);
            TextView classificationTextView = findViewById(R.id.detailClassificationTextView);
            TextView scoreTextView = findViewById(R.id.detailScoreTextView);
            TextView addressTextView = findViewById(R.id.detailAddressTextView);
            TextView distanceTextView = findViewById(R.id.detailDistanceTextView);
            ImageView photoImageView = findViewById(R.id.detailPhotoImageView);
            Button navigateButton = findViewById(R.id.navigateButton);

            nameTextView.setText(restaurant.getName());
            ratingTextView.setText(String.format("%.1f", restaurant.getRating()));
            reviewsTextView.setText(String.valueOf(restaurant.getUserRatingsTotal()));
            classificationTextView.setText(restaurant.getClassification());
            scoreTextView.setText(String.format("%.0f", restaurant.getScore() * 20));
            addressTextView.setText(restaurant.getFormattedAddress() != null ? restaurant.getFormattedAddress() : "Address not available");

            if (distanceTextView != null) {
                String distanceText = String.format("%.2f km away", restaurant.getDistanceKm());
                distanceTextView.setText(distanceText);
            }

            if (restaurant.getPhotoReference() != null) {
                String photoUrl = "https://maps.googleapis.com/maps/api/place/photo?maxwidth=400&photoreference=" + restaurant.getPhotoReference() + "&key=" + getString(R.string.google_places_api_key);
                Glide.with(this)
                        .load(photoUrl)
                        .placeholder(R.drawable.ic_launcher_background)
                        .into(photoImageView);
            } else {
                photoImageView.setImageResource(R.drawable.ic_launcher_background);
            }

            SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.map);
            if (mapFragment != null) {
                mapFragment.getMapAsync(this);
            }

            navigateButton.setOnClickListener(v -> {
                double lat = restaurant.getLat();
                double lng = restaurant.getLng();
                if (lat != 0 && lng != 0) {
                    String uri = String.format("geo:%.6f,%.6f", lat, lng);
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                    intent.setPackage("com.google.android.apps.maps");
                    if (intent.resolveActivity(getPackageManager()) != null) {
                        startActivity(intent);
                    } else {
                        String webUri = String.format("https://maps.google.com/?q=%f,%f", lat, lng);
                        Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(webUri));
                        startActivity(webIntent);
                    }
                } else {
                    Toast.makeText(this, "Location coordinates not available", Toast.LENGTH_SHORT).show();
                }
            });

            MaterialButton addReviewButton = findViewById(R.id.addReviewButton);
            if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                addReviewButton.setOnClickListener(v -> openReviewDialog());
            } else {
                addReviewButton.setText("Login to Review");
                addReviewButton.setEnabled(false);
            }

            userReviews = new ArrayList<>();
            userReviewAdapter = new ReviewPostAdapter(userReviews);
            RecyclerView userReviewsRecyclerView = findViewById(R.id.userReviewsRecyclerView);
            if (userReviewsRecyclerView != null) {
                userReviewsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
                userReviewsRecyclerView.setAdapter(userReviewAdapter);
            }

            if (restaurant.getPlaceId() != null) {
                fetchReviews(restaurant.getPlaceId());
                loadUserReviewsFromFirestore();
            }
        }
    }

    private void fetchReviews(String placeId) {
        String apiKey = getString(R.string.google_places_api_key);
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://maps.googleapis.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        PlacesApiService apiService = retrofit.create(PlacesApiService.class);
        apiService.getPlaceDetails(placeId, "reviews", apiKey).enqueue(new Callback<PlaceDetailsResponse>() {
            @Override
            public void onResponse(Call<PlaceDetailsResponse> call, Response<PlaceDetailsResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getResult() != null) {
                    List<Review> reviews = response.body().getResult().getReviews();
                    if (reviews != null && !reviews.isEmpty()) {
                        RecyclerView reviewsRecyclerView = findViewById(R.id.reviewsRecyclerView);
                        if (reviewsRecyclerView != null) {
                            reviewsRecyclerView.setLayoutManager(new LinearLayoutManager(RestaurantDetailActivity.this));
                            ReviewAdapter reviewAdapter = new ReviewAdapter(reviews);
                            reviewsRecyclerView.setAdapter(reviewAdapter);
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<PlaceDetailsResponse> call, Throwable t) {
                Toast.makeText(RestaurantDetailActivity.this, "Failed to load reviews", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openReviewDialog() {
        ReviewDialogFragment dialog = ReviewDialogFragment.newInstance(
                restaurant.getPlaceId(),
                this
        );
        dialog.show(getSupportFragmentManager(), "review_dialog");
    }

    @Override
    public void onReviewSubmitted(UserReview review) {
        userReviews.add(0, review);
        userReviewAdapter.notifyItemInserted(0);

        RecyclerView userReviewsRecyclerView = findViewById(R.id.userReviewsRecyclerView);
        if (userReviewsRecyclerView != null) {
            userReviewsRecyclerView.scrollToPosition(0);
        }

        Toast.makeText(this, "Review submitted successfully!", Toast.LENGTH_SHORT).show();
        loadUserReviewsFromFirestore();
    }

     private void loadUserReviewsFromFirestore() {
         if (restaurant == null || restaurant.getPlaceId() == null) {
             Log.w(TAG, "Restaurant or placeId is null");
             return;
         }

         FirebaseFirestore db = FirebaseFirestore.getInstance();
         
         Log.d(TAG, "Loading reviews for placeId: " + restaurant.getPlaceId());
         
         // Query all reviews for this restaurant (without orderBy to avoid index requirement)
         db.collection("reviews")
                 .whereEqualTo("placeId", restaurant.getPlaceId())
                 .limit(100)  // Load up to 100 reviews
                 .get()
                 .addOnSuccessListener(querySnapshot -> {
                     userReviews.clear();
                     Log.d(TAG, "Query returned: " + (querySnapshot != null ? querySnapshot.size() : 0) + " documents");
                     
                     if (querySnapshot != null && !querySnapshot.isEmpty()) {
                         querySnapshot.getDocuments().forEach(doc -> {
                             try {
                                 UserReview review = doc.toObject(UserReview.class);
                                 if (review != null) {
                                     review.setId(doc.getId());
                                     userReviews.add(review);
                                     Log.d(TAG, "Added review: " + review.getText().substring(0, Math.min(20, review.getText().length())));
                                 }
                             } catch (Exception e) {
                                 Log.e(TAG, "Error parsing review: " + e.getMessage(), e);
                             }
                         });
                         // Sort reviews by timestamp (newest first) - manual sorting instead of orderBy
                         userReviews.sort((r1, r2) -> Long.compare(r2.getTimestamp(), r1.getTimestamp()));
                     } else {
                         Log.w(TAG, "Query snapshot is empty or null");
                     }
                     
                     userReviewAdapter.notifyDataSetChanged();
                     Log.d(TAG, "Total loaded reviews: " + userReviews.size());
                 })
                 .addOnFailureListener(e -> {
                     Log.e(TAG, "Failed to load reviews from Firestore: " + e.getMessage(), e);
                     Toast.makeText(this, "Error loading reviews: " + e.getMessage(), Toast.LENGTH_LONG).show();
                 });
     }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        if (restaurant != null) {
            double lat = restaurant.getLat();
            double lng = restaurant.getLng();
            if (lat != 0 || lng != 0) {
                LatLng location = new LatLng(lat, lng);
                mMap.addMarker(new MarkerOptions().position(location).title(restaurant.getName()));
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 15));
            } else {
                LatLng defaultLocation = new LatLng(33.5731, -7.5898);
                mMap.addMarker(new MarkerOptions().position(defaultLocation).title("Location not available"));
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10));
            }
        }
    }
}
