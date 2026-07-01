package com.example.studentfood.presentation.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.studentfood.R;
import com.example.studentfood.domain.model.Image;

import java.util.List;

public class ImageEditAdapter extends RecyclerView.Adapter<ImageEditAdapter.ImageViewHolder> {

    private List<Image> images;
    private OnImageDeleteListener deleteListener;

    public interface OnImageDeleteListener {
        void onDelete(int position);
    }

    public ImageEditAdapter(List<Image> images, OnImageDeleteListener deleteListener) {
        this.images = images;
        this.deleteListener = deleteListener;
    }

    public void updateData(List<Image> newImages) {
        this.images = newImages;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_media_preview, parent, false);
        return new ImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
        Image image = images.get(position);
        
        // Load different content based on image type
        if (image.getType() == Image.ImageType.VIDEO) {
            // For videos, load thumbnail and show video indicator
            Glide.with(holder.itemView.getContext())
                    .load(image.getImageValue())
                    .placeholder(R.drawable.ic_video)
                    .frame(1000000) // Get frame from 1 second
                    .into(holder.imgItem);
            
            // Show video indicator overlay
            holder.videoIndicator.setVisibility(View.VISIBLE);
        } else {
            // For images, load normally
            Glide.with(holder.itemView.getContext())
                    .load(image.getImageValue())
                    .placeholder(R.drawable.ic_placeholder)
                    .into(holder.imgItem);
            
            // Hide video indicator
            holder.videoIndicator.setVisibility(View.GONE);
        }

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDelete(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return images.size();
    }

    static class ImageViewHolder extends RecyclerView.ViewHolder {
        ImageView imgItem;
        View btnDelete;
        ImageView videoIndicator;

        public ImageViewHolder(@NonNull View itemView) {
            super(itemView);
            imgItem = itemView.findViewById(R.id.imgPreview);
            btnDelete = itemView.findViewById(R.id.btnRemove);
            videoIndicator = itemView.findViewById(R.id.icVideo);
        }
    }
}
