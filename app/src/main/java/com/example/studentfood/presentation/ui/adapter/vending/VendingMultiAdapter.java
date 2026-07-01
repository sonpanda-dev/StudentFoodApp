package com.example.studentfood.presentation.ui.adapter.vending;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.studentfood.R;
import com.example.studentfood.domain.model.Place;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * VendingMultiAdapter được refactor theo chuẩn Clean Architecture & MVVM.
 * - Logic điều hướng được đẩy ra ngoài qua OnVendingItemClickListener.
 * - Sử dụng DiffUtil để tối ưu hóa hiệu năng.
 * - Các ViewHolders được định nghĩa static để đảm bảo hiệu năng.
 */
public class VendingMultiAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<VendingItem> items = new ArrayList<>();
    private double userLat = 0, userLng = 0;
    private OnVendingItemClickListener listener;

    public interface OnVendingItemClickListener {
        void onPlaceClick(Place place);
    }

    public void setOnVendingItemClickListener(OnVendingItemClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<VendingItem> newItems) {
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new VendingDiffCallback(this.items, newItems));
        this.items = new ArrayList<>(newItems);
        diffResult.dispatchUpdatesTo(this);
    }

    public void setUserLocation(double lat, double lng) {
        this.userLat = lat;
        this.userLng = lng;
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).type.ordinal();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        VendingItem.Type type = VendingItem.Type.values()[viewType];

        switch (type) {
            case STATS:
                return new StatsVH(inflater.inflate(R.layout.item_stat_vending, parent, false));
            case TITLE:
                return new TitleVH(inflater.inflate(android.R.layout.simple_list_item_1, parent, false));
            case SHIMMER:
                return new ShimmerVH(inflater.inflate(R.layout.item_shimmer_vertical, parent, false));
            case ITEM:
                return new PlaceVH(inflater.inflate(R.layout.item_place_vertical, parent, false));
            case EMPTY:
                return new EmptyVH(inflater.inflate(R.layout.layout_empty_state_simple, parent, false));
            default:
                throw new IllegalArgumentException("Invalid view type: " + viewType);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        VendingItem item = items.get(position);
        if (holder instanceof StatsVH) {
            ((StatsVH) holder).bind((Integer) item.data);
        } else if (holder instanceof TitleVH) {
            ((TitleVH) holder).bind((String) item.data);
        } else if (holder instanceof PlaceVH) {
            ((PlaceVH) holder).bind((Place) item.data, userLat, userLng, listener);
        } else if (holder instanceof EmptyVH) {
            ((EmptyVH) holder).bind("🥤 Không tìm thấy máy bán nước nào");
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // --- ViewHolders ---

    static class StatsVH extends RecyclerView.ViewHolder {
        private final TextView tvCount;
        StatsVH(View v) {
            super(v);
            tvCount = v.findViewById(R.id.tvCountVending);
        }
        void bind(Integer count) {
            if (tvCount != null) tvCount.setText(String.valueOf(count != null ? count : 0));
        }
    }

    static class TitleVH extends RecyclerView.ViewHolder {
        private final TextView tvTitle;
        TitleVH(View v) {
            super(v);
            tvTitle = v.findViewById(android.R.id.text1);
            if (tvTitle != null) {
                tvTitle.setTextSize(17);
                tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
                tvTitle.setPadding(40, 40, 16, 16);
                tvTitle.setTextColor(0xFF1A1A1A);
            }
        }
        void bind(String text) {
            if (tvTitle != null) tvTitle.setText(text);
        }
    }

    static class PlaceVH extends RecyclerView.ViewHolder {
        private final ImageView imgPlace;
        private final TextView tvName, tvAddress, tvDistance, tvRating, tvPrice, tvTotalReviews;
        private final View iconContainer;

        PlaceVH(View v) {
            super(v);
            imgPlace = v.findViewById(R.id.imgRestaurant);
            tvName = v.findViewById(R.id.txtRestaurantName);
            tvAddress = v.findViewById(R.id.txtDescription);
            tvDistance = v.findViewById(R.id.txtDistance);
            tvRating = v.findViewById(R.id.txtRating);
            tvTotalReviews = v.findViewById(R.id.txtTotalReviews);
            tvPrice = v.findViewById(R.id.txtPriceRange);
            iconContainer = v.findViewById(R.id.iconContainer);
        }

        void bind(Place p, double lat, double lng, OnVendingItemClickListener listener) {
            tvName.setText(p.getName());
            tvAddress.setText(p.getAddress() != null && !p.getAddress().isEmpty() ? p.getAddress() : p.getShortSummary());
            tvPrice.setText(p.getFormattedPrice());

            tvRating.setText(String.format(Locale.getDefault(), "%.1f", p.getRating()));
            if (tvTotalReviews != null) {
                tvTotalReviews.setText(String.format(Locale.getDefault(), "(%d)", p.getTotalReviews()));
            }

            if (lat != 0 && lng != 0) {
                p.calculateDistance(lat, lng);
                tvDistance.setText(p.getDistanceDisplay());
                tvDistance.setVisibility(View.VISIBLE);
            } else {
                tvDistance.setVisibility(View.GONE);
            }

            if (iconContainer != null) {
                iconContainer.setBackgroundResource(R.drawable.bg_gradient_red);
                float density = itemView.getResources().getDisplayMetrics().density;
                int padding = (int) (16 * density);
                iconContainer.setPadding(padding, padding, padding, padding);
            }

            if (imgPlace != null) {
                imgPlace.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                Glide.with(itemView.getContext())
                        .load(p.getImageUrl())
                        .placeholder(R.drawable.ic_vending)
                        .error(R.drawable.ic_vending)
                        .into(imgPlace);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onPlaceClick(p);
            });
        }
    }

    static class ShimmerVH extends RecyclerView.ViewHolder {
        ShimmerVH(View v) { super(v); }
    }

    static class EmptyVH extends RecyclerView.ViewHolder {
        private final TextView tvEmpty;
        EmptyVH(View v) {
            super(v);
            tvEmpty = v.findViewById(R.id.tvEmptyMessage);
        }
        void bind(String message) {
            if (tvEmpty != null) tvEmpty.setText(message);
        }
    }

    /**
     * Lớp hỗ trợ so sánh danh sách để cập nhật hiệu quả.
     */
    private static class VendingDiffCallback extends DiffUtil.Callback {
        private final List<VendingItem> oldList;
        private final List<VendingItem> newList;

        VendingDiffCallback(List<VendingItem> oldList, List<VendingItem> newList) {
            this.oldList = oldList;
            this.newList = newList;
        }

        @Override public int getOldListSize() { return oldList.size(); }
        @Override public int getNewListSize() { return newList.size(); }

        @Override
        public boolean areItemsTheSame(int oldPos, int newPos) {
            VendingItem oldItem = oldList.get(oldPos);
            VendingItem newItem = newList.get(newPos);
            if (oldItem.type != newItem.type) return false;

            if (oldItem.type == VendingItem.Type.ITEM && oldItem.data instanceof Place && newItem.data instanceof Place) {
                return ((Place) oldItem.data).getId().equals(((Place) newItem.data).getId());
            }
            return Objects.equals(oldItem.data, newItem.data);
        }

        @Override
        public boolean areContentsTheSame(int oldPos, int newPos) {
            return Objects.equals(oldList.get(oldPos).data, newList.get(newPos).data);
        }
    }
}