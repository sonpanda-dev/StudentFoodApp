package com.example.studentfood.presentation.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.studentfood.R;
import com.example.studentfood.domain.model.User;

import java.util.ArrayList;
import java.util.List;

public class ProfileAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_MENU_CONTAINER = 1;
    private static final int TYPE_LOGOUT = 2;
    private static final int TYPE_GUEST = 3;

    private User user;
    private List<ProfileMenuItem> menuItems;
    private OnProfileClickListener listener;

    public interface OnProfileClickListener {
        void onMenuItemClick(ProfileMenuItem item);
        void onLogoutClick();
        void onLoginClick();
        void onAvatarClick();
    }

    public ProfileAdapter(OnProfileClickListener listener) {
        this.listener = listener;
        this.menuItems = new ArrayList<>();
    }

    public void setData(User user, List<ProfileMenuItem> menuItems) {
        this.user = user;
        this.menuItems = menuItems;
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        if (user == null) {
            return TYPE_GUEST;
        }
        if (position == 0) return TYPE_HEADER;
        if (position == 1) return TYPE_MENU_CONTAINER;
        return TYPE_LOGOUT;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        switch (viewType) {
            case TYPE_HEADER:
                return new HeaderViewHolder(inflater.inflate(R.layout.item_profile_section_header, parent, false));
            case TYPE_MENU_CONTAINER:
                return new MenuContainerViewHolder(inflater.inflate(R.layout.item_profile_menu_container, parent, false));
            case TYPE_LOGOUT:
                return new LogoutViewHolder(inflater.inflate(R.layout.item_profile_logout, parent, false));
            case TYPE_GUEST:
                return new GuestViewHolder(inflater.inflate(R.layout.layout_profile_guest, parent, false));
            default:
                throw new IllegalArgumentException("Invalid view type");
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            ((HeaderViewHolder) holder).bind(user);
        } else if (holder instanceof MenuContainerViewHolder) {
            ((MenuContainerViewHolder) holder).bind(menuItems);
        } else if (holder instanceof LogoutViewHolder) {
            ((LogoutViewHolder) holder).itemView.setOnClickListener(v -> listener.onLogoutClick());
        } else if (holder instanceof GuestViewHolder) {
            ((GuestViewHolder) holder).btnGoToLogin.setOnClickListener(v -> listener.onLoginClick());
        }
    }

    @Override
    public int getItemCount() {
        if (user == null) return 1; // Only Guest view
        return 3; // Header + Menu Container + Logout
    }

    class HeaderViewHolder extends RecyclerView.ViewHolder {
        ImageView imgAvatar;
        TextView tvUserName, tvUserEmail, tvUserPhone;

        HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            imgAvatar = itemView.findViewById(R.id.imgAvatar);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserEmail = itemView.findViewById(R.id.tvUserEmail);
            tvUserPhone = itemView.findViewById(R.id.tvUserPhone);

            itemView.setOnClickListener(v -> listener.onAvatarClick());
            imgAvatar.setOnClickListener(v -> listener.onAvatarClick());
        }

        void bind(User user) {
            tvUserName.setText(user.getFullName());
            tvUserEmail.setText(user.getEmail());
            tvUserPhone.setText(user.getPhoneNumber());
            Glide.with(itemView.getContext())
                    .load(user.getAvatarUrl())
                    .placeholder(R.drawable.ic_user)
                    .error(R.drawable.ic_user)
                    .circleCrop()
                    .into(imgAvatar);
        }
    }

    class MenuContainerViewHolder extends RecyclerView.ViewHolder {
        LinearLayout container;

        MenuContainerViewHolder(@NonNull View itemView) {
            super(itemView);
            container = itemView.findViewById(R.id.menuItemsContainer);
        }

        void bind(List<ProfileMenuItem> items) {
            container.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(container.getContext());
            for (int i = 0; i < items.size(); i++) {
                ProfileMenuItem item = items.get(i);
                View row = inflater.inflate(R.layout.item_menu_row, container, false);
                
                ImageView icon = row.findViewById(R.id.imgMenuIcon);
                TextView title = row.findViewById(R.id.tvMenuTitle);
                
                icon.setImageResource(item.getIconRes());
                title.setText(item.getTitle());
                
                if (item.isHighlight()) {
                    title.setTextColor(container.getContext().getResources().getColor(R.color.light_blue_600));
                    title.setTypeface(null, android.graphics.Typeface.BOLD);
                }

                row.setOnClickListener(v -> listener.onMenuItemClick(item));
                container.addView(row);

                // Add divider if not last
                if (i < items.size() - 1) {
                    View divider = new View(container.getContext());
                    divider.setLayoutParams(new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, 1));
                    divider.setBackgroundColor(0xFFEEEEEE);
                    container.addView(divider);
                }
            }
        }
    }

    static class LogoutViewHolder extends RecyclerView.ViewHolder {
        LogoutViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }

    static class GuestViewHolder extends RecyclerView.ViewHolder {
        View btnGoToLogin;
        GuestViewHolder(@NonNull View itemView) {
            super(itemView);
            btnGoToLogin = itemView.findViewById(R.id.btnGoToLogin);
        }
    }
}
