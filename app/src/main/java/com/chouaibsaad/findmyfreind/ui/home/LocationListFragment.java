package com.chouaibsaad.findmyfreind.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.chouaibsaad.findmyfreind.R;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class LocationListFragment extends Fragment {

    private ListView listView;
    private MaterialButton btnDownload;
    private ArrayList<String> locationList;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_location_list, container, false);

        listView = root.findViewById(R.id.listViewLocations);
        btnDownload = root.findViewById(R.id.btnDownload);

        setupLocationList();
        setupDownloadButton();

        return root;
    }

    private void setupLocationList() {
        locationList = new ArrayList<>();
        locationList.add("Location 1: 40.7128, -74.0060 (New York)");
        locationList.add("Location 2: 34.0522, -118.2437 (Los Angeles)");
        locationList.add("Location 3: 41.8781, -87.6298 (Chicago)");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, locationList);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            String selectedLocation = locationList.get(position);
            Toast.makeText(getContext(), "Selected: " + selectedLocation, Toast.LENGTH_SHORT).show();
        });
    }

    private void setupDownloadButton() {
        btnDownload.setOnClickListener(v ->
            Toast.makeText(getContext(), "Downloading location data...", Toast.LENGTH_SHORT).show()
        );
    }
}
