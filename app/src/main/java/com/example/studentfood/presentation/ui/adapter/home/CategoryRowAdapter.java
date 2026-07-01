package com.example.studentfood.presentation.ui.adapter.home;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.studentfood.R;
import com.example.studentfood.domain.model.Category;
import com.example.studentfood.domain.model.Image;

import java.util.List;

/**
 * Adapter cho một hàng danh mục ngang trong Home.
 * Hiển thị tối đa MAX_VISIBLE item + 1 item "Danh mục khác" cuối hàng.
 */
public class CategoryRowAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_CATEGORY = 0;
    private static final int TYPE_MORE     = 1;
    private static final int MAX_VISIBLE   = 14; // số item hiển thị tối đa trước khi thêm "Khác"

    private final Context context;
    private List<Category> list;

    public interface OnItemClickListener {
        void onClick(Category category);
    }

    public interface OnMoreClickListener {
        void onMoreClick();
    }

    private OnItemClickListener itemListener;
    private OnMoreClickListener moreListener;

    public void setOnItemClickListener(OnItemClickListener l) { this.itemListener = l; }
    public void setOnMoreClickListener(OnMoreClickListener l) { this.moreListener = l; }

    public CategoryRowAdapter(Context context, List<Category> list) {
        this.context = context;
        this.list = list;
    }

    /** Số item thực sự có icon (không tính "Khác") */
    private int visibleCount() {
        return Math.min(list != null ? list.size() : 0, MAX_VISIBLE);
    }

    @Override
    public int getItemViewType(int position) {
        return (position < visibleCount()) ? TYPE_CATEGORY : TYPE_MORE;
    }

    @Override
    public int getItemCount() {
        // Luôn thêm 1 item "Khác" ở cuối
        return visibleCount() + 1;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_MORE) {
            View v = inflater.inflate(R.layout.item_category_more, parent, false);
            return new MoreViewHolder(v);
        }
        View v = inflater.inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof CategoryViewHolder) {
            CategoryViewHolder vh = (CategoryViewHolder) holder;
            Category category = list.get(position);
            vh.txt.setText(category.getCategoryName());

            Image catIcon = category.getCategoryIcon();
            if (catIcon != null) {
                if (catIcon.isLocal()) {
                    int resId = catIcon.getDrawableResId(context);
                    if (resId != 0) {
//                        vh.img.setColorFilter(ContextCompat.getColor(context, android.R.color.white));
                        Glide.with(context).load(resId).into(vh.img);
                    } else {
                        vh.img.clearColorFilter();
                        vh.img.setImageResource(R.drawable.ic_placeholder);
                    }
                } else {
                    vh.img.clearColorFilter();
                    Glide.with(context)
                            .load(catIcon.getImageValue())
                            .circleCrop()
                            .placeholder(R.drawable.ic_placeholder)
                            .error(R.drawable.ic_placeholder)
                            .into(vh.img);
                }
            } else {
                vh.img.clearColorFilter();
                vh.img.setImageResource(R.drawable.ic_placeholder);
            }

            vh.itemView.setOnClickListener(v -> {
                if (itemListener != null) itemListener.onClick(category);
            });

        } else if (holder instanceof MoreViewHolder) {
            holder.itemView.setOnClickListener(v -> {
                if (moreListener != null) moreListener.onMoreClick();
            });
        }
    }

    public void setData(List<Category> newList) {
        if (newList == null) return;
        this.list = newList;
        notifyDataSetChanged();
    }

    // ========== VIEW HOLDERS ==========

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        ImageView img;
        TextView txt;

        CategoryViewHolder(View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgCategory);
            txt = itemView.findViewById(R.id.txtCategory);
        }
    }

    static class MoreViewHolder extends RecyclerView.ViewHolder {
        MoreViewHolder(View itemView) {
            super(itemView);
        }
    }
}
