package com.chouaibsaad.findmyfreind.ui.notifications;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.chouaibsaad.findmyfreind.Config;
import com.chouaibsaad.findmyfreind.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class NotificationsFragment extends Fragment {

    private TextInputEditText edtPseudo;
    private TextInputEditText edtNumero;
    private TextInputEditText edtLongitude;
    private TextInputEditText edtLatitude;
    private MaterialButton btnAddLocation;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_notification, container, false);

        initViews(root);
        setupAddLocationButton();

        return root;
    }

    private void initViews(View root) {
        edtPseudo = root.findViewById(R.id.edtPseudo);
        edtNumero = root.findViewById(R.id.edtNumero);
        edtLongitude = root.findViewById(R.id.edtLongitude);
        edtLatitude = root.findViewById(R.id.edtLatitude);
        btnAddLocation = root.findViewById(R.id.btnAddLocation);
    }

    private void setupAddLocationButton() {
        btnAddLocation.setOnClickListener(v -> {
            String pseudo = edtPseudo.getText() != null ? edtPseudo.getText().toString().trim() : "";
            String numero = edtNumero.getText() != null ? edtNumero.getText().toString().trim() : "";
            String longitude = edtLongitude.getText() != null ? edtLongitude.getText().toString().trim() : "";
            String latitude = edtLatitude.getText() != null ? edtLatitude.getText().toString().trim() : "";

            if (pseudo.isEmpty() || numero.isEmpty() || longitude.isEmpty() || latitude.isEmpty()) {
                Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            new Thread(() -> sendDataToServer(pseudo, numero, longitude, latitude)).start();
        });
    }

    private void sendDataToServer(String pseudo, String numero, String longitude, String latitude) {
        HttpURLConnection connection = null;

        try {
            JSONObject postData = new JSONObject();
            postData.put("pseudo", pseudo);
            postData.put("numero", numero);
            postData.put("longitude", longitude);
            postData.put("latitude", latitude);

            URL url = new URL(Config.URL_Add_Location);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json; utf-8");
            connection.setDoOutput(true);

            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = postData.toString().getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            int responseCode = connection.getResponseCode();

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (responseCode == HttpURLConnection.HTTP_OK) {
                        Toast.makeText(getContext(), "Position added successfully!", Toast.LENGTH_SHORT).show();
                        clearFields();
                    } else {
                        Toast.makeText(getContext(), "Failed to add position (Code: " + responseCode + ")", Toast.LENGTH_LONG).show();
                    }
                });
            }

        } catch (Exception e) {
            if (getActivity() != null) {
                getActivity().runOnUiThread(() ->
                        Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
            }
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private void clearFields() {
        if (edtPseudo != null) edtPseudo.setText("");
        if (edtNumero != null) edtNumero.setText("");
        if (edtLongitude != null) edtLongitude.setText("");
        if (edtLatitude != null) edtLatitude.setText("");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
}