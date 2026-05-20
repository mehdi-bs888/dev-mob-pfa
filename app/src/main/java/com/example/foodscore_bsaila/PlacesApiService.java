package com.example.foodscore_bsaila;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface PlacesApiService {
    @GET("maps/api/place/textsearch/json")
    Call<PlacesResponse> searchPlaces(@Query("query") String query, @Query("location") String location, @Query("radius") int radius, @Query("key") String key);

    @GET("maps/api/place/textsearch/json")
    Call<PlacesResponse> searchPlacesWithPageToken(@Query("query") String query, @Query("location") String location, @Query("radius") int radius, @Query("pagetoken") String pageToken, @Query("key") String key);

    @GET("maps/api/place/details/json")
    Call<PlaceDetailsResponse> getPlaceDetails(@Query("place_id") String placeId, @Query("fields") String fields, @Query("key") String key);
}
