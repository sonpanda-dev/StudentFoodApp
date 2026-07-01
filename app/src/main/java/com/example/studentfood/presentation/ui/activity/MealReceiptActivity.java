package com.example.studentfood.presentation.ui.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.studentfood.R;
import com.example.studentfood.data.manager.UserManager;
import com.example.studentfood.databinding.ActivityUserStatisticBinding;
import com.example.studentfood.domain.model.MealReceipt;
import com.example.studentfood.domain.model.User;
import com.example.studentfood.presentation.ui.adapter.MealReceiptAdapter;
import com.example.studentfood.presentation.viewmodel.MealReceiptViewModel;
import com.example.studentfood.presentation.viewmodel.ViewModelFactory;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Activity hiển thị thống kê chi tiêu dựa trên MealReceipt.
 * Tuân thủ MVVM và Clean Architecture.
 */
public class MealReceiptActivity extends AppCompatActivity {

    private ActivityUserStatisticBinding binding;
    private MealReceiptViewModel viewModel;
    private MealReceiptAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUserStatisticBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        initViewModel();
        setupToolbar();
        setupRecyclerView();
        setupPieChart();
        observeViewModel();
        loadData();
    }

    private void initViewModel() {
        ViewModelFactory factory = new ViewModelFactory(this);
        viewModel = new ViewModelProvider(this, factory).get(MealReceiptViewModel.class);
    }

    private void setupToolbar() {
        View toolbar = findViewById(R.id.layoutToolbar);
        if (toolbar != null) {
            TextView txtTitle = toolbar.findViewById(R.id.txtTitle);
            if (txtTitle != null) {
                txtTitle.setText("Thống kê chi tiêu");
            }
            View btnBack = toolbar.findViewById(R.id.btnBack);
            if (btnBack != null) {
                btnBack.setOnClickListener(v -> finish());
            }
        }
    }

    private void setupRecyclerView() {
        adapter = new MealReceiptAdapter();
        binding.rvRecentSpending.setLayoutManager(new LinearLayoutManager(this));
        binding.rvRecentSpending.setAdapter(adapter);

        adapter.setOnReceiptLongClickListener(receipt -> {
            // Xử lý xóa hoặc sửa hóa đơn nếu cần
            User user = UserManager.getUser(this);
            if (user != null) {
                viewModel.deleteReceipt(receipt.getReceiptId(), user.getUserId());
                Toast.makeText(this, "Đã xóa hóa đơn", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupPieChart() {
        PieChart pieChart = binding.pieChart;
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setExtraOffsets(5, 10, 5, 5);
        pieChart.setDragDecelerationFrictionCoef(0.95f);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(android.R.color.white);
        pieChart.setTransparentCircleRadius(61f);
        pieChart.setCenterText("Chi tiêu theo bữa");
        pieChart.setCenterTextSize(16f);
    }

    private void observeViewModel() {
        viewModel.getTotalSpending().observe(this, total -> {
            if (total != null) {
                binding.tvTotalSpendingMonth.setText(String.format(Locale.getDefault(), "%,.0fđ", total));
            } else {
                binding.tvTotalSpendingMonth.setText("0đ");
            }
        });

        viewModel.getReceipts().observe(this, receipts -> {
            if (receipts != null) {
                adapter.setReceipts(receipts);
                updateChartData(receipts);
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            // Có thể thêm ProgressBar ở đây nếu layout có hỗ trợ
        });
    }

    private void updateChartData(List<MealReceipt> receipts) {
        if (receipts == null || receipts.isEmpty()) {
            binding.pieChart.clear();
            binding.pieChart.setNoDataText("Chưa có dữ liệu chi tiêu");
            return;
        }

        Map<String, Double> mealTotals = new HashMap<>();
        for (MealReceipt receipt : receipts) {
            String type = receipt.getMealType() != null ? receipt.getMealType().name() : "OTHER";
            mealTotals.put(type, mealTotals.getOrDefault(type, 0.0) + receipt.getAmount());
        }

        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Double> entry : mealTotals.entrySet()) {
            entries.add(new PieEntry(entry.getValue().floatValue(), translateMealType(entry.getKey())));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(android.R.color.black);

        PieData data = new PieData(dataSet);
        binding.pieChart.setData(data);
        binding.pieChart.invalidate();
    }

    private String translateMealType(String type) {
        switch (type) {
            case "BREAKFAST": return "Sáng";
            case "LUNCH": return "Trưa";
            case "DINNER": return "Tối";
            case "SNACK": return "Ăn vặt";
            default: return "Khác";
        }
    }

    private void loadData() {
        User user = UserManager.getUser(this);
        if (user != null) {
            viewModel.loadData(user.getUserId());
        } else {
            Toast.makeText(this, "Vui lòng đăng nhập để xem thống kê", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
