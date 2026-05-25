package com.example.homefinder;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private final List<Property> properties = new ArrayList<>();
    private final List<Property> filteredProperties = new ArrayList<>();
    private LinearLayout propertyContainer;
    private EditText searchInput;
    private Spinner typeSpinner;
    private CheckBox favoritesOnlyBox;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        seedProperties();
        buildLayout();
        applyFilters();
    }

    private void seedProperties() {
        properties.add(new Property("Modern Apartment", "Tirana, Albania", 750, 2, "Apartment"));
        properties.add(new Property("Family House", "Berat, Albania", 1200, 4, "House"));
        properties.add(new Property("City Studio", "Tirana Center", 500, 1, "Studio"));
        properties.add(new Property("Student Flat", "Near University Area", 430, 1, "Apartment"));
        properties.add(new Property("Villa with Garden", "Berat", 1800, 5, "House"));
    }

    private void buildLayout() {
        ScrollView scrollView = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 32, 32, 32);
        root.setBackgroundColor(Color.rgb(243, 244, 246));
        scrollView.addView(root);

        TextView title = new TextView(this);
        title.setText("HomeFinder");
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.rgb(37, 99, 235));
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Find apartments, houses, and studios.");
        subtitle.setTextSize(15);
        subtitle.setTextColor(Color.DKGRAY);
        subtitle.setPadding(0, 4, 0, 24);
        root.addView(subtitle);

        searchInput = new EditText(this);
        searchInput.setHint("Search by title or location");
        searchInput.setSingleLine(true);
        searchInput.setPadding(20, 16, 20, 16);
        root.addView(searchInput);

        typeSpinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"All", "Apartment", "House", "Studio"}
        );
        typeSpinner.setAdapter(adapter);
        root.addView(typeSpinner);

        favoritesOnlyBox = new CheckBox(this);
        favoritesOnlyBox.setText("Show favorites only");
        root.addView(favoritesOnlyBox);

        propertyContainer = new LinearLayout(this);
        propertyContainer.setOrientation(LinearLayout.VERTICAL);
        propertyContainer.setPadding(0, 20, 0, 0);
        root.addView(propertyContainer);

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        typeSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                applyFilters();
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        favoritesOnlyBox.setOnCheckedChangeListener((buttonView, isChecked) -> applyFilters());
        setContentView(scrollView);
    }

    private void applyFilters() {
        String query = searchInput.getText().toString().toLowerCase(Locale.ROOT).trim();
        String selectedType = typeSpinner.getSelectedItem().toString();

        filteredProperties.clear();

        for (Property property : properties) {
            boolean matchesSearch = property.getTitle().toLowerCase(Locale.ROOT).contains(query)
                    || property.getLocation().toLowerCase(Locale.ROOT).contains(query);

            boolean matchesType = selectedType.equals("All") || property.getType().equals(selectedType);
            boolean matchesFavorite = !favoritesOnlyBox.isChecked() || property.isFavorite();

            if (matchesSearch && matchesType && matchesFavorite) {
                filteredProperties.add(property);
            }
        }

        renderProperties();
    }

    private void renderProperties() {
        propertyContainer.removeAllViews();

        if (filteredProperties.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No properties found.");
            empty.setGravity(Gravity.CENTER);
            empty.setTextSize(16);
            propertyContainer.addView(empty);
            return;
        }

        for (Property property : filteredProperties) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(24, 24, 24, 24);
            card.setBackgroundColor(Color.WHITE);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 20);
            card.setLayoutParams(params);

            TextView title = new TextView(this);
            title.setText(property.getTitle());
            title.setTextSize(20);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            title.setTextColor(Color.BLACK);

            TextView details = new TextView(this);
            details.setText(property.getLocation() + " • " + property.getBedrooms()
                    + " bedrooms • €" + property.getPrice() + "/month");
            details.setTextSize(15);
            details.setPadding(0, 6, 0, 12);

            Button favoriteButton = new Button(this);
            favoriteButton.setText(property.isFavorite() ? "Remove Favorite" : "Add Favorite");
            favoriteButton.setOnClickListener(v -> {
                property.toggleFavorite();
                applyFilters();
            });

            card.addView(title);
            card.addView(details);
            card.addView(favoriteButton);
            propertyContainer.addView(card);
        }
    }
}
