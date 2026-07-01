package com.example.studentfood.presentation.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.studentfood.R;

import java.util.List;

public class BannerGridAdapter extends RecyclerView.Adapter<BannerGridAdapter.BannerGridViewHolder> {
    
    private List<String> bannerUris;
    private Context context;
    private OnBannerItemClickListener listener;
    
    public interface OnBannerItemClickListener {
        void onDeleteClick(int position);
    }
    
    public BannerGridAdapter(Context context, List<String> bannerUris) {
        this.context = context;
        this.bannerUris = bannerUris;
    }
    
    public void setOnBannerItemClickListener(OnBannerItemClickListener listener) {
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public BannerGridViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_selected_photo, parent, false);
        return new BannerGridViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull BannerGridViewHolder holder, int position) {
        String uri = bannerUris.get(position);
        
        // Load image using Glide
        Glide.with(context)
                .load(uri)
                .placeholder(R.drawable.ic_restaurant)
                .error(R.drawable.ic_restaurant)
                .centerCrop()
                .into(holder.imgBannerItem);
        
        // Set delete button click listener
        holder.btnDeleteBannerItem.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(position);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return bannerUris.size();
    }
    
    public void updateData(List<String> newUris) {
        this.bannerUris = newUris;
        notifyDataSetChanged();
    }
    
    static class BannerGridViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBannerItem;
        ImageView btnDeleteBannerItem;
        
        public BannerGridViewHolder(@NonNull View itemView) {
            super(itemView);
            imgBannerItem = itemView.findViewById(R.id.imgBannerItem);
            btnDeleteBannerItem = itemView.findViewById(R.id.btnDeleteBannerItem);
        }
    }
}
