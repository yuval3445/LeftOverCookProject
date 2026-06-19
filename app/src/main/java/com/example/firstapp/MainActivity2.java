package com.example.firstapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity2 extends AppCompatActivity {

    private EditText nameInput;
    private TextView greetingText;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        // Start inline video
        VideoView inlineVideo = findViewById(R.id.inlineVideoView);
        String videoPath = "android.resource://" + getPackageName() + "/" + R.raw.bg_video;
        inlineVideo.setVideoURI(Uri.parse(videoPath));
        inlineVideo.setOnPreparedListener(mp -> {
            mp.setLooping(true);
            inlineVideo.start();
        });

        //  Animations
        ImageView homeImage = findViewById(R.id.homeImage);
        TextView titleText2 = findViewById(R.id.titleText2);
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        homeImage.startAnimation(fadeIn);
        titleText2.startAnimation(fadeIn);

        nameInput = findViewById(R.id.nameInput);
        greetingText = findViewById(R.id.greetingText);
        Button startButton = findViewById(R.id.button1);
        Button btnOpenHistory = findViewById(R.id.btnToggleHistory);

        sharedPreferences = getSharedPreferences("LeftOverCookPrefs", Context.MODE_PRIVATE);
        String savedName = sharedPreferences.getString("UserName", "");

        if (!savedName.isEmpty()) {
            nameInput.setVisibility(View.GONE);
            greetingText.setText("Welcome back, " + savedName + "!");
        }

        startButton.setOnClickListener(v -> {
            if (savedName.isEmpty()) {
                String currentInput = nameInput.getText().toString().trim();
                if (!currentInput.isEmpty()) {
                    sharedPreferences.edit().putString("UserName", currentInput).apply();
                } else {
                    Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            startActivity(new Intent(MainActivity2.this, IngredientsActivity.class));
        });

        // Transition to history tab
        btnOpenHistory.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity2.this, HistoryActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        VideoView inlineVideo = findViewById(R.id.inlineVideoView);
        if (inlineVideo != null && !inlineVideo.isPlaying()) inlineVideo.start();
    }
}