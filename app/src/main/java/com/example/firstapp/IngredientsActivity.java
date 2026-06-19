package com.example.firstapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import java.util.ArrayList;
import androidx.appcompat.app.AppCompatActivity;

public class IngredientsActivity extends AppCompatActivity {

    private final int[] checkboxIds = {
            R.id.chk_pasta, R.id.chk_rice, R.id.chk_potatoes, R.id.chk_bread, R.id.chk_flour,
            R.id.chk_tomatoes, R.id.chk_onions, R.id.chk_garlic, R.id.chk_peppers, R.id.chk_mushrooms,
            R.id.chk_chicken, R.id.chk_beef, R.id.chk_eggs, R.id.chk_cheese, R.id.chk_milk, R.id.chk_tuna,
            R.id.chk_basil, R.id.chk_rosemary, R.id.chk_mint, R.id.chk_cilantro,
            R.id.chk_couscous, R.id.chk_zucchini, R.id.chk_spinach, R.id.chk_chickpeas
    };

    private final String[] ingredientNames = {
            "Pasta", "Rice", "Potatoes", "Bread", "Flour",
            "Tomatoes", "Onions", "Garlic", "Bell Peppers", "Mushrooms",
            "Chicken", "Beef", "Eggs", "Cheese", "Milk", "Canned Tuna",
            "Basil", "Rosemary", "Mint", "Cilantro",
            "Couscous", "Zucchini", "Spinach", "Chickpeas"
    };

    private final CheckBox[] checkBoxes = new CheckBox[checkboxIds.length];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ingredients);

        for (int i = 0; i < checkboxIds.length; i++) {
            checkBoxes[i] = findViewById(checkboxIds[i]);
        }

        setupAmountInput(findViewById(R.id.chk_chicken), findViewById(R.id.et_chicken_grams));
        setupAmountInput(findViewById(R.id.chk_beef), findViewById(R.id.et_beef_grams));
        setupAmountInput(findViewById(R.id.chk_cheese), findViewById(R.id.et_cheese_grams));
        setupAmountInput(findViewById(R.id.chk_milk), findViewById(R.id.et_milk_ml));
        setupAmountInput(findViewById(R.id.chk_tuna), findViewById(R.id.et_tuna_grams));

        Button btnFindRecipes = findViewById(R.id.btn_find_recipes);
        Animation pulse = AnimationUtils.loadAnimation(this, R.anim.pulse);
        btnFindRecipes.startAnimation(pulse);

        btnFindRecipes.setOnClickListener(v -> {
            ArrayList<String> selectedIngredients = new ArrayList<>();

            for (int i = 0; i < checkBoxes.length; i++) {
                if (checkBoxes[i] != null && checkBoxes[i].isChecked()) {
                    selectedIngredients.add(ingredientNames[i]);
                }
            }

            if (selectedIngredients.isEmpty()) {
                Toast.makeText(IngredientsActivity.this, "Please select at least one ingredient", Toast.LENGTH_SHORT).show();
            } else {
                Intent intent = new Intent(IngredientsActivity.this, RecipeListActivity.class);
                intent.putStringArrayListExtra("INGREDIENTS_LIST", selectedIngredients);
                startActivity(intent);
            }
        });
    }

    private void setupAmountInput(CheckBox checkBox, EditText editText) {
        if (checkBox == null || editText == null) return;

        checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                editText.setVisibility(View.VISIBLE);
            } else {
                editText.setVisibility(View.GONE);
                editText.setText("");
            }
        });
    }
}