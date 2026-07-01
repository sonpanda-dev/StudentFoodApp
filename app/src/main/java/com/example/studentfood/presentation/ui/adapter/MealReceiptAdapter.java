package com.example.studentfood.presentation.ui.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentfood.R;
import com.example.studentfood.domain.model.MealReceipt;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MealReceiptAdapter extends RecyclerView.Adapter<MealReceiptAdapter.ReceiptViewHolder> {

    private List<MealReceipt> receipts = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private OnReceiptLongClickListener longClickListener;

    public interface OnReceiptLongClickListener {
        void onReceiptLongClick(MealReceipt receipt);
    }

    public void setOnReceiptLongClickListener(OnReceiptLongClickListener listener) {
        this.longClickListener = listener;
    }

    public void setReceipts(List<MealReceipt> receipts) {
        this.receipts = receipts != null ? receipts : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReceiptViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_expense, parent, false);
        return new ReceiptViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReceiptViewHolder holder, int position) {
        holder.bind(receipts.get(position));
    }

    @Override
    public int getItemCount() {
        return receipts.size();
    }

    class ReceiptViewHolder extends RecyclerView.ViewHolder {
        private final View viewMealTypeColor;
        private final TextView tvExpenseNote;
        private final TextView tvExpenseDate;
        private final TextView tvExpenseAmount;

        ReceiptViewHolder(@NonNull View itemView) {
            super(itemView);
            viewMealTypeColor = itemView.findViewById(R.id.viewMealTypeColor);
            tvExpenseNote = itemView.findViewById(R.id.tvExpenseNote);
            tvExpenseDate = itemView.findViewById(R.id.tvExpenseDate);
            tvExpenseAmount = itemView.findViewById(R.id.tvExpenseAmount);
        }

        void bind(MealReceipt receipt) {
            String note = receipt.getNote() != null && !receipt.getNote().isEmpty()
                    ? receipt.getNote()
                    : "Không có ghi chú";
            String mealType = receipt.getMealType() != null ? receipt.getMealType().name() : "OTHER";
            String dateStr = dateFormat.format(new Date(receipt.getVisitDate()));

            tvExpenseNote.setText(note);
            tvExpenseDate.setText(String.format(Locale.getDefault(), "%s • %s", dateStr, translateMealType(mealType)));
            tvExpenseAmount.setText(String.format(Locale.getDefault(), "-%,.0fđ", receipt.getAmount()));
            viewMealTypeColor.setBackgroundColor(getMealTypeColor(mealType));

            itemView.setOnLongClickListener(v -> {
                if (longClickListener != null) {
                    longClickListener.onReceiptLongClick(receipt);
                }
                return true;
            });
        }

        private String translateMealType(String mealType) {
            switch (mealType) {
                case "BREAKFAST": return "Sáng";
                case "LUNCH": return "Trưa";
                case "DINNER": return "Tối";
                case "SNACK": return "Ăn vặt";
                default: return "Khác";
            }
        }

        private int getMealTypeColor(String mealType) {
            switch (mealType) {
                case "BREAKFAST": return Color.parseColor("#FFEB3B");
                case "LUNCH": return Color.parseColor("#00DFFF");
                case "DINNER": return Color.parseColor("#3F51B5");
                case "SNACK": return Color.parseColor("#FF9800");
                default: return Color.parseColor("#9C27B0");
            }
        }
    }
}
