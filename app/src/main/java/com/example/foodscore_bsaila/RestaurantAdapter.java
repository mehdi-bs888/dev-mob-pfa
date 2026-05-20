package com.example.foodscore_bsaila;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class RestaurantAdapter extends RecyclerView.Adapter<RestaurantAdapter.RestaurantViewHolder> {

    private List<Restaurant> restaurantList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Restaurant restaurant);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public RestaurantAdapter(List<Restaurant> restaurantList) {
        this.restaurantList = restaurantList;
    }

    @NonNull
    @Override
    public RestaurantViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_restaurant, parent, false);
        return new RestaurantViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RestaurantViewHolder holder, int position) {
        Restaurant restaurant = restaurantList.get(position);
        holder.nameTextView.setText(restaurant.getName());
        holder.ratingTextView.setText(String.valueOf(restaurant.getRating()));
        holder.reviewsTextView.setText("· " + restaurant.getUserRatingsTotal() + " reviews");
        holder.classificationTextView.setText(restaurant.getClassification());
        holder.scoreTextView.setText(String.valueOf((int) Math.round(restaurant.getScore() * 20)));
        holder.distanceTextView.setText(String.format("%.2f km", restaurant.getDistanceKm()));

        int rank = position + 1;
        holder.rankTextView.setText(String.valueOf(rank));
        if (rank == 1) {
            holder.rankTextView.setBackgroundResource(R.drawable.rank_badge_top);
            holder.rankTextView.setTextColor(holder.itemView.getContext().getColor(R.color.obsidian));
        } else {
            holder.rankTextView.setBackgroundResource(R.drawable.rank_badge);
            holder.rankTextView.setTextColor(holder.itemView.getContext().getColor(R.color.gold));
        }

        String classification = restaurant.getClassification();
        if ("Excellent".equalsIgnoreCase(classification)) {
            holder.classificationTextView.setBackgroundResource(R.drawable.badge_excellent);
            holder.classificationTextView.setTextColor(holder.itemView.getContext().getColor(R.color.gold));
        } else if ("Good".equalsIgnoreCase(classification)) {
            holder.classificationTextView.setBackgroundResource(R.drawable.badge_good);
            holder.classificationTextView.setTextColor(holder.itemView.getContext().getColor(R.color.good_green));
        } else {
            holder.classificationTextView.setBackgroundResource(R.drawable.badge_average);
            holder.classificationTextView.setTextColor(holder.itemView.getContext().getColor(R.color.muted));
        }

        if (restaurant.getPhotoReference() != null) {
            String photoUrl = "https://maps.googleapis.com/maps/api/place/photo?maxwidth=400&photoreference=" + restaurant.getPhotoReference() + "&key=" + holder.itemView.getContext().getString(R.string.google_places_api_key);
            Glide.with(holder.itemView.getContext())
                    .load(photoUrl)
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(holder.restaurantImageView);
        } else {
            holder.restaurantImageView.setImageResource(R.drawable.ic_launcher_background);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(restaurant);
            }
        });
    }

    @Override
    public int getItemCount() {
        return restaurantList.size();
    }

    public static class RestaurantViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        TextView ratingTextView;
        TextView reviewsTextView;
        TextView classificationTextView;
        TextView scoreTextView;
        TextView rankTextView;
        TextView distanceTextView;
        ImageView restaurantImageView;

        public RestaurantViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.nameTextView);
            ratingTextView = itemView.findViewById(R.id.ratingTextView);
            reviewsTextView = itemView.findViewById(R.id.reviewsTextView);
            classificationTextView = itemView.findViewById(R.id.classificationTextView);
            scoreTextView = itemView.findViewById(R.id.scoreTextView);
            rankTextView = itemView.findViewById(R.id.rankTextView);
            distanceTextView = itemView.findViewById(R.id.distanceTextView);
            restaurantImageView = itemView.findViewById(R.id.restaurantImageView);
        }
    }
}
