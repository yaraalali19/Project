package com.example.project;
import android.content.Intent;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView ivLogo    = findViewById(R.id.iv_splash_logo);
        ivLogo.setImageResource(R.drawable.ic_splash_logo);
        TextView  tvApp     = findViewById(R.id.tv_splash_app_name);
        TextView  tvTagline = findViewById(R.id.tv_splash_tagline);
        Button    btnStart  = findViewById(R.id.btn_get_started);

        Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
        ivLogo.startAnimation(fadeIn);
        tvApp.startAnimation(fadeIn);
        tvTagline.startAnimation(fadeIn);

        btnStart.setOnClickListener(v -> goToDashboard());
    }

    private void goToDashboard() {
        Intent intent = new Intent(SplashActivity.this, DashboardActivity.class);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
