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
 * FavoritePlaceAdapter - Adapter for favorite places list
 */
public class FavoritePlaceAdapter extends RecyclerView.Adapter<FavoritePlaceAdapter.ViewHolder> {
    
    private List<Place> favorites;
    private OnFavoriteClickListener listener;
    private Context context;
    
    public interface OnFavoriteClickListener {
        void onFavoriteClick(Place favorite);
        void onFavoriteRemove(Place favorite);
        void onFavoriteShare(Place favorite);
    }
    
    public FavoritePlaceAdapter(List<Place> favorites) {
        this.favorites = favorites != null ? favorites : new ArrayList<>();
    }
    
    public void setOnFavoriteClickListener(OnFavoriteClickListener listener) {
        this.listener = listener;
    }
    
    public void setFavorites(List<Place> favorites) {
        this.favorites = favorites != null ? favorites : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_favorite_grid, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Place favorite = favorites.get(position);
        holder.bind(favorite);
    }
    
    @Override
    public int getItemCount() {
        return favorites.size();
    }
    
    class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgRestaurant, imgRemove;
        TextView txtName, txtAddress, txtDistance, txtRating;
        View btnShare, btnGoTo;
        
        ViewHolder(View itemView) {
            super(itemView);
            
            imgRestaurant = itemView.findViewById(R.id.imgRestaurant);
            imgRemove = itemView.findViewById(R.id.imgRemove);
            txtName = itemView.findViewById(R.id.txtName);
            txtAddress = itemView.findViewById(R.id.txtAddress);
            txtDistance = itemView.findViewById(R.id.txtDistance);
            txtRating = itemView.findViewById(R.id.txtRating);
            btnShare = itemView.findViewById(R.id.btnShare);
            btnGoTo = itemView.findViewById(R.id.btnGoTo);
        }
        
        void bind(Place favorite) {
            // Place info
            txtName.setText(safeText(favorite.getName(), "Địa điểm"));
            txtAddress.setText(safeText(favorite.getAddress(), "Chưa có địa chỉ"));

            // Distance info - assuming distance might be available or calculated
            double distance = 0; // Placeholder
            if (distance > 0) {
                if (distance < 1) {
                    txtDistance.setText(String.format("%d m", (int) (distance * 1000)));
                } else {
                    txtDistance.setText(String.format("%.1f km", distance));
                }
            } else {
                txtDistance.setText("--- km");
            }

            // Rating
            float rating = favorite.getRating();
            txtRating.setText(String.format("%.1f", rating));

            // Place image - use icon if no custom image
            String imageUrl = null;
            if (favorite.getImages() != null && !favorite.getImages().isEmpty()) {
                imageUrl = favorite.getImages().get(0).getUrl();
            }

            if (imageUrl == null || imageUrl.trim().isEmpty()) {
                imageUrl = "android.resource://" + context.getPackageName() + "/" + R.drawable.ic_rice_bowl;
            }

            Glide.with(context)
                .load(imageUrl)
                .placeholder(R.drawable.ic_rice_bowl)
                .error(R.drawable.ic_rice_bowl)
                .centerCrop()
                .into(imgRestaurant);
            
            // Click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFavoriteClick(favorite);
                }
            });
            
            btnShare.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFavoriteShare(favorite);
                }
            });
            
            btnGoTo.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFavoriteClick(favorite);
                }
            });
            
            imgRemove.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFavoriteRemove(favorite);
                }
            });
        }

        private String safeText(String value, String fallback) {
            return value == null || value.trim().isEmpty() ? fallback : value;
        }
    }
}
