package com.example.studentfood.presentation.ui.adapter.market;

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
 * MarketMultiAdapter được refactor theo chuẩn Clean Architecture & MVVM.
 * - Loại bỏ logic điều hướng, đẩy sự kiện ra ngoài qua OnMarketItemClickListener.
 * - Sử dụng DiffUtil để tối ưu hiệu năng hiển thị.
 * - Chuyển ViewHolders thành static để tránh memory leaks.
 */
public class MarketMultiAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    
    private List<MarketItem> items = new ArrayList<>();
    private double userLat = 0, userLng = 0;
    private OnMarketItemClickListener listener;
    private OnFilterClickListener filterListener;

    public interface OnMarketItemClickListener {
        void onPlaceClick(Place place);
    }

    public interface OnFilterClickListener {
        void onFilterClick(Place.PlaceType type);
    }

    public void setOnMarketItemClickListener(OnMarketItemClickListener listener) {
        this.listener = listener;
    }

    public void setOnFilterClickListener(OnFilterClickListener listener) {
        this.filterListener = listener;
    }

    public void setItems(List<MarketItem> newItems) {
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new MarketDiffCallback(this.items, newItems));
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
        MarketItem.Type type = MarketItem.Type.values()[viewType];

        switch (type) {
            case STATS:
                return new StatsVH(inflater.inflate(R.layout.item_stat_market, parent, false));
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
        MarketItem item = items.get(position);
        if (holder instanceof StatsVH) {
            ((StatsVH) holder).bind((MarketItem.MarketStats) item.data, filterListener);
        } else if (holder instanceof TitleVH) {
            ((TitleVH) holder).bind((String) item.data);
        } else if (holder instanceof PlaceVH) {
            ((PlaceVH) holder).bind((Place) item.data, userLat, userLng, listener);
        } else if (holder instanceof EmptyVH) {
            ((EmptyVH) holder).bind("🛒 Không tìm thấy địa điểm");
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // --- ViewHolders ---

    static class StatsVH extends RecyclerView.ViewHolder {
        private final View btnMarket, btnConvenience, btnSupermarket;
        private final TextView tvMarket, tvConvenience, tvSupermarket;

        StatsVH(View v) {
            super(v);
            btnMarket = v.findViewById(R.id.btnFilterMarket);
            btnConvenience = v.findViewById(R.id.btnFilterConvenience);
            btnSupermarket = v.findViewById(R.id.btnFilterSupermarket);
            tvMarket = v.findViewById(R.id.tvCountMarket);
            tvConvenience = v.findViewById(R.id.tvCountConvenience);
            tvSupermarket = v.findViewById(R.id.tvCountSupermarket);
        }

        void bind(MarketItem.MarketStats stats, OnFilterClickListener listener) {
            if (stats != null) {
                tvMarket.setText(String.valueOf(stats.marketCount));
                tvConvenience.setText(String.valueOf(stats.convenienceCount));
                tvSupermarket.setText(String.valueOf(stats.supermarketCount));
            }
            if (listener != null) {
                btnMarket.setOnClickListener(v -> listener.onFilterClick(Place.PlaceType.MARKET));
                btnConvenience.setOnClickListener(v -> listener.onFilterClick(Place.PlaceType.CONVENIENCE));
                btnSupermarket.setOnClickListener(v -> listener.onFilterClick(Place.PlaceType.SUPERMARKET));
            }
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

        void bind(Place p, double lat, double lng, OnMarketItemClickListener listener) {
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
                int backgroundRes = R.drawable.bg_gradient_green;
                int iconRes = R.drawable.ic_bag;
                
                if (p.getType() == Place.PlaceType.SUPERMARKET) {
                    backgroundRes = R.drawable.bg_gradient_bluegreen;
                    iconRes = R.drawable.ic_cart;
                } else if (p.getType() == Place.PlaceType.CONVENIENCE) {
                    backgroundRes = R.drawable.bg_gradient_blue;
                    iconRes = R.drawable.ic_convenience;
                }
                
                iconContainer.setBackgroundResource(backgroundRes);
                float density = itemView.getResources().getDisplayMetrics().density;
                int padding = (int) (16 * density);
                iconContainer.setPadding(padding, padding, padding, padding);
                
                if (imgPlace != null) {
                    imgPlace.setImageResource(iconRes);
                    imgPlace.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                    Glide.with(itemView.getContext())
                        .load(p.getImageUrl())
                        .placeholder(iconRes)
                        .error(iconRes)
                        .into(imgPlace);
                }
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
     * DiffUtil Callback để tối ưu hóa việc cập nhật danh sách.
     */
    private static class MarketDiffCallback extends DiffUtil.Callback {
        private final List<MarketItem> oldList;
        private final List<MarketItem> newList;

        MarketDiffCallback(List<MarketItem> oldList, List<MarketItem> newList) {
            this.oldList = oldList;
            this.newList = newList;
        }

        @Override public int getOldListSize() { return oldList.size(); }
        @Override public int getNewListSize() { return newList.size(); }

        @Override
        public boolean areItemsTheSame(int oldPos, int newPos) {
            MarketItem oldItem = oldList.get(oldPos);
            MarketItem newItem = newList.get(newPos);
            if (oldItem.type != newItem.type) return false;
            
            if (oldItem.type == MarketItem.Type.ITEM && oldItem.data instanceof Place && newItem.data instanceof Place) {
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
