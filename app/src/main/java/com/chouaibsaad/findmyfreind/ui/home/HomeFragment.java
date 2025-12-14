package com.chouaibsaad.findmyfreind.ui.home;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.chouaibsaad.findmyfreind.Config;
import com.chouaibsaad.findmyfreind.JSONParser;
import com.chouaibsaad.findmyfreind.LocationAdapter;
import com.chouaibsaad.findmyfreind.Position;
import com.chouaibsaad.findmyfreind.R;
import com.chouaibsaad.findmyfreind.RecentVisitsManager;
import com.chouaibsaad.findmyfreind.ui.map.MapFragment;
import com.chouaibsaad.findmyfreind.Position;
import com.chouaibsaad.findmyfreind.R;
import com.chouaibsaad.findmyfreind.RecentVisitsManager;
import com.chouaibsaad.findmyfreind.databinding.FragmentHomeBinding;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private ArrayList<Position> data = new ArrayList<>();
    private LocationAdapter locationAdapter;
    private TextView tvLocationCount;
    private TextView tvLastSync;
    private LinearLayout emptyStateView;
    private ListView listViewLocations;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
            ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // Initialize views
        tvLocationCount = root.findViewById(R.id.tvLocationCount);
        tvLastSync = root.findViewById(R.id.tvLastSync);
        emptyStateView = root.findViewById(R.id.emptyStateView);
        listViewLocations = binding.listViewLocations;

        // Initialize custom adapter for ListView
        locationAdapter = new LocationAdapter(requireContext(), data);
        listViewLocations.setAdapter(locationAdapter);

        // Set up adapter click listener for ripple animation + click handling
        locationAdapter.setOnItemClickListener(pos -> {
            if (pos != null) {
                // Save to recent visits
                RecentVisitsManager recentManager = new RecentVisitsManager(requireContext());
                recentManager.addVisit(pos);

                // Navigate to Map Fragment with location data
                Bundle args = new Bundle();
                args.putString("latitude", pos.latitude);
                args.putString("longitude", pos.longitude);
                args.putString("pseudo", pos.pseudo);
                args.putString("numero", pos.numero);

                androidx.navigation.NavController navController = androidx.navigation.Navigation
                        .findNavController(requireActivity(), R.id.nav_host_fragment_activity_main);
                navController.navigate(R.id.navigation_map, args);
            }
        });

        // Set up long-press listener for context menu
        locationAdapter.setOnLongPressListener((pos, index) -> {
            if (pos != null) {
                showContextMenu(pos, index);
            }
        });

        // Button click → start download
        binding.btnDownload.setOnClickListener(v -> new DownloadTask(HomeFragment.this).execute());

        // Update initial UI state
        updateUIState();

        return root;
    }

    /**
     * Show bottom sheet context menu
     */
    private void showContextMenu(Position pos, int index) {
        BottomSheetDialog bottomSheet = new BottomSheetDialog(requireContext(),
                R.style.Theme_FindMyFreind_BottomSheetDialog);
        View sheetView = LayoutInflater.from(requireContext()).inflate(R.layout.bottom_sheet_context_menu, null);
        bottomSheet.setContentView(sheetView);

        // Set user info in header
        String pseudo = pos.pseudo != null && !pos.pseudo.isEmpty() ? pos.pseudo : "Unknown";
        String numero = pos.numero != null ? pos.numero : "N/A";

        TextView tvInitial = sheetView.findViewById(R.id.tvMenuInitial);
        TextView tvUserName = sheetView.findViewById(R.id.tvMenuUserName);
        TextView tvPhone = sheetView.findViewById(R.id.tvMenuPhone);
        View avatarBg = sheetView.findViewById(R.id.avatarBg);

        tvInitial.setText(pseudo.substring(0, 1).toUpperCase());
        tvUserName.setText(pseudo.substring(0, 1).toUpperCase() + pseudo.substring(1).toLowerCase());
        tvPhone.setText(numero);

        // Set avatar color
        int color = LocationAdapter.getColorForPseudo(pseudo);
        GradientDrawable bgDrawable = (GradientDrawable) avatarBg.getBackground();
        if (bgDrawable != null) {
            bgDrawable.setColor(color);
        }

        // Edit option
        sheetView.findViewById(R.id.menuEdit).setOnClickListener(v -> {
            bottomSheet.dismiss();
            showEditDialog(pos, index);
        });

        // Call option
        sheetView.findViewById(R.id.menuCall).setOnClickListener(v -> {
            bottomSheet.dismiss();
            callPhoneNumber(pos.numero);
        });

        // Delete option
        sheetView.findViewById(R.id.menuDelete).setOnClickListener(v -> {
            bottomSheet.dismiss();
            showDeleteConfirmation(pos, index);
        });

        bottomSheet.show();
    }

    /**
     * Show edit location dialog
     */
    private void showEditDialog(Position pos, int index) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_location, null);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        // Get input fields
        TextInputEditText etPseudo = dialogView.findViewById(R.id.etPseudo);
        TextInputEditText etNumero = dialogView.findViewById(R.id.etNumero);
        TextInputEditText etLatitude = dialogView.findViewById(R.id.etLatitude);
        TextInputEditText etLongitude = dialogView.findViewById(R.id.etLongitude);

        // Pre-fill with current values
        etPseudo.setText(pos.pseudo);
        etNumero.setText(pos.numero);
        etLatitude.setText(pos.latitude);
        etLongitude.setText(pos.longitude);

        // Cancel button
        dialogView.findViewById(R.id.btnEditCancel).setOnClickListener(v -> dialog.dismiss());

        // Save button
        dialogView.findViewById(R.id.btnEditSave).setOnClickListener(v -> {
            String newPseudo = etPseudo.getText() != null ? etPseudo.getText().toString().trim() : "";
            String newNumero = etNumero.getText() != null ? etNumero.getText().toString().trim() : "";
            String newLatitude = etLatitude.getText() != null ? etLatitude.getText().toString().trim() : "";
            String newLongitude = etLongitude.getText() != null ? etLongitude.getText().toString().trim() : "";

            if (newPseudo.isEmpty() || newNumero.isEmpty() || newLatitude.isEmpty() || newLongitude.isEmpty()) {
                Toast.makeText(requireContext(), "All fields are required", Toast.LENGTH_SHORT).show();
                return;
            }

            dialog.dismiss();

            // Create updated position
            Position updatedPos = new Position(pos.idposition, newPseudo, newNumero, newLongitude, newLatitude);
            new UpdateTask(HomeFragment.this, updatedPos, index).execute();
        });

        dialog.show();
    }

    /**
     * Call a phone number
     */
    private void callPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            Toast.makeText(requireContext(), "No phone number available", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent callIntent = new Intent(Intent.ACTION_DIAL);
        callIntent.setData(Uri.parse("tel:" + phoneNumber));
        startActivity(callIntent);
    }

    /**
     * Show delete confirmation dialog with modern UI
     */
    private void showDeleteConfirmation(Position pos, int index) {
        String name = pos.pseudo != null && !pos.pseudo.isEmpty() ? pos.pseudo : "this location";

        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_delete_confirm, null);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        TextView tvMessage = dialogView.findViewById(R.id.tvDialogMessage);
        tvMessage.setText("Are you sure you want to delete " + name + "'s location? This action cannot be undone.");

        dialogView.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());

        dialogView.findViewById(R.id.btnDelete).setOnClickListener(v -> {
            dialog.dismiss();
            new DeleteTask(HomeFragment.this, pos.idposition, index).execute();
        });

        dialog.show();
    }

    /**
     * Update UI based on data state (empty or with items)
     */
    private void updateUIState() {
        if (data.isEmpty()) {
            emptyStateView.setVisibility(View.VISIBLE);
            listViewLocations.setVisibility(View.GONE);
            tvLocationCount.setText("0 locations");
        } else {
            emptyStateView.setVisibility(View.GONE);
            listViewLocations.setVisibility(View.VISIBLE);
            tvLocationCount.setText(data.size() + " location" + (data.size() > 1 ? "s" : ""));
        }
    }

    /**
     * Update the last sync timestamp
     */
    private void updateLastSyncTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        String currentTime = sdf.format(new Date());
        tvLastSync.setText("Last sync: " + currentTime);
    }

    /**
     * AsyncTask to update a location on the server
     */
    @SuppressWarnings("deprecation")
    private static class UpdateTask extends AsyncTask<Void, Void, Boolean> {
        private final WeakReference<HomeFragment> fragmentRef;
        private final Position updatedPosition;
        private final int index;
        private AlertDialog progressDialog;
        private String message = "";

        UpdateTask(HomeFragment fragment, Position position, int index) {
            this.fragmentRef = new WeakReference<>(fragment);
            this.updatedPosition = position;
            this.index = index;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            HomeFragment fragment = fragmentRef.get();
            if (fragment == null || fragment.getActivity() == null)
                return;

            View dialogView = LayoutInflater.from(fragment.requireContext())
                    .inflate(R.layout.dialog_progress, null);

            TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
            TextView tvMessage = dialogView.findViewById(R.id.tvDialogMessage);
            tvTitle.setText("Saving...");
            tvMessage.setText("Updating location information");

            progressDialog = new AlertDialog.Builder(fragment.requireContext())
                    .setView(dialogView)
                    .setCancelable(false)
                    .create();

            if (progressDialog.getWindow() != null) {
                progressDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }
            progressDialog.show();
        }

        @Override
        protected Boolean doInBackground(Void... voids) {
            HomeFragment fragment = fragmentRef.get();
            if (fragment == null)
                return false;

            JSONParser parser = new JSONParser();
            boolean success = false;

            try {
                HashMap<String, String> params = new HashMap<>();
                params.put("idposition", String.valueOf(updatedPosition.idposition));
                params.put("pseudo", updatedPosition.pseudo);
                params.put("numero", updatedPosition.numero);
                params.put("latitude", updatedPosition.latitude);
                params.put("longitude", updatedPosition.longitude);

                JSONObject response = parser.makeHttpRequest(Config.URL_Update_Position, "POST", params);

                if (response != null) {
                    int successCode = response.getInt("success");
                    message = response.optString("message", "");
                    success = successCode == 1;
                }
            } catch (Exception e) {
                e.printStackTrace();
                message = "Error: " + e.getMessage();
            }

            return success;
        }

        @Override
        protected void onPostExecute(Boolean success) {
            HomeFragment fragment = fragmentRef.get();
            if (fragment == null || fragment.getActivity() == null) {
                if (progressDialog != null && progressDialog.isShowing())
                    progressDialog.dismiss();
                return;
            }

            if (progressDialog != null && progressDialog.isShowing())
                progressDialog.dismiss();

            if (success) {
                fragment.locationAdapter.updateItem(index, updatedPosition);
                fragment.updateUIState();
                Toast.makeText(fragment.requireContext(), "Location updated successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(fragment.requireContext(), "Update failed: " + message, Toast.LENGTH_LONG).show();
            }
        }
    }

    /**
     * AsyncTask to delete a location from the server
     */
    @SuppressWarnings("deprecation")
    private static class DeleteTask extends AsyncTask<Void, Void, Boolean> {
        private final WeakReference<HomeFragment> fragmentRef;
        private final int idposition;
        private final int index;
        private AlertDialog progressDialog;
        private String message = "";

        DeleteTask(HomeFragment fragment, int idposition, int index) {
            this.fragmentRef = new WeakReference<>(fragment);
            this.idposition = idposition;
            this.index = index;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            HomeFragment fragment = fragmentRef.get();
            if (fragment == null || fragment.getActivity() == null)
                return;

            View dialogView = LayoutInflater.from(fragment.requireContext())
                    .inflate(R.layout.dialog_progress, null);

            TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
            TextView tvMessage = dialogView.findViewById(R.id.tvDialogMessage);
            tvTitle.setText("Deleting...");
            tvMessage.setText("Removing location from server");

            progressDialog = new AlertDialog.Builder(fragment.requireContext())
                    .setView(dialogView)
                    .setCancelable(false)
                    .create();

            if (progressDialog.getWindow() != null) {
                progressDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }
            progressDialog.show();
        }

        @Override
        protected Boolean doInBackground(Void... voids) {
            HomeFragment fragment = fragmentRef.get();
            if (fragment == null)
                return false;

            JSONParser parser = new JSONParser();
            boolean success = false;

            try {
                HashMap<String, String> params = new HashMap<>();
                params.put("idposition", String.valueOf(idposition));

                JSONObject response = parser.makeHttpRequest(Config.URL_Delete_Position, "POST", params);

                if (response != null) {
                    int successCode = response.getInt("success");
                    message = response.optString("message", "");
                    success = successCode == 1;
                }
            } catch (Exception e) {
                e.printStackTrace();
                message = "Error: " + e.getMessage();
            }

            return success;
        }

        @Override
        protected void onPostExecute(Boolean success) {
            HomeFragment fragment = fragmentRef.get();
            if (fragment == null || fragment.getActivity() == null) {
                if (progressDialog != null && progressDialog.isShowing())
                    progressDialog.dismiss();
                return;
            }

            if (progressDialog != null && progressDialog.isShowing())
                progressDialog.dismiss();

            if (success) {
                fragment.locationAdapter.removeItem(index);
                fragment.data.remove(index);
                fragment.updateUIState();
                Toast.makeText(fragment.requireContext(), "Location deleted successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(fragment.requireContext(), "Delete failed: " + message, Toast.LENGTH_LONG).show();
            }
        }
    }

    @SuppressWarnings("deprecation")
    private static class DownloadTask extends AsyncTask<Void, Void, JSONObject> {
        private final WeakReference<HomeFragment> fragmentRef;
        private AlertDialog alert;

        DownloadTask(HomeFragment fragment) {
            this.fragmentRef = new WeakReference<>(fragment);
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            HomeFragment fragment = fragmentRef.get();
            if (fragment == null || fragment.getActivity() == null)
                return;

            View dialogView = LayoutInflater.from(fragment.requireContext())
                    .inflate(R.layout.dialog_progress, null);

            TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
            TextView tvMessage = dialogView.findViewById(R.id.tvDialogMessage);
            tvTitle.setText("Syncing...");
            tvMessage.setText("Fetching locations from server");

            alert = new AlertDialog.Builder(fragment.requireContext())
                    .setView(dialogView)
                    .setCancelable(false)
                    .create();

            if (alert.getWindow() != null) {
                alert.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }
            alert.show();
        }

        @Override
        protected JSONObject doInBackground(Void... voids) {
            HomeFragment fragment = fragmentRef.get();
            if (fragment == null)
                return null;

            JSONParser parser = new JSONParser();
            JSONObject response = null;

            try {
                response = parser.makeHttpRequest(Config.URL_GetAll_Position, "GET", null);
                if (response != null && response.getInt("success") == 1) {
                    JSONArray tableau = response.getJSONArray("positions");
                    fragment.data.clear();

                    for (int i = 0; i < tableau.length(); i++) {
                        JSONObject obj = tableau.getJSONObject(i);

                        int idposition = Integer.parseInt(obj.getString("idposition"));
                        String pseudo = obj.getString("pseudo");
                        String numero = obj.getString("numero");
                        String longitude = obj.getString("longitude");
                        String latitude = obj.getString("latitude");

                        fragment.data.add(new Position(idposition, pseudo, numero, longitude, latitude));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            return response;
        }

        @Override
        protected void onPostExecute(JSONObject response) {
            HomeFragment fragment = fragmentRef.get();
            if (fragment == null || fragment.getActivity() == null) {
                if (alert != null && alert.isShowing())
                    alert.dismiss();
                return;
            }

            if (alert != null && alert.isShowing())
                alert.dismiss();

            fragment.locationAdapter.updateData(fragment.data);
            fragment.updateUIState();
            fragment.updateLastSyncTime();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
