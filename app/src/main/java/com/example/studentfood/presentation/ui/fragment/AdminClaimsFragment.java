package com.example.studentfood.presentation.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bumptech.glide.Glide;
import com.example.studentfood.R;
import com.example.studentfood.data.repository.PlaceClaimRepository;
import com.example.studentfood.data.repository.PlaceRepository;
import com.example.studentfood.data.repository.UserRepository;
import com.example.studentfood.domain.model.Owner;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.domain.model.PlaceClaim;
import com.example.studentfood.presentation.ui.adapter.ClaimAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AdminClaimsFragment extends Fragment {

    private RecyclerView rvClaims;
    private View layoutEmpty;
    private SwipeRefreshLayout swipeRefresh;
    private List<Map<String, Object>> claimList = new ArrayList<>();
    private ClaimAdapter adapter;
    private PlaceClaimRepository claimRepository;
    private PlaceRepository placeRepository;
    private UserRepository userRepository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_claims, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        claimRepository = PlaceClaimRepository.getInstance(requireContext());
        placeRepository = PlaceRepository.getInstance(requireContext());
        userRepository = UserRepository.getInstance(requireActivity().getApplication());
        
        rvClaims = view.findViewById(R.id.rvClaims);
        layoutEmpty = view.findViewById(R.id.layoutEmpty);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);

        setupRecyclerView();
        loadClaims();

        swipeRefresh.setOnRefreshListener(this::loadClaims);
    }

    private void setupRecyclerView() {
        adapter = new ClaimAdapter(claimList, new ClaimAdapter.OnClaimActionListener() {
            @Override
            public void onApprove(Map<String, Object> claim) {
                approveClaim(claim);
            }

            @Override
            public void onReject(Map<String, Object> claim) {
                showRejectDialog(claim);
            }

            @Override
            public void onImageClick(String imageUrl) {
                showImagePreview(imageUrl);
            }
        });
        rvClaims.setLayoutManager(new LinearLayoutManager(getContext()));
        rvClaims.setHasFixedSize(false);
        rvClaims.setAdapter(adapter);

        // Ẩn/hiện BottomNav khi cuộn
        if (requireActivity() instanceof com.example.studentfood.presentation.ui.activity.MainActivity) {
            ((com.example.studentfood.presentation.ui.activity.MainActivity) requireActivity())
                    .attachBottomNavToRecyclerView(rvClaims);
        }
    }

    private void showImagePreview(String imageUrl) {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_image_preview, null);
        ImageView imgPreview = dialogView.findViewById(R.id.imgPreview);
        View btnClose = dialogView.findViewById(R.id.btnClose);

        Glide.with(this).load(imageUrl).into(imgPreview);

        AlertDialog dialog = new AlertDialog.Builder(requireContext(), android.R.style.Theme_Black_NoTitleBar_Fullscreen)
                .setView(dialogView)
                .create();

        btnClose.setOnClickListener(v -> dialog.dismiss());
        imgPreview.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void loadClaims() {
        swipeRefresh.setRefreshing(true);
        executor.execute(() -> {
            List<PlaceClaim> pendingClaims = claimRepository.getPendingClaims();
            
            // Chuyển đổi từ domain model sang Map để tương thích với ClaimAdapter hiện tại
            List<Map<String, Object>> mappedList = new ArrayList<>();
            for (PlaceClaim c : pendingClaims) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", c.getClaimId());
                map.put("ownerId", c.getOwnerId());
                map.put("restaurantId", c.getPlaceId());
                
                // Lấy thông tin chi tiết
                Place place = placeRepository.getById(c.getPlaceId()).blockingGet();
                Owner owner = userRepository.getOwner(c.getOwnerId());
                
                map.put("restaurantName", place != null ? place.getPlaceName() : "Unknown Restaurant");
                map.put("ownerName", owner != null ? owner.getFullName() : "Unknown Owner");
                
                map.put("date", c.getCreatedAt());
                map.put("proofImage", c.getProofImage());
                mappedList.add(map);
            }

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    claimList.clear();
                    claimList.addAll(mappedList);
                    adapter.notifyDataSetChanged();
                    layoutEmpty.setVisibility(claimList.isEmpty() ? View.VISIBLE : View.GONE);
                    swipeRefresh.setRefreshing(false);
                });
            }
        });
    }

    private void approveClaim(Map<String, Object> claim) {
        int claimId = (int) claim.get("id");
        // Lấy adminId từ UserManager hoặc dùng ID mẫu
        String adminId = "ADM_001"; 

        executor.execute(() -> {
            try {
                claimRepository.approveClaim(claimId, adminId);
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Đã phê duyệt thành công", Toast.LENGTH_SHORT).show();
                    loadClaims();
                });
            } catch (Exception e) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Phê duyệt thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void showRejectDialog(Map<String, Object> claim) {
        EditText etReason = new EditText(getContext());
        etReason.setHint("Nhập lý do từ chối...");
        
        new AlertDialog.Builder(requireContext())
                .setTitle("Từ chối yêu cầu")
                .setView(etReason)
                .setPositiveButton("Xác nhận", (dialog, which) -> {
                    rejectClaim(claim, etReason.getText().toString());
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void rejectClaim(Map<String, Object> claim, String reason) {
        int claimId = (int) claim.get("id");
        String adminId = "ADM_001";

        executor.execute(() -> {
            try {
                claimRepository.rejectClaim(claimId, adminId, reason);
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Đã từ chối yêu cầu", Toast.LENGTH_SHORT).show();
                    loadClaims();
                });
            } catch (Exception e) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Thao tác thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
