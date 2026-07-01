package com.example.studentfood.presentation.ui.activity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.studentfood.R;
import com.example.studentfood.data.local.dao.MenuItemDao;
import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.domain.model.MenuItem;
import com.example.studentfood.presentation.viewmodel.MenuViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ManageMenuActivity extends AppCompatActivity {

    private RecyclerView rvMenuItems;
    private FloatingActionButton fabAdd;
    private MenuAdapter adapter;
    private List<MenuItem> menuItems = new ArrayList<>();
    private MenuItemDao menuItemDAO;
    private MenuViewModel viewModel;
    private String restaurantId;
    private boolean promotionMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_menu);

        restaurantId = getIntent().getStringExtra("restaurant_id");
        promotionMode = getIntent().getBooleanExtra("promotion_mode", false);
        if (restaurantId == null || restaurantId.trim().isEmpty()) {
            Toast.makeText(this, "Thiếu ID quán ăn", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        AppDatabase database = AppDatabase.getInstance(this);
        menuItemDAO = database.menuItemDao();
        viewModel = new ViewModelProvider(this).get(MenuViewModel.class);

        initToolbar();
        initViews();
        observeViewModel();
        loadMenuData();
        if (promotionMode) {
            Toast.makeText(this, "Chọn món để chỉnh giá gốc/giá bán khuyến mãi", Toast.LENGTH_LONG).show();
        }
    }

    private void initToolbar() {
        ImageView btnBack = findViewById(R.id.btnBack);
        TextView tvTitle = findViewById(R.id.txtTitle);
        if (tvTitle != null) tvTitle.setText(promotionMode ? "Khuyến mãi món ăn" : "Quản lý thực đơn");
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());
    }

    private void initViews() {
        rvMenuItems = findViewById(R.id.rvMenuItems);
        fabAdd = findViewById(R.id.fabAdd);

        adapter = new MenuAdapter();
        rvMenuItems.setLayoutManager(new LinearLayoutManager(this));
        rvMenuItems.setAdapter(adapter);

        setupSwipeToDelete();

        fabAdd.setOnClickListener(v -> showAddEditDialog(null));
    }

    private void setupSwipeToDelete() {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                MenuItem item = menuItems.get(position);
                confirmDelete(item, position);
            }

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {
                if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE) {
                    View itemView = viewHolder.itemView;
                    Paint p = new Paint();
                    p.setColor(Color.parseColor("#F44336"));

                    // Draw Background
                    RectF background = new RectF((float) itemView.getRight() + dX, (float) itemView.getTop(), (float) itemView.getRight(), (float) itemView.getBottom());
                    c.drawRect(background, p);

                    // Draw Icon
                    Drawable icon = ContextCompat.getDrawable(ManageMenuActivity.this, R.drawable.ic_delete);
                    if (icon != null) {
                        int margin = (itemView.getHeight() - icon.getIntrinsicHeight()) / 2;
                        int top = itemView.getTop() + margin;
                        int bottom = top + icon.getIntrinsicHeight();
                        int right = itemView.getRight() - margin;
                        int left = right - icon.getIntrinsicWidth();
                        icon.setBounds(left, top, right, bottom);
                        icon.setTint(Color.WHITE);
                        icon.draw(c);
                    }
                }
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }
        };
        new ItemTouchHelper(callback).attachToRecyclerView(rvMenuItems);
    }

    private void confirmDelete(MenuItem item, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa món ăn")
                .setMessage("Bạn có chắc muốn xóa " + safeText(item.getItemName(), "món này") + "?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    viewModel.deleteMenuItem(item.getItemId());
                })
                .setNegativeButton("Hủy", (dialog, which) -> adapter.notifyItemChanged(position))
                .setOnCancelListener(dialog -> adapter.notifyItemChanged(position))
                .show();
    }

    private void loadMenuData() {
        viewModel.loadMenuItems(restaurantId);
    }

    private void observeViewModel() {
        viewModel.getMenuItems().observe(this, items -> {
            if (items != null) {
                menuItems = items;
                adapter.notifyDataSetChanged();
            }
        });

        viewModel.getSuccess().observe(this, success -> {
            if (success) {
                setResult(RESULT_OK);
                loadMenuData();
            }
        });

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddEditDialog(MenuItem itemToEdit) {
        View view = getLayoutInflater().inflate(R.layout.dialog_add_menu_item, null);

        TextView tvDialogTitle = view.findViewById(R.id.tvDialogTitle);
        android.widget.EditText etName = view.findViewById(R.id.etItemName);
        android.widget.EditText etPrice = view.findViewById(R.id.etItemPrice);
        android.widget.EditText etOriginalPrice = view.findViewById(R.id.etItemOriginalPrice);
        android.widget.EditText etDesc = view.findViewById(R.id.etItemDesc);
        android.widget.EditText etImageUrl = view.findViewById(R.id.etItemImageUrl);
        CheckBox cbAvailable = view.findViewById(R.id.cbAvailable);
        ImageView imgPreview = view.findViewById(R.id.imgItemPreview);
        View cardPreview = view.findViewById(R.id.cardImagePreview);

        if (itemToEdit != null) {
            tvDialogTitle.setText(promotionMode ? "Sửa khuyến mãi" : "Sửa món ăn");
            etName.setText(safeText(itemToEdit.getItemName(), ""));
            etPrice.setText(formatPlainNumber(itemToEdit.getPrice()));
            etOriginalPrice.setText(itemToEdit.getOriginalPrice() > 0 ? formatPlainNumber(itemToEdit.getOriginalPrice()) : "");
            etDesc.setText(safeText(itemToEdit.getDescription(), ""));
            etImageUrl.setText(safeText(itemToEdit.getImageUrl(), ""));
            cbAvailable.setChecked(itemToEdit.isAvailable());
            
            if (itemToEdit.getImageUrl() != null && !itemToEdit.getImageUrl().isEmpty()) {
                cardPreview.setVisibility(View.VISIBLE);
                Glide.with(this).load(itemToEdit.getImageUrl()).into(imgPreview);
            }
        } else {
            tvDialogTitle.setText("Thêm món ăn mới");
            cbAvailable.setChecked(true);
        }

        etImageUrl.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(android.text.Editable s) {
                String url = s.toString().trim();
                if (!url.isEmpty()) {
                    cardPreview.setVisibility(View.VISIBLE);
                    Glide.with(ManageMenuActivity.this).load(url).error(R.drawable.ic_restaurant).into(imgPreview);
                } else {
                    cardPreview.setVisibility(View.GONE);
                }
            }
        });

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        view.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());
        view.findViewById(R.id.btnSave).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();
            String originalPriceStr = etOriginalPrice.getText().toString().trim();
            String desc = etDesc.getText().toString().trim();
            String imageUrl = etImageUrl.getText().toString().trim();

            if (name.isEmpty()) {
                etName.setError("Tên món không được để trống");
                return;
            }

            Double price = parseMoney(priceStr);
            if (price == null || price <= 0) {
                etPrice.setError("Giá bán phải là số lớn hơn 0");
                return;
            }

            Double originalPrice = originalPriceStr.isEmpty() ? 0 : parseMoney(originalPriceStr);
            if (originalPrice == null || originalPrice < 0) {
                etOriginalPrice.setError("Giá gốc không hợp lệ");
                return;
            }
            if (originalPrice > 0 && originalPrice < price) {
                etOriginalPrice.setError("Giá gốc phải lớn hơn hoặc bằng giá bán");
                return;
            }

            MenuItem item = itemToEdit != null ? itemToEdit : new MenuItem();
            if (itemToEdit == null) {
                item.setItemId("ITEM_" + System.currentTimeMillis());
                item.setPlaceId(restaurantId);
            }
            item.setItemName(name);
            item.setPrice(price);
            item.setOriginalPrice(originalPrice);
            item.setDescription(desc);
            item.setImageUrl(imageUrl);
            item.setAvailable(cbAvailable.isChecked());

            if (itemToEdit != null) {
                viewModel.updateMenuItem(item);
            } else {
                viewModel.saveMenuItem(item);
            }
        });

        dialog.show();
    }

    private Double parseMoney(String value) {
        if (value == null) return null;
        String normalized = value.replace(".", "").replace(",", "").replace("đ", "").trim();
        if (normalized.isEmpty()) return null;
        try {
            return Double.parseDouble(normalized);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String formatPlainNumber(double value) {
        if (value <= 0) return "";
        return String.valueOf((long) value);
    }

    private String safeText(String value, String fallback) {
        return value == null ? fallback : value;
    }

    private class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.ViewHolder> {

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_manage_menu, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            MenuItem item = menuItems.get(position);
            holder.tvName.setText(safeText(item.getItemName(), "Món ăn"));
            holder.tvPrice.setText(getPriceText(item));
            holder.tvDesc.setText(safeText(item.getDescription(), "Chưa có mô tả"));
            holder.tvStatus.setText(item.isAvailable() ? "• Đang bán" : "• Tạm hết");
            holder.tvStatus.setTextColor(item.isAvailable() ? 0xFF2E7D32 : 0xFFC62828);

            Glide.with(ManageMenuActivity.this)
                    .load(item.getImageUrl())
                    .placeholder(R.drawable.ic_restaurant)
                    .error(R.drawable.ic_restaurant)
                    .into(holder.imgFood);

            holder.itemView.setOnClickListener(v -> showAddEditDialog(item));
            holder.itemView.setOnLongClickListener(v -> {
                confirmDelete(item, holder.getBindingAdapterPosition());
                return true;
            });
            holder.btnEdit.setOnClickListener(v -> showAddEditDialog(item));
            holder.tvStatus.setOnClickListener(v -> toggleAvailability(item));
        }

        @Override
        public int getItemCount() {
            return menuItems.size();
        }

        private String getPriceText(MenuItem item) {
            String price = item.getFormattedPrice();
            if (item.hasDiscount()) {
                NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
                return price + "  (gốc " + nf.format(item.getOriginalPrice()) + "đ)";
            }
            return price;
        }

        private void toggleAvailability(MenuItem item) {
            boolean next = !item.isAvailable();
            viewModel.updateAvailability(item.getItemId(), next);
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            ImageView imgFood, btnEdit;
            TextView tvName, tvPrice, tvStatus, tvDesc;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                imgFood = itemView.findViewById(R.id.imgFood);
                btnEdit = itemView.findViewById(R.id.btnEdit);
                tvName = itemView.findViewById(R.id.tvFoodName);
                tvPrice = itemView.findViewById(R.id.tvFoodPrice);
                tvStatus = itemView.findViewById(R.id.tvStatus);
                tvDesc = itemView.findViewById(R.id.tvFoodDesc);
            }
        }
    }
}
