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
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.HashMap;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etUsername, etPassword;
    private MaterialButton btnLogin;
    private MaterialCheckBox cbRememberMe;
    private TextView tvSignUp;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        sessionManager = new SessionManager(this);

        // Check if already logged in
        if (sessionManager.isLoggedIn()) {
            navigateToMain();
            return;
        }

        // Initialize views
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        cbRememberMe = findViewById(R.id.cbRememberMe);
        tvSignUp = findViewById(R.id.tvSignUp);

        // Login button click
        btnLogin.setOnClickListener(v -> attemptLogin());

        // Sign up link click
        tvSignUp.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SignupActivity.class));
        });
    }

    private void attemptLogin() {
        String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        if (username.isEmpty()) {
            etUsername.setError("Username required");
            etUsername.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Password required");
            etPassword.requestFocus();
            return;
        }

        boolean rememberMe = cbRememberMe.isChecked();
        new LoginTask(this, username, password, rememberMe).execute();
    }

    private void navigateToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @SuppressWarnings("deprecation")
    private static class LoginTask extends AsyncTask<Void, Void, JSONObject> {
        private final WeakReference<LoginActivity> activityRef;
        private final String username;
        private final String password;
        private final boolean rememberMe;
        private AlertDialog progressDialog;

        LoginTask(LoginActivity activity, String username, String password, boolean rememberMe) {
            this.activityRef = new WeakReference<>(activity);
            this.username = username;
            this.password = password;
            this.rememberMe = rememberMe;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            LoginActivity activity = activityRef.get();
            if (activity == null || activity.isFinishing())
                return;

            View dialogView = LayoutInflater.from(activity)
                    .inflate(R.layout.dialog_progress, null);

            TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
            TextView tvMessage = dialogView.findViewById(R.id.tvDialogMessage);
            tvTitle.setText("Signing In...");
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

            return parser.makeHttpRequest(Config.URL_Login, "POST", params);
        }

        @Override
        protected void onPostExecute(JSONObject response) {
            LoginActivity activity = activityRef.get();
            if (activity == null || activity.isFinishing()) {
                if (progressDialog != null && progressDialog.isShowing())
                    progressDialog.dismiss();
                return;
            }

            if (progressDialog != null && progressDialog.isShowing())
                progressDialog.dismiss();

            try {
                if (response != null && response.getInt("success") == 1) {
                    // Login successful
                    JSONObject user = response.getJSONObject("user");
                    int userId = user.getInt("id");
                    String userName = user.getString("username");
                    String email = user.optString("email", "");

                    activity.sessionManager.createLoginSession(userId, userName, email, rememberMe);
                    Toast.makeText(activity, "Welcome, " + userName + "!", Toast.LENGTH_SHORT).show();
                    activity.navigateToMain();
                } else {
                    String message = response != null ? response.optString("message", "Login failed")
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
