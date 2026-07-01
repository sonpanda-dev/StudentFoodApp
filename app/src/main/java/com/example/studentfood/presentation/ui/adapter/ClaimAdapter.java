package com.example.studentfood.presentation.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.studentfood.R;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ClaimAdapter extends RecyclerView.Adapter<ClaimAdapter.ViewHolder> {

    private final List<Map<String, Object>> claims;
    private final OnClaimActionListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    public interface OnClaimActionListener {
        void onApprove(Map<String, Object> claim);
        void onReject(Map<String, Object> claim);
        void onImageClick(String imageUrl);
    }

    public ClaimAdapter(List<Map<String, Object>> claims, OnClaimActionListener listener) {
        this.claims = claims;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_restaurant_claim, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map<String, Object> claim = claims.get(position);
        
        holder.tvRestaurantName.setText((String) claim.get("restaurantName"));
        holder.tvOwnerInfo.setText("Chủ quán: " + claim.get("ownerName"));
        
        long dateMillis = (long) claim.get("date");
        holder.tvDate.setText("Ngày gửi: " + dateFormat.format(new Date(dateMillis)));

        String proofUri = (String) claim.get("proofImage");
        Glide.with(holder.itemView.getContext())
                .load(proofUri)
                .placeholder(R.color.gray_200)
                .into(holder.imgProof);

        holder.imgProof.setOnClickListener(v -> listener.onImageClick(proofUri));

        holder.btnApprove.setOnClickListener(v -> listener.onApprove(claim));
        holder.btnReject.setOnClickListener(v -> listener.onReject(claim));
    }

    @Override
    public int getItemCount() {
        return claims.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRestaurantName, tvOwnerInfo, tvDate;
        ImageView imgProof;
        MaterialButton btnApprove, btnReject;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRestaurantName = itemView.findViewById(R.id.tvRestaurantName);
            tvOwnerInfo = itemView.findViewById(R.id.tvOwnerInfo);
            tvDate = itemView.findViewById(R.id.tvDate);
            imgProof = itemView.findViewById(R.id.imgProof);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }
}
