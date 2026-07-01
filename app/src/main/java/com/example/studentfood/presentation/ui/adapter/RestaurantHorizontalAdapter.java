package com.example.studentfood.presentation.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.studentfood.R;
import com.example.studentfood.domain.model.Place;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter for Restaurant (Place) items in horizontal layout
 */
public class RestaurantHorizontalAdapter extends RecyclerView.Adapter<RestaurantHorizontalAdapter.ViewHolder> {

    public interface OnRestaurantClickListener {
        void onRestaurantClick(Place place);
    }

    private final Context context;
    private final List<Place> items = new ArrayList<>();
    private OnRestaurantClickListener listener;

    public RestaurantHorizontalAdapter(Context context, List<Place> list) {
        this.context = context;
        this.items.addAll(list);
    }

    public void setOnPlaceClickListener(OnRestaurantClickListener listener) {
        this.listener = listener;
    }

    public void setOnRestaurantClickListener(OnRestaurantClickListener listener) {
        this.listener = listener;
    }

    public void updateRestaurants(List<Place> restaurants) {
        items.clear();
        if (restaurants != null) {
            items.addAll(restaurants);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position) == null ? 1 : 0;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId = (viewType == 1) ? R.layout.item_shimmer_hori : R.layout.item_place_hori;
        View view = LayoutInflater.from(context).inflate(layoutId, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Place place = items.get(position);
        if (place == null) return;
        
        // Set restaurant name
        if (holder.txtRestaurantName != null) {
            holder.txtRestaurantName.setText(place.getPlaceName());
        }
        
        // Set rating
        if (holder.txtRating != null) {
            holder.txtRating.setText(String.format("%.1f", place.getRating()));
        }
        
        // Set total reviews if available
        if (holder.txtTotalReviews != null) {
            if (place.getTotalReviews() > 0) {
                holder.txtTotalReviews.setText("(+" + place.getTotalReviews() + ")");
            } else {
                holder.txtTotalReviews.setText("(+0)");
            }
        }
        
        // Set distance if available
        if (holder.txtDistance != null) {
            if (place.getDistance() > 0) {
                holder.txtDistance.setText(String.format("%.1f km", place.getDistance()));
            } else {
                holder.txtDistance.setText("N/A");
            }
        }
        
        // Set price range if available
        if (holder.txtPriceRange != null) {
            if (place.getMinPrice() > 0 && place.getMaxPrice() > 0) {
                holder.txtPriceRange.setText(String.format("%,dđ - %,dđ", 
                    (int)place.getMinPrice(), (int)place.getMaxPrice()));
            } else {
                holder.txtPriceRange.setText("Chưa cập nhật giá");
            }
        }
        
        // Load restaurant image
        if (holder.imgRestaurant != null) {
            loadRestaurantImage(holder.imgRestaurant, place);
        }
        
        // Set click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRestaurantClick(place);
            }
        });
    }

    private void loadRestaurantImage(ImageView imageView, Place place) {
        // User's required logic: Default icon, only use image if uploaded
        java.util.List<String> imageUrls = place.getImageUrls();
        if (imageUrls != null && !imageUrls.isEmpty()) {
            // User uploaded image exists - use it
            String firstImageUrl = imageUrls.get(0);
            Glide.with(context)
                    .load(firstImageUrl)
                    .placeholder(R.drawable.ic_rice_bowl)
                    .error(R.drawable.ic_rice_bowl)
                    .centerCrop()
                    .into(imageView);
        } else {
            // No user uploaded image - use restaurant icon as default
            imageView.setImageResource(R.drawable.ic_rice_bowl);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /**
     * Get restaurant at position
     */
    public Place getRestaurant(int position) {
        if (position >= 0 && position < items.size()) {
            return items.get(position);
        }
        return null;
    }

    /**
     * Get all restaurants
     */
    public List<Place> getAllRestaurants() {
        return new ArrayList<>(items);
    }


    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgRestaurant;
        TextView txtRestaurantName;
        TextView txtRating;
        TextView txtTotalReviews;
        TextView txtDistance;
        TextView txtPriceRange;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            
            imgRestaurant = itemView.findViewById(R.id.imgRestaurant);
            txtRestaurantName = itemView.findViewById(R.id.txtRestaurantName);
            txtRating = itemView.findViewById(R.id.txtRating);
            txtTotalReviews = itemView.findViewById(R.id.txtTotalReviews);
            txtDistance = itemView.findViewById(R.id.txtDistance);
            txtPriceRange = itemView.findViewById(R.id.txtPriceRange);
        }
    }
}
