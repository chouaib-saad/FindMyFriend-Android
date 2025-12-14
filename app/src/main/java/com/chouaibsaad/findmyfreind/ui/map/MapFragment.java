package com.chouaibsaad.findmyfreind.ui.map;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.chouaibsaad.findmyfreind.Config;
import com.chouaibsaad.findmyfreind.JSONParser;
import com.chouaibsaad.findmyfreind.LocationAdapter;
import com.chouaibsaad.findmyfreind.Position;
import com.chouaibsaad.findmyfreind.R;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

public class MapFragment extends Fragment implements OnMapReadyCallback {

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;

    // Friend location data (for selected friend)
    private double friendLatitude = 0;
    private double friendLongitude = 0;
    private String friendName = "";
    private String friendNumero = "";
    private boolean hasFriendLocation = false;

    // User location
    private double userLatitude = 0;
    private double userLongitude = 0;
    private boolean hasUserLocation = false;

    // Show all friends toggle
    private boolean showingAllFriends = false;
    private List<Marker> friendMarkers = new ArrayList<>();

    // Views
    private MaterialCardView friendInfoCard;
    private TextView tvEmptyMessage;
    private TextView tvFriendName;
    private TextView tvFriendCoords;
    private TextView tvDistance;
    private TextView tvInitial;
    private View avatarBg;
    private FloatingActionButton fabMyLocation;
    private MaterialButton btnShowFriends;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_map, container, false);

        // Initialize views
        friendInfoCard = root.findViewById(R.id.friendInfoCard);
        tvEmptyMessage = root.findViewById(R.id.tvEmptyMessage);
        tvFriendName = root.findViewById(R.id.tvFriendName);
        tvFriendCoords = root.findViewById(R.id.tvFriendCoords);
        tvDistance = root.findViewById(R.id.tvDistance);
        tvInitial = root.findViewById(R.id.tvInitial);
        avatarBg = root.findViewById(R.id.avatarBg);
        fabMyLocation = root.findViewById(R.id.fabMyLocation);
        btnShowFriends = root.findViewById(R.id.btnShowFriends);

        // Initialize location client
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        // Get friend location from arguments
        Bundle args = getArguments();
        if (args != null) {
            String latStr = args.getString("latitude");
            String lngStr = args.getString("longitude");
            friendName = args.getString("pseudo", "Friend");
            friendNumero = args.getString("numero", "");

            if (latStr != null && lngStr != null) {
                try {
                    friendLatitude = Double.parseDouble(latStr);
                    friendLongitude = Double.parseDouble(lngStr);
                    hasFriendLocation = true;
                } catch (NumberFormatException e) {
                    hasFriendLocation = false;
                }
            }
        }

        // Update UI based on friend location
        updateFriendInfoUI();

        // Setup map
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // FAB click - center on user location
        fabMyLocation.setOnClickListener(v -> centerOnUserLocation());

        // Show Friends toggle button
        btnShowFriends.setOnClickListener(v -> toggleShowFriends());

        return root;
    }

    private void toggleShowFriends() {
        showingAllFriends = !showingAllFriends;

        // Animate button
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(btnShowFriends, "scaleX", 1f, 0.9f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(btnShowFriends, "scaleY", 1f, 0.9f, 1f);
        scaleX.setDuration(200);
        scaleY.setDuration(200);
        scaleX.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleY.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleX.start();
        scaleY.start();

        if (showingAllFriends) {
            btnShowFriends.setText("Hide Friends");
            btnShowFriends.setIconResource(R.drawable.ic_visibility_off);
            // Fetch all friends from server
            new LoadFriendsTask(this).execute();
        } else {
            btnShowFriends.setText("Show Friends");
            btnShowFriends.setIconResource(R.drawable.ic_group);
            hideAllFriendsFromMap();
        }
    }

    /**
     * AsyncTask to load friends from PHP server
     */
    private static class LoadFriendsTask extends AsyncTask<Void, Void, ArrayList<Position>> {
        private WeakReference<MapFragment> fragmentRef;

        LoadFriendsTask(MapFragment fragment) {
            this.fragmentRef = new WeakReference<>(fragment);
        }

        @Override
        protected ArrayList<Position> doInBackground(Void... voids) {
            ArrayList<Position> positions = new ArrayList<>();
            try {
                JSONParser parser = new JSONParser();
                JSONObject json = parser.makeRequest(Config.URL_GetAll_Position);

                if (json != null && json.has("positions")) {
                    JSONArray array = json.getJSONArray("positions");
                    for (int i = 0; i < array.length(); i++) {
                        JSONObject obj = array.getJSONObject(i);
                        int id = obj.optInt("idposition", 0);
                        String pseudo = obj.optString("pseudo", "");
                        String numero = obj.optString("numéro", "");
                        String latitude = obj.optString("latitude", "");
                        String longitude = obj.optString("longitude", "");

                        positions.add(new Position(id, pseudo, numero, longitude, latitude));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return positions;
        }

        @Override
        protected void onPostExecute(ArrayList<Position> positions) {
            MapFragment fragment = fragmentRef.get();
            if (fragment != null && fragment.isAdded()) {
                fragment.showFriendsOnMap(positions);
            }
        }
    }

    private void showFriendsOnMap(ArrayList<Position> positions) {
        if (mMap == null)
            return;

        // Clear existing friend markers
        for (Marker marker : friendMarkers) {
            marker.remove();
        }
        friendMarkers.clear();

        if (positions.isEmpty()) {
            Toast.makeText(requireContext(), "No saved locations found", Toast.LENGTH_SHORT).show();
            return;
        }

        LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();
        boolean hasMarkers = false;

        for (Position pos : positions) {
            try {
                if (pos.latitude != null && pos.longitude != null &&
                        !pos.latitude.isEmpty() && !pos.longitude.isEmpty()) {

                    double lat = Double.parseDouble(pos.latitude);
                    double lng = Double.parseDouble(pos.longitude);

                    LatLng position = new LatLng(lat, lng);

                    // Get color based on name
                    float hue = getHueForName(pos.pseudo);

                    Marker marker = mMap.addMarker(new MarkerOptions()
                            .position(position)
                            .title(pos.pseudo != null ? pos.pseudo : "Friend")
                            .snippet("📞 " + (pos.numero != null ? pos.numero : ""))
                            .icon(BitmapDescriptorFactory.defaultMarker(hue)));

                    if (marker != null) {
                        friendMarkers.add(marker);
                        boundsBuilder.include(position);
                        hasMarkers = true;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Zoom to fit all markers
        if (hasMarkers) {
            if (hasUserLocation) {
                boundsBuilder.include(new LatLng(userLatitude, userLongitude));
            }
            try {
                LatLngBounds bounds = boundsBuilder.build();
                mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 100));
            } catch (Exception e) {
                e.printStackTrace();
            }

            Toast.makeText(requireContext(), friendMarkers.size() + " friends shown on map", Toast.LENGTH_SHORT).show();
        }
    }

    private void hideAllFriendsFromMap() {
        // Remove all friend markers
        for (Marker marker : friendMarkers) {
            marker.remove();
        }
        friendMarkers.clear();

        // Rebuild the map with just the selected friend (if any)
        setupMapMarkers();

        Toast.makeText(requireContext(), "Friends hidden", Toast.LENGTH_SHORT).show();
    }

    private float getHueForName(String name) {
        if (name == null || name.isEmpty()) {
            return BitmapDescriptorFactory.HUE_RED;
        }

        // Generate different hues based on name
        int hash = name.hashCode();
        float[] hues = {
                BitmapDescriptorFactory.HUE_RED,
                BitmapDescriptorFactory.HUE_ORANGE,
                BitmapDescriptorFactory.HUE_YELLOW,
                BitmapDescriptorFactory.HUE_GREEN,
                BitmapDescriptorFactory.HUE_CYAN,
                BitmapDescriptorFactory.HUE_AZURE,
                BitmapDescriptorFactory.HUE_BLUE,
                BitmapDescriptorFactory.HUE_VIOLET,
                BitmapDescriptorFactory.HUE_MAGENTA,
                BitmapDescriptorFactory.HUE_ROSE
        };
        return hues[Math.abs(hash) % hues.length];
    }

    private void updateFriendInfoUI() {
        if (hasFriendLocation) {
            friendInfoCard.setVisibility(View.VISIBLE);
            tvEmptyMessage.setVisibility(View.GONE);

            // Set friend name
            String displayName = friendName != null && !friendName.isEmpty() ? friendName : "Friend";
            displayName = displayName.substring(0, 1).toUpperCase() + displayName.substring(1).toLowerCase();
            tvFriendName.setText(displayName);

            // Set initial
            tvInitial.setText(displayName.substring(0, 1).toUpperCase());

            // Set avatar color
            int color = LocationAdapter.getColorForPseudo(friendName);
            GradientDrawable bgDrawable = (GradientDrawable) avatarBg.getBackground();
            if (bgDrawable != null) {
                bgDrawable.setColor(color);
            }

            // Set coordinates
            tvFriendCoords.setText(String.format("%.5f, %.5f", friendLatitude, friendLongitude));
        } else {
            friendInfoCard.setVisibility(View.GONE);
            tvEmptyMessage.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        // Map UI settings
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.getUiSettings().setMapToolbarEnabled(false);
        mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);

        // Get user location and setup map
        getUserLocationAndSetupMap();
    }

    private void getUserLocationAndSetupMap() {
        if (ActivityCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[] { Manifest.permission.ACCESS_FINE_LOCATION }, 100);
            return;
        }

        try {
            mMap.setMyLocationEnabled(true);
            mMap.getUiSettings().setMyLocationButtonEnabled(false); // We have custom FAB
        } catch (SecurityException e) {
            e.printStackTrace();
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                userLatitude = location.getLatitude();
                userLongitude = location.getLongitude();
                hasUserLocation = true;
            }
            setupMapMarkers();
        }).addOnFailureListener(e -> {
            setupMapMarkers();
        });
    }

    private void setupMapMarkers() {
        if (mMap == null)
            return;

        mMap.clear();
        friendMarkers.clear();
        showingAllFriends = false;
        btnShowFriends.setText("Show Friends");
        btnShowFriends.setIconResource(R.drawable.ic_group);

        LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();

        // Add friend marker if available
        if (hasFriendLocation) {
            LatLng friendPos = new LatLng(friendLatitude, friendLongitude);
            mMap.addMarker(new MarkerOptions()
                    .position(friendPos)
                    .title(friendName != null ? friendName : "Friend")
                    .snippet("📞 " + friendNumero)
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)));
            boundsBuilder.include(friendPos);

            // Add user marker and draw route if we have user location
            if (hasUserLocation) {
                LatLng userPos = new LatLng(userLatitude, userLongitude);
                mMap.addMarker(new MarkerOptions()
                        .position(userPos)
                        .title("My Location")
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
                boundsBuilder.include(userPos);

                // Draw polyline route
                mMap.addPolyline(new PolylineOptions()
                        .add(userPos, friendPos)
                        .width(8f)
                        .color(Color.parseColor("#1E88E5"))
                        .geodesic(true));

                // Calculate and show distance
                float[] results = new float[1];
                Location.distanceBetween(userLatitude, userLongitude, friendLatitude, friendLongitude, results);
                float distanceKm = results[0] / 1000;
                tvDistance.setText(String.format("%.1f km", distanceKm));

                // Fit both markers
                try {
                    LatLngBounds bounds = boundsBuilder.build();
                    mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 150));
                } catch (Exception e) {
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(friendPos, 12f));
                }
            } else {
                // No user location, just show friend
                tvDistance.setText("-- km");
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(friendPos, 15f));
            }
        } else {
            // No friend location - show default or user location
            if (hasUserLocation) {
                LatLng userPos = new LatLng(userLatitude, userLongitude);
                mMap.addMarker(new MarkerOptions()
                        .position(userPos)
                        .title("My Location")
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userPos, 15f));
            } else {
                // Default location (Tunisia center)
                LatLng defaultPos = new LatLng(33.8869, 9.5375);
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(defaultPos, 5f));
            }
        }
    }

    private void centerOnUserLocation() {
        if (hasUserLocation && mMap != null) {
            LatLng userPos = new LatLng(userLatitude, userLongitude);
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userPos, 16f));
        } else {
            Toast.makeText(requireContext(), "Getting your location...", Toast.LENGTH_SHORT).show();
            getUserLocationAndSetupMap();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
            @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getUserLocationAndSetupMap();
        }
    }

    /**
     * Set friend location to display on map
     */
    public void setFriendLocation(String latitude, String longitude, String pseudo, String numero) {
        try {
            friendLatitude = Double.parseDouble(latitude);
            friendLongitude = Double.parseDouble(longitude);
            friendName = pseudo;
            friendNumero = numero;
            hasFriendLocation = true;

            updateFriendInfoUI();
            if (mMap != null) {
                setupMapMarkers();
            }
        } catch (NumberFormatException e) {
            hasFriendLocation = false;
        }
    }
}
