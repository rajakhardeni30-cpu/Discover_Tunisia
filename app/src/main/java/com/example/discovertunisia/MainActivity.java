package com.example.discovertunisia;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    ImageButton menuButton;
    View topBar;
    View mainScrollView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.main);
        navigationView = findViewById(R.id.navigationView);
        menuButton = findViewById(R.id.menuButton);
        topBar = findViewById(R.id.topBar);
        mainScrollView = findViewById(R.id.mainScrollView);

        applySystemBarsInsets();

        menuButton.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                showMessage("Accueil");

            } else if (id == R.id.nav_destinations) {
                Intent intent = new Intent(MainActivity.this, DestinationsScreen.class);
                startActivity(intent);

            } else if (id == R.id.nav_categories) {
                Intent intent = new Intent(MainActivity.this, CategoriesScreen.class);
                startActivity(intent);

            } else if (id == R.id.nav_favorites) {
                Intent intent = new Intent(MainActivity.this, FavoritesActivity.class);
                startActivity(intent);

            } else if (id == R.id.nav_profile) {
                Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                startActivity(intent);

            } else if (id == R.id.nav_about) {
                Intent intent = new Intent(MainActivity.this,
                        AboutActivity.class);
                startActivity(intent);
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    private void applySystemBarsInsets() {
        final int baseTopPadding = topBar != null ? topBar.getPaddingTop() : 0;
        final int baseBottomPadding = mainScrollView != null ? mainScrollView.getPaddingBottom() : 0;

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

        if (mainScrollView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainScrollView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(
                        systemBars.left,
                        v.getPaddingTop(),
                        systemBars.right,
                        baseBottomPadding + systemBars.bottom
                );
                return insets;
            });
        }

        if (drawerLayout != null) {
            ViewCompat.requestApplyInsets(drawerLayout);
        }
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}