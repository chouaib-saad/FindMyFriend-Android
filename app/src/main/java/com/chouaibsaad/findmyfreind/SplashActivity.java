package com.chouaibsaad.findmyfreind;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityOptionsCompat;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 2500; // 2.5 seconds

    private FrameLayout logoContainer;
    private ImageView ivLogo;
    private TextView tvAppName;
    private TextView tvTagline;
    private LinearLayout loadingContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Initialize views
        logoContainer = findViewById(R.id.logoContainer);
        ivLogo = findViewById(R.id.ivLogo);
        tvAppName = findViewById(R.id.tvAppName);
        tvTagline = findViewById(R.id.tvTagline);
        loadingContainer = findViewById(R.id.loadingContainer);

        // Set initial states for animation
        logoContainer.setScaleX(0f);
        logoContainer.setScaleY(0f);
        logoContainer.setAlpha(0f);

        tvAppName.setTranslationY(50f);
        tvAppName.setAlpha(0f);

        tvTagline.setTranslationY(30f);
        tvTagline.setAlpha(0f);

        loadingContainer.setAlpha(0f);

        // Start animations
        startAnimations();

        // Navigate to MainActivity after delay
        new Handler(Looper.getMainLooper()).postDelayed(this::navigateToMain, SPLASH_DURATION);
    }

    private void startAnimations() {
        // Logo scale and fade in animation
        ObjectAnimator logoScaleX = ObjectAnimator.ofFloat(logoContainer, View.SCALE_X, 0f, 1f);
        ObjectAnimator logoScaleY = ObjectAnimator.ofFloat(logoContainer, View.SCALE_Y, 0f, 1f);
        ObjectAnimator logoAlpha = ObjectAnimator.ofFloat(logoContainer, View.ALPHA, 0f, 1f);

        AnimatorSet logoAnimator = new AnimatorSet();
        logoAnimator.playTogether(logoScaleX, logoScaleY, logoAlpha);
        logoAnimator.setDuration(600);
        logoAnimator.setInterpolator(new OvershootInterpolator(1.2f));
        logoAnimator.start();

        // Logo pulse animation (subtle)
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            ObjectAnimator pulseX = ObjectAnimator.ofFloat(ivLogo, View.SCALE_X, 1f, 1.1f, 1f);
            ObjectAnimator pulseY = ObjectAnimator.ofFloat(ivLogo, View.SCALE_Y, 1f, 1.1f, 1f);
            AnimatorSet pulseSet = new AnimatorSet();
            pulseSet.playTogether(pulseX, pulseY);
            pulseSet.setDuration(800);
            pulseSet.start();
        }, 500);

        // App name slide up and fade in
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            ObjectAnimator nameTranslate = ObjectAnimator.ofFloat(tvAppName, View.TRANSLATION_Y, 50f, 0f);
            ObjectAnimator nameAlpha = ObjectAnimator.ofFloat(tvAppName, View.ALPHA, 0f, 1f);
            AnimatorSet nameAnimator = new AnimatorSet();
            nameAnimator.playTogether(nameTranslate, nameAlpha);
            nameAnimator.setDuration(500);
            nameAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
            nameAnimator.start();
        }, 400);

        // Tagline slide up and fade in
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            ObjectAnimator taglineTranslate = ObjectAnimator.ofFloat(tvTagline, View.TRANSLATION_Y, 30f, 0f);
            ObjectAnimator taglineAlpha = ObjectAnimator.ofFloat(tvTagline, View.ALPHA, 0f, 1f);
            AnimatorSet taglineAnimator = new AnimatorSet();
            taglineAnimator.playTogether(taglineTranslate, taglineAlpha);
            taglineAnimator.setDuration(500);
            taglineAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
            taglineAnimator.start();
        }, 600);

        // Loading indicator fade in
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            ObjectAnimator loadingAlpha = ObjectAnimator.ofFloat(loadingContainer, View.ALPHA, 0f, 1f);
            loadingAlpha.setDuration(400);
            loadingAlpha.start();
        }, 900);
    }

    private void navigateToMain() {
        // Check if user is logged in
        SessionManager sessionManager = new SessionManager(this);
        Intent intent;

        if (sessionManager.isLoggedIn()) {
            intent = new Intent(SplashActivity.this, MainActivity.class);
        } else {
            intent = new Intent(SplashActivity.this, LoginActivity.class);
        }

        // Add smooth transition
        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(
                this,
                android.R.anim.fade_in,
                android.R.anim.fade_out);

        startActivity(intent, options.toBundle());
        finish();
    }

    @Override
    public void onBackPressed() {
        // Disable back button on splash screen
    }
}
