package com.example.studentfood.presentation.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentfood.databinding.ItemVoucherBinding;
import com.example.studentfood.domain.model.Promotion;
import java.util.ArrayList;
import java.util.List;

public class VoucherAdapter extends RecyclerView.Adapter<VoucherAdapter.VoucherViewHolder> {

    private List<Promotion> vouchers = new ArrayList<>();
    private OnVoucherClickListener listener;

    public interface OnVoucherClickListener {
        void onVoucherClick(Promotion voucher);
    }

    public void setOnVoucherClickListener(OnVoucherClickListener listener) {
        this.listener = listener;
    }

    public void setData(List<Promotion> vouchers) {
        this.vouchers = vouchers;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VoucherViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemVoucherBinding binding = ItemVoucherBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VoucherViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull VoucherViewHolder holder, int position) {
        holder.bind(vouchers.get(position));
    }

    @Override
    public int getItemCount() {
        return vouchers.size();
    }

    class VoucherViewHolder extends RecyclerView.ViewHolder {
        private final ItemVoucherBinding binding;

        public VoucherViewHolder(ItemVoucherBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Promotion voucher) {
            binding.tvVoucherValue.setText(voucher.getFormattedDiscount());
            binding.tvVoucherTitle.setText(voucher.getTitle());
            binding.tvVoucherShop.setText(voucher.getPromoCode()); // Using promo code as subtitle/shop info for now
            binding.tvVoucherExpiry.setText(voucher.getExpiryDateFormatted());

            binding.btnUseVoucher.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onVoucherClick(voucher);
                }
            });
        }
    }
}
