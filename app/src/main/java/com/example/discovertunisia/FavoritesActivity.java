package com.example.discovertunisia;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FavoritesActivity extends AppCompatActivity {

    private FavoritesManager favoritesManager;
    private FavoritesAdapter adapter;
    private final List<DestinationItem> displayedList = new ArrayList<>();

    private RecyclerView rvFavorites;
    private LinearLayout layoutEmpty;
    private TextView tvCount;
    private EditText etSearch;
    private String selectedCategory = "Tout";
    private String currentQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        applySystemBarsInsets();

        favoritesManager = new FavoritesManager(this);

        rvFavorites = findViewById(R.id.rvFavorites);
        layoutEmpty = findViewById(R.id.layoutEmptyFavorites);
        tvCount = findViewById(R.id.tvFavoritesCount);
        etSearch = findViewById(R.id.etSearchFavorites);
        ChipGroup chipGroup = findViewById(R.id.chipGroupCategories);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnExploreDestinations).setOnClickListener(v -> {
            Intent intent = new Intent(FavoritesActivity.this, DestinationsScreen.class);
            startActivity(intent);
        });

        rvFavorites.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FavoritesAdapter(this, displayedList, (item, position) -> {
            favoritesManager.removeFavorite(item.getId());
            filterAndRefresh();

            Snackbar.make(findViewById(R.id.favoritesRoot),
                            item.getName() + " retiré des favoris",
                            Snackbar.LENGTH_LONG)
                    .setAction("Annuler", v -> {
                        favoritesManager.addFavorite(item);
                        filterAndRefresh();
                    })
                    .show();
        });
        rvFavorites.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s.toString().trim().toLowerCase(Locale.ROOT);
                filterAndRefresh();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip chip = findViewById(checkedIds.get(0));
                if (chip != null) {
                    selectedCategory = chip.getText().toString();
                    filterAndRefresh();
                }
            }
        });

        filterAndRefresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (favoritesManager != null) {
            filterAndRefresh();
        }
    }

    private void applySystemBarsInsets() {
        View topBar = findViewById(R.id.favTopBar);
        View listView = findViewById(R.id.rvFavorites);
        final int baseTopPadding = topBar != null ? topBar.getPaddingTop() : 0;
        final int baseBottomPadding = listView != null ? listView.getPaddingBottom() : 0;

        if (topBar != null) {
            ViewCompat.setOnApplyWindowInsetsListener(topBar, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(
                        v.getPaddingLeft(),
                        baseTopPadding + systemBars.top,
                        v.getPaddingRight(),
                        v.getPaddingBottom()
                );
                return insets;
            });
        }

        if (listView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(listView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(
                        v.getPaddingLeft(),
                        v.getPaddingTop(),
                        v.getPaddingRight(),
                        baseBottomPadding + systemBars.bottom
                );
                return insets;
            });
        }
    }

    private void filterAndRefresh() {
        List<DestinationItem> allFavorites = favoritesManager.getFavorites();
        displayedList.clear();

        for (DestinationItem item : allFavorites) {
            boolean matchesCategory = selectedCategory.equals("Tout")
                    || item.getCategory().equalsIgnoreCase(selectedCategory);
            boolean matchesQuery = currentQuery.isEmpty()
                    || item.getName().toLowerCase(Locale.ROOT).contains(currentQuery)
                    || item.getRegion().toLowerCase(Locale.ROOT).contains(currentQuery);

            if (matchesCategory && matchesQuery) {
                displayedList.add(item);
            }
        }

        adapter.notifyDataSetChanged();

        int total = allFavorites.size();
        tvCount.setText(total + (total > 1 ? " destinations sauvegardées" : " destination sauvegardée"));

        if (displayedList.isEmpty()) {
            rvFavorites.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.VISIBLE);
        } else {
            rvFavorites.setVisibility(View.VISIBLE);
            layoutEmpty.setVisibility(View.GONE);
        }
    }
}