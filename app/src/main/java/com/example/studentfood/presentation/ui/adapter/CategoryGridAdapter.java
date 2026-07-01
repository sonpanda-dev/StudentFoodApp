package com.example.studentfood.presentation.ui.adapter;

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
 * Adapter grid cho danh sách đầy đủ category trong AllCategoriesActivity (các tab).
 */
public class CategoryGridAdapter extends RecyclerView.Adapter<CategoryGridAdapter.ViewHolder> {

    private final Context context;
    private List<Category> list;

    public interface OnItemClickListener {
        void onClick(Category category);
    }

    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener l) {
        this.listener = l;
    }

    public CategoryGridAdapter(Context context, List<Category> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category_grid, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Category category = list.get(position);
        holder.txt.setText(category.getCategoryName());

        Image catIcon = category.getCategoryIcon();
        if (catIcon != null) {
            if (catIcon.isLocal()) {
                int resId = catIcon.getDrawableResId(context);
                if (resId != 0) {
                    holder.img.setColorFilter(ContextCompat.getColor(context, android.R.color.white));
                    Glide.with(context).load(resId).into(holder.img);
                } else {
                    holder.img.clearColorFilter();
                    holder.img.setImageResource(R.drawable.ic_placeholder);
                }
            } else {
                holder.img.clearColorFilter();
                Glide.with(context)
                        .load(catIcon.getImageValue())
                        .circleCrop()
                        .placeholder(R.drawable.ic_placeholder)
                        .error(R.drawable.ic_placeholder)
                        .into(holder.img);
            }
        } else {
            holder.img.clearColorFilter();
            holder.img.setImageResource(R.drawable.ic_placeholder);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(category);
        });
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public void setData(List<Category> newList) {
        if (newList == null) return;
        this.list = newList;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView img;
        TextView txt;

        ViewHolder(View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgCategoryGrid);
            txt = itemView.findViewById(R.id.txtCategoryGrid);
        }
    }
}
