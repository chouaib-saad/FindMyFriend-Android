package com.chouaibsaad.findmyfreind;

import androidx.fragment.app.FragmentActivity;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.chouaibsaad.findmyfreind.databinding.ActivityMapsBinding;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private ActivityMapsBinding binding;
    private double receivedLatitude;
    private double receivedLongitude;
    private String receivedPseudo;
    private String receivedNumero;
    private boolean hasValidLocation = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMapsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Get and validate the coordinates from the intent
        String longitudeStr = getIntent().getStringExtra("longitude");
        String latitudeStr = getIntent().getStringExtra("latitude");
        receivedPseudo = getIntent().getStringExtra("pseudo");
        receivedNumero = getIntent().getStringExtra("numero");

        Log.d("MapsActivity", "Received coordinates - Lat: " + latitudeStr + ", Long: " + longitudeStr);
        Log.d("MapsActivity", "Received user info - Pseudo: " + receivedPseudo + ", Numero: " + receivedNumero);

        if (longitudeStr != null && latitudeStr != null &&
                !longitudeStr.trim().isEmpty() && !latitudeStr.trim().isEmpty()) {
            try {
                receivedLatitude = Double.parseDouble(latitudeStr.trim());
                receivedLongitude = Double.parseDouble(longitudeStr.trim());
                hasValidLocation = true;
                Log.d("MapsActivity", "Parsed coordinates - Lat: " + receivedLatitude + ", Long: " + receivedLongitude);
            } catch (NumberFormatException e) {
                Log.e("MapsActivity", "Error parsing coordinates", e);
                Toast.makeText(this, "Invalid location coordinates received", Toast.LENGTH_LONG).show();
                hasValidLocation = false;
            }
        } else {
            Log.w("MapsActivity", "No valid coordinates received");
            Toast.makeText(this, "No location data received", Toast.LENGTH_LONG).show();
            hasValidLocation = false;
        }

        // Obtain the SupportMapFragment and get notified when the map is ready to be
        // used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        double latitude, longitude;
        String title;
        String snippet;

        if (hasValidLocation) {
            latitude = receivedLatitude;
            longitude = receivedLongitude;

            // Use the pseudo as the marker title, or "Friend" if not available
            if (receivedPseudo != null && !receivedPseudo.trim().isEmpty()) {
                // Capitalize the first letter
                title = receivedPseudo.substring(0, 1).toUpperCase() + receivedPseudo.substring(1);
            } else {
                title = "Friend's Location";
            }

            // Build the snippet with phone number and coordinates
            StringBuilder snippetBuilder = new StringBuilder();
            if (receivedNumero != null && !receivedNumero.trim().isEmpty()) {
                snippetBuilder.append("📞 ").append(receivedNumero).append("\n");
            }
            snippetBuilder.append("📍 ").append(String.format("%.5f, %.5f", latitude, longitude));
            snippet = snippetBuilder.toString();

            Toast.makeText(this, "Showing " + title + "'s location", Toast.LENGTH_SHORT).show();
        } else {
            // Default to a central location if no valid coordinates
            latitude = 31.6295; // Morocco center
            longitude = -7.9811;
            title = "Default Location";
            snippet = "No valid coordinates received";
        }

        LatLng location = new LatLng(latitude, longitude);

        // Add marker with custom styling
        mMap.addMarker(new MarkerOptions()
                .position(location)
                .title(title)
                .snippet(snippet)
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));

        // Move camera with appropriate zoom level
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 15f));

        // Enable zoom controls and other UI settings
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.getUiSettings().setMapToolbarEnabled(true);

        // Set map type to normal (you can change to SATELLITE, HYBRID, TERRAIN)
        mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);

        Log.d("MapsActivity", "Map ready and marker added for: " + title + " at: " + latitude + ", " + longitude);
    }
}