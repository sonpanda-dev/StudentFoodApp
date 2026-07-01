package com.example.studentfood.presentation.ui.adapter.restaurant;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentfood.R;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.presentation.ui.adapter.RestaurantAdapter;
import com.example.studentfood.presentation.ui.adapter.RestaurantHorizontalAdapter;
import com.example.studentfood.presentation.ui.adapter.market.MarketItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Thống nhất logic hiển thị cho Restaurant, Market, Cafe, Vending.
 */
public class RestaurantMultiAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final Context context;
    private List<RestaurantItem> items = new ArrayList<>();
    private double userLat, userLng;
    private OnPlaceClickListener listener;
    private OnFilterClickListener filterListener;

    public interface OnPlaceClickListener {
        void onPlaceClick(Place place);
    }

    public interface OnFilterClickListener {
        void onFilterClick(Place.PlaceType type);
    }

    public RestaurantMultiAdapter(Context context) {
        this.context = context;
    }

    public void setOnPlaceClickListener(OnPlaceClickListener listener) {
        this.listener = listener;
    }
    
    public void setOnFilterClickListener(OnFilterClickListener listener) {
        this.filterListener = listener;
    }

    public void setItems(List<RestaurantItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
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
        LayoutInflater inflater = LayoutInflater.from(context);
        RestaurantItem.Type type = RestaurantItem.Type.values()[viewType];

        switch (type) {
            case SECTION_TITLE:
                return new TitleVH(inflater.inflate(android.R.layout.simple_list_item_1, parent, false));
            case HORIZONTAL_LIST:
                return new HorizontalVH(new RecyclerView(context));
            case VERTICAL_LIST:
                return new VerticalVH(new RecyclerView(context));
            case VERTICAL_ITEM:
                return new ItemVH(inflater.inflate(R.layout.item_place_vertical, parent, false));
            case SHIMMER_HORIZONTAL:
                return new ShimmerVH(inflater.inflate(R.layout.item_shimmer_hori, parent, false));
            case SHIMMER_VERTICAL:
                return new ShimmerVH(inflater.inflate(R.layout.item_shimmer_vertical, parent, false));
            case EMPTY_STATE:
                return new EmptyVH(inflater.inflate(R.layout.layout_empty_state_simple, parent, false));
            case STATS:
                return new StatsVH(inflater.inflate(R.layout.item_stat_market, parent, false));
            default:
                throw new IllegalArgumentException("Unknown type: " + type);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        RestaurantItem item = items.get(position);
        if (holder instanceof TitleVH) {
            ((TitleVH) holder).bind(item.title);
        } else if (holder instanceof HorizontalVH) {
            ((HorizontalVH) holder).bind((List<Place>) item.data, item.title);
        } else if (holder instanceof VerticalVH) {
            ((VerticalVH) holder).bind((List<Place>) item.data);
        } else if (holder instanceof ItemVH) {
            ((ItemVH) holder).bind((Place) item.data);
        } else if (holder instanceof EmptyVH) {
            ((EmptyVH) holder).bind(item.title != null ? item.title : "Không có dữ liệu");
        } else if (holder instanceof StatsVH) {
            if (item.data instanceof Integer) {
                // Cafe/Vending style stats
                ((StatsVH) holder).bindSimple((Integer) item.data);
            } else {
                // Market style stats
                ((StatsVH) holder).bind((com.example.studentfood.presentation.ui.adapter.market.MarketItem.MarketStats) item.data, filterListener);
            }
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // --- ViewHolders ---

    static class TitleVH extends RecyclerView.ViewHolder {
        TextView tv;
        TitleVH(View v) {
            super(v);
            tv = v.findViewById(android.R.id.text1);
            if (tv != null) {
                tv.setTextSize(18);
                tv.setTypeface(null, android.graphics.Typeface.BOLD);
                tv.setPadding(40, 48, 16, 16);
                tv.setTextColor(0xFF1A1A1A);
            }
        }
        void bind(String title) { if (tv != null) tv.setText(title); }
    }

    class HorizontalVH extends RecyclerView.ViewHolder {
        RecyclerView rv;
        HorizontalVH(RecyclerView rv) {
            super(rv);
            this.rv = rv;
            rv.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false));
            rv.setClipToPadding(false);
            rv.setPadding(32, 0, 32, 0);
        }
        void bind(List<Place> list, String title) {
            RestaurantHorizontalAdapter adapter = new RestaurantHorizontalAdapter(context, list);
            adapter.setOnPlaceClickListener(p -> { if (listener != null) listener.onPlaceClick(p); });
            rv.setAdapter(adapter);
        }
    }

    class VerticalVH extends RecyclerView.ViewHolder {
        RecyclerView rv;
        VerticalVH(RecyclerView rv) {
            super(rv);
            this.rv = rv;
            rv.setLayoutManager(new LinearLayoutManager(context));
            rv.setNestedScrollingEnabled(false);
        }
        void bind(List<Place> list) {
            RestaurantAdapter adapter = new RestaurantAdapter(context, list);
            adapter.setOnPlaceClickListener(p -> { if (listener != null) listener.onPlaceClick(p); });
            rv.setAdapter(adapter);
        }
    }

    class ItemVH extends RecyclerView.ViewHolder {
        com.example.studentfood.databinding.ItemPlaceVerticalBinding binding;
        ItemVH(View v) {
            super(v);
            binding = com.example.studentfood.databinding.ItemPlaceVerticalBinding.bind(v);
        }
        void bind(Place p) {
            binding.txtRestaurantName.setText(p.getName());
            binding.txtDescription.setText(p.getAddress());
            binding.txtRating.setText(String.valueOf(p.getRating()));
            if (userLat != 0 && userLng != 0) {
                p.calculateDistance(userLat, userLng);
                binding.txtDistance.setText(p.getDistanceDisplay());
                binding.txtDistance.setVisibility(View.VISIBLE);
            }
            itemView.setOnClickListener(v -> { if (listener != null) listener.onPlaceClick(p); });
        }
    }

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

        void bind(com.example.studentfood.presentation.ui.adapter.market.MarketItem.MarketStats stats, OnFilterClickListener listener) {
            if (stats != null) {
                if (tvMarket != null) tvMarket.setText(String.valueOf(stats.marketCount));
                if (tvConvenience != null) tvConvenience.setText(String.valueOf(stats.convenienceCount));
                if (tvSupermarket != null) tvSupermarket.setText(String.valueOf(stats.supermarketCount));
            }
            if (listener != null) {
                if (btnMarket != null) btnMarket.setOnClickListener(v -> listener.onFilterClick(Place.PlaceType.MARKET));
                if (btnConvenience != null) btnConvenience.setOnClickListener(v -> listener.onFilterClick(Place.PlaceType.CONVENIENCE));
                if (btnSupermarket != null) btnSupermarket.setOnClickListener(v -> listener.onFilterClick(Place.PlaceType.SUPERMARKET));
            }
        }

        void bindSimple(Integer count) {
            // For simple stats like Cafe/Vending, we might need a different layout or just use one of the textviews
            if (tvMarket != null) tvMarket.setText(String.valueOf(count));
            // Hide others if it's a simple count
            if (btnConvenience != null) btnConvenience.setVisibility(View.GONE);
            if (btnSupermarket != null) btnSupermarket.setVisibility(View.GONE);
        }
    }

    static class EmptyVH extends RecyclerView.ViewHolder {
        TextView tv;
        EmptyVH(View v) {
            super(v);
            tv = v.findViewById(R.id.tvEmptyMessage);
        }
        void bind(String msg) { if (tv != null) tv.setText(msg); }
    }

    static class ShimmerVH extends RecyclerView.ViewHolder {
        ShimmerVH(View v) { super(v); }
    }
}
