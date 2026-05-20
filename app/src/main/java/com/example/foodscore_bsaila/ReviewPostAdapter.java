package com.example.foodscore_bsaila;

import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReviewPostAdapter extends RecyclerView.Adapter<ReviewPostAdapter.ReviewViewHolder> {
    private List<UserReview> userReviews;

    public ReviewPostAdapter(List<UserReview> userReviews) {
        this.userReviews = userReviews;
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user_review, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        UserReview review = userReviews.get(position);

        holder.userNameTextView.setText(review.getUserName());
        holder.reviewTextView.setText(review.getText());
        holder.ratingBar.setRating((float) review.getRating());

        // Format timestamp
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        String date = sdf.format(new Date(review.getTimestamp()));
        holder.dateTextView.setText(date);

        // Load photo from local device storage
        if (review.getPhotoPath() != null && !review.getPhotoPath().isEmpty()) {
            // Use PhotoManager to load photo from local storage
            Bitmap photoBitmap = PhotoManager.loadPhotoFromLocalStorage(review.getPhotoPath());
            if (photoBitmap != null) {
                holder.photoImageView.setImageBitmap(photoBitmap);
                holder.photoImageView.setVisibility(View.VISIBLE);
            } else {
                holder.photoImageView.setVisibility(View.GONE);
            }
        } else {
            holder.photoImageView.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return userReviews.size();
    }

    public static class ReviewViewHolder extends RecyclerView.ViewHolder {
        TextView userNameTextView;
        TextView reviewTextView;
        TextView dateTextView;
        RatingBar ratingBar;
        ImageView photoImageView;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            userNameTextView = itemView.findViewById(R.id.review_user_name);
            reviewTextView = itemView.findViewById(R.id.review_text);
            dateTextView = itemView.findViewById(R.id.review_date);
            ratingBar = itemView.findViewById(R.id.review_rating);
            photoImageView = itemView.findViewById(R.id.review_photo);
        }
    }
}
