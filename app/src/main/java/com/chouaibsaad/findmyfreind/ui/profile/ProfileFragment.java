package com.chouaibsaad.findmyfreind.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.chouaibsaad.findmyfreind.LoginActivity;
import com.chouaibsaad.findmyfreind.R;
import com.chouaibsaad.findmyfreind.SessionManager;
import com.google.android.material.button.MaterialButton;

public class ProfileFragment extends Fragment {

    private SessionManager sessionManager;

    private TextView tvAvatarInitial;
    private TextView tvUsername;
    private TextView tvEmail;
    private TextView tvUserId;
    private TextView tvUsernameInfo;
    private TextView tvEmailInfo;
    private MaterialButton btnLogout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_profile, container, false);

        sessionManager = new SessionManager(requireContext());

        // Initialize views
        tvAvatarInitial = root.findViewById(R.id.tvAvatarInitial);
        tvUsername = root.findViewById(R.id.tvUsername);
        tvEmail = root.findViewById(R.id.tvEmail);
        tvUserId = root.findViewById(R.id.tvUserId);
        tvUsernameInfo = root.findViewById(R.id.tvUsernameInfo);
        tvEmailInfo = root.findViewById(R.id.tvEmailInfo);
        btnLogout = root.findViewById(R.id.btnLogout);

        // Load user data
        loadUserData();

        // Logout button
        btnLogout.setOnClickListener(v -> showLogoutConfirmation());

        return root;
    }

    private void loadUserData() {
        String username = sessionManager.getUsername();
        String email = sessionManager.getEmail();
        int userId = sessionManager.getUserId();

        // Set avatar initial
        if (username != null && !username.isEmpty()) {
            tvAvatarInitial.setText(username.substring(0, 1).toUpperCase());
        } else {
            tvAvatarInitial.setText("U");
        }

        // Set header info
        if (username != null && !username.isEmpty()) {
            String displayName = username.substring(0, 1).toUpperCase() + username.substring(1);
            tvUsername.setText(displayName);
            tvUsernameInfo.setText(displayName);
        } else {
            tvUsername.setText("User");
            tvUsernameInfo.setText("Unknown");
        }

        // Set email
        if (email != null && !email.isEmpty()) {
            tvEmail.setText(email);
            tvEmailInfo.setText(email);
        } else {
            tvEmail.setText("No email set");
            tvEmailInfo.setText("Not provided");
        }

        // Set user ID
        if (userId > 0) {
            tvUserId.setText("#" + userId);
        } else {
            tvUserId.setText("#--");
        }
    }

    private void showLogoutConfirmation() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_logout_confirm, null);

        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setCancelable(true)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        // Cancel button
        dialogView.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());

        // Logout button
        dialogView.findViewById(R.id.btnLogout).setOnClickListener(v -> {
            dialog.dismiss();
            sessionManager.logout();
            Intent intent = new Intent(requireActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        });

        dialog.show();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh data when returning to fragment
        loadUserData();
    }
}
