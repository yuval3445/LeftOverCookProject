package com.example.firstapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RecipeDetailActivity extends AppCompatActivity {

    private String recipeName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        // UI Components
        TextView titleText = findViewById(R.id.recipeNameTitle);
        TextView ingredientsText = findViewById(R.id.recipeIngredientsText);
        TextView instructionsText = findViewById(R.id.recipeInstructionsText);
        RatingBar ratingBar = findViewById(R.id.recipeRatingBar);
        Button btnShareSms = findViewById(R.id.btn_share_sms);
        Button btnFinishMeal = findViewById(R.id.btn_finish_meal); // נוסיף כפתור כזה ב-XML שלך

        // Get the recipe name
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("RECIPE_NAME")) {
            recipeName = intent.getStringExtra("RECIPE_NAME");
            titleText.setText(recipeName);
        }

        fetchRecipeDetails(ingredientsText, instructionsText);

        // Rating Logic
        ratingBar.setOnRatingBarChangeListener((rb, rating, fromUser) ->
                Toast.makeText(this, "You rated: " + rating + " stars", Toast.LENGTH_SHORT).show());

        // SMS Logic
        btnShareSms.setOnClickListener(v -> sendSms());

        Button btnWatchVideo = findViewById(R.id.btn_watch_video);

        btnWatchVideo.setOnClickListener(v -> {
            Intent webIntent = new Intent(RecipeDetailActivity.this, WebActivity.class);
            webIntent.putExtra("RECIPE_NAME", recipeName); // שולחים את השם של המנה
            startActivity(webIntent);
        });

        // Finish Meal Logic (Saving to History)
        btnFinishMeal.setOnClickListener(v -> {
            saveMealToHistory(recipeName);
            finish(); // Close window after saving
        });
    }

    private void fetchRecipeDetails(TextView ingredientsText, TextView instructionsText) {
        DatabaseReference databaseRef = FirebaseDatabase.getInstance().getReference("recipes");
        databaseRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot recipeSnapshot : snapshot.getChildren()) {
                    String currentName = recipeSnapshot.child("name").getValue(String.class);

                    if (currentName != null && currentName.equalsIgnoreCase(recipeName)) {
                        String ingredients = recipeSnapshot.child("ingredients").getValue(String.class);
                        String instructions = recipeSnapshot.child("instructions").getValue(String.class);

                        if (ingredients != null) ingredientsText.setText(ingredients.replace(", ", "\n• "));
                        if (instructions != null) instructionsText.setText(instructions.replace("\\n", "\n"));
                        break;
                    }
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(RecipeDetailActivity.this, "Failed to load details", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveMealToHistory(String recipeName) {
        String todayDate = new SimpleDateFormat("d/M/yyyy", Locale.getDefault()).format(new Date());
        SharedPreferences prefs = getSharedPreferences("LeftOverCookPrefs", MODE_PRIVATE);

        String existingLog = prefs.getString("Log_" + todayDate, "");
        String newLog = existingLog.isEmpty() ? recipeName : existingLog + ", " + recipeName;

        prefs.edit().putString("Log_" + todayDate, newLog).apply();
        Toast.makeText(this, "Meal saved to history!", Toast.LENGTH_SHORT).show();
    }

    private void sendSms() {
        Intent smsIntent = new Intent(Intent.ACTION_SENDTO);
        smsIntent.setData(Uri.parse("smsto:"));
        smsIntent.putExtra("sms_body", "Hey! Check out this great recipe: " + recipeName);
        try {
            startActivity(smsIntent);
        } catch (Exception e) {
            Toast.makeText(this, "Failed to open SMS app.", Toast.LENGTH_SHORT).show();
        }
    }
}