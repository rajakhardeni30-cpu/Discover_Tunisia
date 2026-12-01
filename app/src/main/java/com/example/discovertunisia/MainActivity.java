package com.example.discovertunisia;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    ImageButton menuButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.main);
        navigationView = findViewById(R.id.navigationView);
        menuButton = findViewById(R.id.menuButton);

        // Open navigation drawer
        menuButton.setOnClickListener(v -> {
            drawerLayout.openDrawer(GravityCompat.START);
        });


        navigationView.setNavigationItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_home) {
                showMessage("Accueil");

            } else if (id == R.id.nav_destinations) {
                Intent intent = new Intent(MainActivity.this,
                        DestinationsScreen.class);
                startActivity(intent);

            } else if (id == R.id.nav_categories) {
                Intent intent = new Intent(MainActivity.this,
                        CategoriesScreen.class);
                startActivity(intent);

            } else if (id == R.id.nav_favorites) {
                showMessage("Mes favoris");

            } else if (id == R.id.nav_profile) {
                showMessage("Mon profil");

            } else if (id == R.id.nav_about) {
                Intent intent = new Intent(MainActivity.this,
                        AboutActivity.class);
                startActivity(intent);
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}