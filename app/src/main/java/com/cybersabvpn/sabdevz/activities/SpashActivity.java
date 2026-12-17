package com.cybersabvpn.sabdevz.activities;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.cybersabvpn.sabdevz.R;

public class SpashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        androidx.core.splashscreen.SplashScreen.installSplashScreen(this);
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);

        int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        boolean isDarkMode = nightModeFlags == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(!isDarkMode);
        controller.setAppearanceLightNavigationBars(!isDarkMode);

        setContentView(R.layout.activity_splash);

        ProgressBar progressBar = findViewById(R.id.splash_progress);
        TextView statusText = findViewById(R.id.splash_status);

        startProgressAnimation(progressBar, statusText);
    }

    private void startProgressAnimation(ProgressBar progressBar, TextView statusText) {
        ValueAnimator animator = ValueAnimator.ofInt(0, 100);
        animator.setDuration(3500);

        animator.addUpdateListener(animation -> {
            int progress = (int) animation.getAnimatedValue();
            progressBar.setProgress(progress);

            // Optional dynamic text updates
            if (progress < 30) {
                statusText.setText("Initializing services...");
            } else if (progress < 70) {
                statusText.setText("Loading servers...");
            } else {
                statusText.setText("Connecting to a better internet...");
            }
        });

        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                navigateToMain();
            }
        });

        animator.start();
    }

    private void navigateToMain() {
        Intent intent = new Intent(SpashActivity.this, OpenVPNClient.class);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
