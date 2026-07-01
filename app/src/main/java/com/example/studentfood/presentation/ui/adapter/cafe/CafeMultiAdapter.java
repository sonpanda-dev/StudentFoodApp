package com.example.studentfood.presentation.ui.adapter.cafe;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.studentfood.R;
import com.example.studentfood.databinding.ItemPlaceVerticalBinding;
import com.example.studentfood.databinding.ItemStatCafeBinding;
import com.example.studentfood.databinding.LayoutEmptyStateSimpleBinding;
import com.example.studentfood.domain.model.Place;

import java.util.ArrayList;
import java.util.List;

/**
 * CafeMultiAdapter - Refactored to MVVM standards using ViewBinding.
 */
public class CafeMultiAdapter extends ListAdapter<CafeItem, RecyclerView.ViewHolder> {

    private double userLat = 0, userLng = 0;
    private OnCafeItemClickListener listener;

    public interface OnCafeItemClickListener {
        void onPlaceClick(Place place);
    }

    public void setOnCafeItemClickListener(OnCafeItemClickListener listener) {
        this.listener = listener;
    }

    public CafeMultiAdapter() {
        super(new DiffUtil.ItemCallback<CafeItem>() {
            @Override
            public boolean areItemsTheSame(@NonNull CafeItem oldItem, @NonNull CafeItem newItem) {
                if (oldItem.type != newItem.type) return false;
                if (CafeItem.Type.PLACE.equals(oldItem.type) && oldItem.data instanceof Place && newItem.data instanceof Place) {
                    return ((Place) oldItem.data).getId().equals(((Place) newItem.data).getId());
                }
                return true;
            }

            @Override
            public boolean areContentsTheSame(@NonNull CafeItem oldItem, @NonNull CafeItem newItem) {
                if (oldItem.type != newItem.type) return false;

                if (CafeItem.Type.PLACE.equals(oldItem.type) && oldItem.data instanceof Place && newItem.data instanceof Place) {
                    Place p1 = (Place) oldItem.data;
                    Place p2 = (Place) newItem.data;

                    return Float.compare(p1.getRating(), p2.getRating()) == 0 &&
                            Integer.compare(p1.getTotalReviews(), p2.getTotalReviews()) == 0 &&
                            Double.compare(p1.getDistance(), p2.getDistance()) == 0 &&
                            java.util.Objects.equals(p1.getName(), p2.getName()) &&
                            java.util.Objects.equals(p1.getAddress(), p2.getAddress()) &&
                            java.util.Objects.equals(p1.getFormattedPrice(), p2.getFormattedPrice()) &&
                            java.util.Objects.equals(p1.getImageUrl(), p2.getImageUrl());
                }
                return java.util.Objects.equals(oldItem.data, newItem.data);
            }
        });
    }

    public void setItems(List<CafeItem> newItems) {
        submitList(new ArrayList<>(newItems));
    }

    public void setUserLocation(double lat, double lng) {
        this.userLat = lat;
        this.userLng = lng;
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return getItem(position).type.ordinal();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        CafeItem.Type type = CafeItem.Type.values()[viewType];

        switch (type) {
            case STATS:
                return new StatsVH(ItemStatCafeBinding.inflate(inflater, parent, false));
            case TITLE:
                return new TitleVH(inflater.inflate(android.R.layout.simple_list_item_1, parent, false));
            case SHIMMER:
                return new ShimmerVH(inflater.inflate(R.layout.item_shimmer_vertical, parent, false));
            case PLACE:
                return new PlaceVH(ItemPlaceVerticalBinding.inflate(inflater, parent, false));
            case EMPTY:
                return new EmptyVH(LayoutEmptyStateSimpleBinding.inflate(inflater, parent, false));
            default:
                throw new IllegalArgumentException("Invalid view type");
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        CafeItem item = getItem(position);
        if (holder instanceof StatsVH) {
            ((StatsVH) holder).bind((Integer) item.data);
        } else if (holder instanceof TitleVH) {
            ((TitleVH) holder).bind((String) item.data);
        } else if (holder instanceof PlaceVH) {
            ((PlaceVH) holder).bind((Place) item.data, userLat, userLng, listener);
        } else if (holder instanceof EmptyVH) {
            ((EmptyVH) holder).bind(item.data instanceof String ? (String) item.data : "Không có dữ liệu");
        }
    }

    // --- ViewHolders with ViewBinding ---

    static class StatsVH extends RecyclerView.ViewHolder {
        private final ItemStatCafeBinding binding;
        StatsVH(ItemStatCafeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        void bind(Integer count) {
            binding.tvCountCafe.setText(String.valueOf(count));
        }
    }

    static class TitleVH extends RecyclerView.ViewHolder {
        private final android.widget.TextView tvTitle;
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
        private final ItemPlaceVerticalBinding binding;

        PlaceVH(ItemPlaceVerticalBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            setupStaticUI();
        }

        private void setupStaticUI() {
            binding.imgRestaurant.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
            binding.iconContainer.setBackgroundResource(R.drawable.bg_gradient_yellow);
            int padding = (int) (16 * itemView.getResources().getDisplayMetrics().density);
            binding.iconContainer.setPadding(padding, padding, padding, padding);
        }

        void bind(Place p, double lat, double lng, OnCafeItemClickListener listener) {
            binding.txtRestaurantName.setText(p.getName());
            binding.txtDescription.setText(p.getAddress() != null && !p.getAddress().isEmpty() ? p.getAddress() : p.getShortSummary());
            binding.txtPriceRange.setText(p.getFormattedPrice());
            binding.txtRating.setText(String.valueOf(p.getRating()));
            binding.txtTotalReviews.setText("(" + p.getTotalReviews() + ")");

            if (lat != 0 && lng != 0) {
                binding.txtDistance.setText(p.getDistanceDisplay());
                binding.txtDistance.setVisibility(View.VISIBLE);
            } else {
                binding.txtDistance.setVisibility(View.GONE);
            }

            Glide.with(itemView.getContext())
                .load(p.getImageUrl())
                .placeholder(R.drawable.ic_coffee_cup)
                .error(R.drawable.ic_coffee_cup)
                .into(binding.imgRestaurant);

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onPlaceClick(p);
            });
        }
    }

    static class EmptyVH extends RecyclerView.ViewHolder {
        private final LayoutEmptyStateSimpleBinding binding;
        EmptyVH(LayoutEmptyStateSimpleBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        void bind(String message) {
            binding.tvEmptyMessage.setText(message);
        }
    }

    static class ShimmerVH extends RecyclerView.ViewHolder {
        ShimmerVH(View v) { super(v); }
    }
}
