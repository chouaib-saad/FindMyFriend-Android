package com.chouaibsaad.findmyfreind.ui.dashboard;

import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.chouaibsaad.findmyfreind.R;
import com.chouaibsaad.findmyfreind.RecentVisitsManager;
import com.chouaibsaad.findmyfreind.databinding.FragmentDashboardBinding;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private RecentVisitsManager recentVisitsManager;

    public View onCreateView(@NonNull LayoutInflater inflater,
            ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // Initialize recent visits manager
        recentVisitsManager = new RecentVisitsManager(requireContext());

        // Send request button
        binding.btnRequest.setOnClickListener(view -> {
            String number = binding.edtPhone.getText().toString().trim();

            if (number.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter a phone number", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                SmsManager manager = SmsManager.getDefault();
                manager.sendTextMessage(number, null,
                        "FindMyFreinds: Envoyer moi votre position",
                        null, null);
                Toast.makeText(requireContext(), "Request sent to " + number, Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(requireContext(), "Failed to send SMS: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        // Load recent visits
        loadRecentVisits();

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh recent visits when returning to this fragment
        loadRecentVisits();
    }

    /**
     * Load and display recent visited locations
     */
    private void loadRecentVisits() {
        List<RecentVisitsManager.RecentVisit> visits = recentVisitsManager.getRecentVisits();

        View recentSection = binding.getRoot().findViewById(R.id.recentSection);
        LinearLayout container = binding.getRoot().findViewById(R.id.recentItemsContainer);

        if (visits.isEmpty()) {
            recentSection.setVisibility(View.GONE);
            return;
        }

        // Show section
        recentSection.setVisibility(View.VISIBLE);

        // Clear existing items
        container.removeAllViews();

        // Add recent items (vertical list style)
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (int i = 0; i < visits.size(); i++) {
            RecentVisitsManager.RecentVisit visit = visits.get(i);
            View itemView = inflater.inflate(R.layout.item_recent_visit, container, false);

            // Set data
            TextView tvName = itemView.findViewById(R.id.tvName);
            TextView tvCoordinates = itemView.findViewById(R.id.tvCoordinates);
            TextView tvDate = itemView.findViewById(R.id.tvDate);
            View btnRequest = itemView.findViewById(R.id.btnRequest);

            // Display name or phone number
            String displayName = visit.pseudo != null && !visit.pseudo.isEmpty()
                    ? visit.pseudo
                    : visit.numero;
            tvName.setText(displayName);
            tvCoordinates.setText(visit.getFormattedCoordinates());
            tvDate.setText(visit.getFormattedDate());

            // Request button click - fill phone number
            btnRequest.setOnClickListener(v -> {
                if (visit.numero != null && !visit.numero.isEmpty()) {
                    binding.edtPhone.setText(visit.numero);
                    Toast.makeText(requireContext(), "Phone number filled", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(requireContext(), "No phone number available", Toast.LENGTH_SHORT).show();
                }
            });

            container.addView(itemView);

            // Add divider between items (not after last)
            if (i < visits.size() - 1) {
                View divider = new View(requireContext());
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 1);
                params.setMargins(0, 0, 0, 0);
                divider.setLayoutParams(params);
                divider.setBackgroundColor(0xFFEEEEEE);
                container.addView(divider);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}