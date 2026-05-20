package com.example.foodscore_bsaila;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {

    private List<Review> reviewList;

    public ReviewAdapter(List<Review> reviewList) {
        this.reviewList = reviewList;
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        Review review = reviewList.get(position);
        holder.authorNameTextView.setText(review.getAuthor_name());
        holder.reviewTextView.setText(review.getText());
        holder.ratingBar.setRating((float) review.getRating());

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        String date = sdf.format(new Date(review.getTime() * 1000));
        holder.dateTextView.setText(date);

        if (review.getProfile_photo_url() != null) {
            Glide.with(holder.itemView.getContext())
                    .load(review.getProfile_photo_url())
                    .circleCrop()
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(holder.authorPhotoImageView);
        } else {
            holder.authorPhotoImageView.setImageResource(R.drawable.ic_launcher_background);
        }
    }

    @Override
    public int getItemCount() {
        return reviewList.size();
    }

    public static class ReviewViewHolder extends RecyclerView.ViewHolder {
        TextView authorNameTextView;
        TextView reviewTextView;
        TextView dateTextView;
        RatingBar ratingBar;
        ImageView authorPhotoImageView;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            authorNameTextView = itemView.findViewById(R.id.authorNameTextView);
            reviewTextView = itemView.findViewById(R.id.reviewTextView);
            dateTextView = itemView.findViewById(R.id.dateTextView);
            ratingBar = itemView.findViewById(R.id.ratingBar);
            authorPhotoImageView = itemView.findViewById(R.id.authorPhotoImageView);
        }
    }
}
