package com.example.firstapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RecipeListActivity extends AppCompatActivity {

    private ArrayList<String> readyList;
    private ArrayList<String> missingList;
    private ArrayAdapter<String> readyAdapter;
    private ArrayAdapter<String> missingAdapter;
    private ArrayList<String> receivedIngredients;

    private final List<String> strictProteinsAndDairy = Arrays.asList(
            "chicken", "beef", "eggs", "cheese", "milk", "tuna"
    );
    private final List<String> herbCategory = Arrays.asList(
            "basil", "rosemary", "mint", "cilantro"
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_list);

        TextView ingredientsUsedText = findViewById(R.id.ingredientsUsedText);
        ListView readyListView = findViewById(R.id.readyListView);
        ListView missingListView = findViewById(R.id.missingListView);
        TextView titleReady = findViewById(R.id.titleReady);
        TextView titleMissing = findViewById(R.id.titleMissing);
        LinearLayout listsContainer = findViewById(R.id.listsContainer);
        LinearLayout emptyStateLayout = findViewById(R.id.emptyStateLayout);
        Button btnBack = findViewById(R.id.btn_back);

        receivedIngredients = getIntent().getStringArrayListExtra("INGREDIENTS_LIST");

        if (receivedIngredients != null && !receivedIngredients.isEmpty()) {
            String joinedIngredients = String.join(", ", receivedIngredients);
            ingredientsUsedText.setText("Using: " + joinedIngredients);
        } else {
            ingredientsUsedText.setText("No specific ingredients selected.");
            receivedIngredients = new ArrayList<>();
        }

        readyList = new ArrayList<>();
        missingList = new ArrayList<>();

        readyAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, readyList);
        missingAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, missingList);

        readyListView.setAdapter(readyAdapter);
        missingListView.setAdapter(missingAdapter);

        DatabaseReference databaseRef = FirebaseDatabase.getInstance().getReference("recipes");

        databaseRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                readyList.clear();
                missingList.clear();

                for (DataSnapshot recipeSnapshot : snapshot.getChildren()) {
                    String recipeName = recipeSnapshot.child("name").getValue(String.class);
                    String recipeIngredients = recipeSnapshot.child("ingredients").getValue(String.class);

                    if (recipeName != null && recipeIngredients != null) {

                        String[] requiredIngredients = recipeIngredients.split(",");
                        List<String> missingIngredients = new ArrayList<>();
                        boolean missingStrictIngredient = false;

                        for (String reqIng : requiredIngredients) {
                            String cleanReqIng = reqIng.trim();
                            String lowerReqIng = cleanReqIng.toLowerCase();
                            boolean userHasThisIngredient = false;

                            for (String userIng : receivedIngredients) {
                                String lowerUserIng = userIng.toLowerCase();

                                if (lowerReqIng.contains(lowerUserIng)) {
                                    userHasThisIngredient = true;
                                    break;
                                }

                                if ((lowerReqIng.contains("herb") || lowerReqIng.contains("herbs")) && herbCategory.contains(lowerUserIng)) {
                                    userHasThisIngredient = true;
                                    break;
                                }

                                if ((lowerReqIng.contains("onion") && lowerUserIng.contains("onion")) ||
                                        (lowerReqIng.contains("tomato") && lowerUserIng.contains("tomato")) ||
                                        (lowerReqIng.contains("potato") && lowerUserIng.contains("potato"))) {
                                    userHasThisIngredient = true;
                                    break;
                                }
                            }

                            if (!userHasThisIngredient) {
                                missingIngredients.add(cleanReqIng);

                                for (String strictItem : strictProteinsAndDairy) {
                                    if (lowerReqIng.contains(strictItem)) {
                                        missingStrictIngredient = true;
                                        break;
                                    }
                                }
                            }
                        }

                        if (!missingStrictIngredient && missingIngredients.size() <= 2) {
                            if (missingIngredients.isEmpty()) {
                                readyList.add(recipeName);
                            } else {
                                String missingStr = String.join(", ", missingIngredients);
                                missingList.add(recipeName + "\n❌ Missing: " + missingStr);
                            }
                        }
                    }
                }

                if (readyList.isEmpty() && missingList.isEmpty()) {
                    listsContainer.setVisibility(View.GONE);
                    emptyStateLayout.setVisibility(View.VISIBLE);
                } else {
                    listsContainer.setVisibility(View.VISIBLE);
                    emptyStateLayout.setVisibility(View.GONE);

                    if (readyList.isEmpty()) {
                        titleReady.setVisibility(View.GONE);
                        readyListView.setVisibility(View.GONE);
                    } else {
                        titleReady.setVisibility(View.VISIBLE);
                        readyListView.setVisibility(View.VISIBLE);
                    }

                    if (missingList.isEmpty()) {
                        titleMissing.setVisibility(View.GONE);
                        missingListView.setVisibility(View.GONE);
                    } else {
                        titleMissing.setVisibility(View.VISIBLE);
                        missingListView.setVisibility(View.VISIBLE);
                    }
                }

                readyAdapter.notifyDataSetChanged();
                missingAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(RecipeListActivity.this, "Failed to load from Firebase", Toast.LENGTH_SHORT).show();
            }
        });

        readyListView.setOnItemClickListener((parent, view, position, id) -> {
            openRecipeDetail(readyList.get(position));
        });

        missingListView.setOnItemClickListener((parent, view, position, id) -> {
            String selectedItemText = missingList.get(position);
            String cleanRecipeName = selectedItemText.split("\n")[0];
            openRecipeDetail(cleanRecipeName);
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void openRecipeDetail(String recipeName) {
        Intent intent = new Intent(RecipeListActivity.this, RecipeDetailActivity.class);
        intent.putExtra("RECIPE_NAME", recipeName);
        startActivity(intent);
    }
}