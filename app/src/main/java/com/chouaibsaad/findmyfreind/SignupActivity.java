package com.chouaibsaad.findmyfreind;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.HashMap;

public class SignupActivity extends AppCompatActivity {

    private TextInputEditText etUsername, etEmail, etPassword, etConfirmPassword;
    private MaterialButton btnSignup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Initialize views
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnSignup = findViewById(R.id.btnSignup);
        View btnBack = findViewById(R.id.btnBack);
        TextView tvSignIn = findViewById(R.id.tvSignIn);

        // Back button
        btnBack.setOnClickListener(v -> finish());

        // Sign in link
        tvSignIn.setOnClickListener(v -> finish());

        // Signup button
        btnSignup.setOnClickListener(v -> attemptSignup());
    }

    private void attemptSignup() {
        String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
        String confirmPassword = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString().trim()
                : "";

        // Validate inputs
        if (username.isEmpty()) {
            etUsername.setError("Username required");
            etUsername.requestFocus();
            return;
        }

        if (username.length() < 3) {
            etUsername.setError("Username must be at least 3 characters");
            etUsername.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Password required");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 4) {
            etPassword.setError("Password must be at least 4 characters");
            etPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return;
        }

        new SignupTask(this, username, password, email).execute();
    }

    @SuppressWarnings("deprecation")
    private static class SignupTask extends AsyncTask<Void, Void, JSONObject> {
        private final WeakReference<SignupActivity> activityRef;
        private final String username;
        private final String password;
        private final String email;
        private AlertDialog progressDialog;

        SignupTask(SignupActivity activity, String username, String password, String email) {
            this.activityRef = new WeakReference<>(activity);
            this.username = username;
            this.password = password;
            this.email = email;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            SignupActivity activity = activityRef.get();
            if (activity == null || activity.isFinishing())
                return;

            View dialogView = LayoutInflater.from(activity)
                    .inflate(R.layout.dialog_progress, null);

            TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
            TextView tvMessage = dialogView.findViewById(R.id.tvDialogMessage);
            tvTitle.setText("Creating Account...");
            tvMessage.setText("Please wait");

            progressDialog = new AlertDialog.Builder(activity)
                    .setView(dialogView)
                    .setCancelable(false)
                    .create();

            if (progressDialog.getWindow() != null) {
                progressDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }
            progressDialog.show();
        }

        @Override
        protected JSONObject doInBackground(Void... voids) {
            JSONParser parser = new JSONParser();
            HashMap<String, String> params = new HashMap<>();
            params.put("username", username);
            params.put("password", password);
            params.put("email", email);

            return parser.makeHttpRequest(Config.URL_Register, "POST", params);
        }

        @Override
        protected void onPostExecute(JSONObject response) {
            SignupActivity activity = activityRef.get();
            if (activity == null || activity.isFinishing()) {
                if (progressDialog != null && progressDialog.isShowing())
                    progressDialog.dismiss();
                return;
            }

            if (progressDialog != null && progressDialog.isShowing())
                progressDialog.dismiss();

            try {
                if (response != null && response.getInt("success") == 1) {
                    Toast.makeText(activity, "Account created successfully! Please sign in.", Toast.LENGTH_LONG).show();
                    activity.finish(); // Go back to login
                } else {
                    String message = response != null ? response.optString("message", "Registration failed")
                            : "Connection error";
                    Toast.makeText(activity, message, Toast.LENGTH_LONG).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(activity, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }
}
