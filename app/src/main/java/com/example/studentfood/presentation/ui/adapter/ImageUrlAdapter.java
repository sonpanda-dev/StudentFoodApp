package com.example.studentfood.presentation.ui.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.studentfood.R;
import com.example.studentfood.domain.model.Image;
import com.example.studentfood.presentation.ui.activity.ImageFullActivity;

import java.util.ArrayList;
import java.util.List;

public class ImageUrlAdapter extends RecyclerView.Adapter<ImageUrlAdapter.ImageViewHolder> {

    private List<Image> images;
    private boolean isClickable = true; // Flag để kiểm soát việc click xem ảnh to

    public ImageUrlAdapter(List<Image> images) {
        this.images = images != null ? images : new ArrayList<>();
    }

    public ImageUrlAdapter(List<Image> images, boolean isClickable) {
        this.images = images != null ? images : new ArrayList<>();
        this.isClickable = isClickable;
    }

    public void setData(List<Image> newList) {
        this.images = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_image, parent, false);
        return new ImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
        String url = images.get(position).getImageValue();

        Glide.with(holder.itemView.getContext())
                .load(url)
                .centerCrop()
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_placeholder)
                .into(holder.img);

        // Chỉ set click listener nếu isClickable = true
        if (isClickable) {
            holder.img.setOnClickListener(v -> {
                int pos = holder.getBindingAdapterPosition();
                if (pos == RecyclerView.NO_POSITION) return;

                Context context = v.getContext();
                Intent intent = new Intent(context, ImageFullActivity.class);
                intent.putExtra("image_url", images.get(pos).getImageValue());
                context.startActivity(intent);
            });
        } else {
            // Nếu không cho click xem ảnh riêng, hãy để click trôi lên view cha (CardView)
            holder.img.setOnClickListener(null);
            holder.img.setClickable(false);
        }
    }

    @Override
    public int getItemCount() {
        return images.size();
    }

    static class ImageViewHolder extends RecyclerView.ViewHolder {
        ImageView img;

        public ImageViewHolder(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgReview);
        }
    }
}