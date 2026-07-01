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

public class BannerAdapter extends RecyclerView.Adapter<BannerAdapter.BannerViewHolder> {
    
    private List<String> bannerUris;
    private Context context;
    private OnBannerClickListener listener;
    
    public interface OnBannerClickListener {
        void onBannerClick(int position);
        void onBannerLongClick(int position);
    }
    
    public BannerAdapter(Context context, List<String> bannerUris) {
        this.context = context;
        this.bannerUris = bannerUris;
    }
    
    public void setOnBannerClickListener(OnBannerClickListener listener) {
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public BannerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_banner_image, parent, false);
        return new BannerViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull BannerViewHolder holder, int position) {
        String uri = bannerUris.get(position);
        
        // Load image using Glide
        Glide.with(context)
                .load(uri)
                .placeholder(R.drawable.ic_restaurant)
                .error(R.drawable.ic_restaurant)
                .centerCrop()
                .into(holder.imgBanner);
        
        // Set click listeners
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onBannerClick(position);
            }
        });
        
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onBannerLongClick(position);
            }
            return true;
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
    
    public String getItem(int position) {
        return bannerUris.get(position);
    }
    
    static class BannerViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBanner;
        
        public BannerViewHolder(@NonNull View itemView) {
            super(itemView);
            imgBanner = itemView.findViewById(R.id.imgBanner);
        }
    }
}
