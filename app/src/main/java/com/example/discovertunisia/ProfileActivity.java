package com.example.discovertunisia;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class ProfileActivity extends AppCompatActivity {

    private static final String PREF_PROFILE = "discover_tunisia_profile";
    private static final String KEY_NAME = "user_name";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_CITY = "user_city";
    private static final String KEY_AVATAR_URI = "avatar_uri";
    private static final String KEY_NOTIFS = "notifications_enabled";

    private SharedPreferences profilePrefs;
    private SharedPreferences authPrefs;
    private UsersAuthManager usersAuthManager;
    private FavoritesManager favoritesManager;

    private ImageView imgAvatar;
    private TextView tvName, tvEmail, tvCity, tvStatFavorites, tvStatVisited, tvStatBadges, tvProgressPercent;
    private LinearProgressIndicator progressDiscovery;
    private SwitchMaterial switchNotifications;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    String savedUri = saveAvatarLocally(uri);
                    String finalUri = !TextUtils.isEmpty(savedUri) ? savedUri : uri.toString();
                    profilePrefs.edit().putString(KEY_AVATAR_URI, finalUri).apply();
                    loadAvatar(finalUri);
                    Snackbar.make(findViewById(R.id.profileRoot),
                            "Photo de profil mise à jour", Snackbar.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        applySystemBarsInsets();

        profilePrefs = getSharedPreferences(PREF_PROFILE, MODE_PRIVATE);
        authPrefs = getSharedPreferences(LoginActivity.PREFS_AUTH, MODE_PRIVATE);
        usersAuthManager = new UsersAuthManager(this);
        favoritesManager = new FavoritesManager(this);

        imgAvatar = findViewById(R.id.imgAvatar);
        tvName = findViewById(R.id.tvProfileName);
        tvEmail = findViewById(R.id.tvProfileEmail);
        tvCity = findViewById(R.id.tvProfileCity);
        tvStatFavorites = findViewById(R.id.tvStatFavorites);
        tvStatVisited = findViewById(R.id.tvStatVisited);
        tvStatBadges = findViewById(R.id.tvStatBadges);
        tvProgressPercent = findViewById(R.id.tvProgressPercent);
        progressDiscovery = findViewById(R.id.progressDiscovery);
        switchNotifications = findViewById(R.id.switchNotifications);

        findViewById(R.id.btnBackProfile).setOnClickListener(v -> finish());
        findViewById(R.id.btnChangeAvatar).setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        imgAvatar.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        findViewById(R.id.btnEditProfile).setOnClickListener(v -> showEditProfileSheet());

        findViewById(R.id.cardStatFavorites).setOnClickListener(v ->
                startActivity(new Intent(ProfileActivity.this, FavoritesActivity.class)));

        findViewById(R.id.btnOpenFavoritesFromProfile).setOnClickListener(v ->
                startActivity(new Intent(ProfileActivity.this, FavoritesActivity.class)));

        boolean notifsEnabled = profilePrefs.getBoolean(KEY_NOTIFS, true);
        switchNotifications.setChecked(notifsEnabled);
        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            profilePrefs.edit().putBoolean(KEY_NOTIFS, isChecked).apply();
            Toast.makeText(this,
                    isChecked ? "Notifications activées" : "Notifications désactivées",
                    Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnLogout).setOnClickListener(v -> confirmLogout());

        refreshProfileData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshProfileData();
    }

    private void refreshProfileData() {
        String authName = authPrefs.getString(LoginActivity.KEY_USER_NAME, null);
        String authEmail = authPrefs.getString(LoginActivity.KEY_USER_EMAIL, null);

        String name = !TextUtils.isEmpty(authName)
                ? authName
                : profilePrefs.getString(KEY_NAME, "Voyageur");
        String email = !TextUtils.isEmpty(authEmail)
                ? authEmail
                : profilePrefs.getString(KEY_EMAIL, "");
        String city = profilePrefs.getString(KEY_CITY, "Gafsa");
        String avatarUri = profilePrefs.getString(KEY_AVATAR_URI, null);

        tvName.setText(name);
        tvEmail.setText(!TextUtils.isEmpty(email) ? email : "Non renseigné");
        tvCity.setText("📍 " + city + ", Tunisie • Explorateur");
        loadAvatar(avatarUri);

        int favCount = favoritesManager.getFavorites().size();
        int visitedCities = 6;
        int totalGovernorates = 24;
        int percent = (visitedCities * 100) / totalGovernorates;

        tvStatFavorites.setText(String.valueOf(favCount));
        tvStatVisited.setText(String.valueOf(visitedCities));
        tvStatBadges.setText(percent + "%");
        tvProgressPercent.setText(visitedCities + " / " + totalGovernorates + " gouvernorats (" + percent + "%)");
        progressDiscovery.setProgress(visitedCities);
    }

    private String saveAvatarLocally(Uri sourceUri) {
        try (InputStream in = getContentResolver().openInputStream(sourceUri)) {
            if (in == null) return null;
            File avatarFile = new File(getFilesDir(), "profile_avatar.jpg");
            try (OutputStream out = new FileOutputStream(avatarFile)) {
                byte[] buffer = new byte[4096];
                int len;
                while ((len = in.read(buffer)) != -1) {
                    out.write(buffer, 0, len);
                }
            }
            return Uri.fromFile(avatarFile).toString();
        } catch (Exception e) {
            return null;
        }
    }

    private void loadAvatar(String uriString) {
        if (!TextUtils.isEmpty(uriString)) {
            try {
                imgAvatar.setImageURI(Uri.parse(uriString));
                return;
            } catch (Exception ignored) {
            }
        }
        imgAvatar.setImageResource(R.drawable.flagtn);
    }

    private void showEditProfileSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheetView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_profile, null);
        dialog.setContentView(sheetView);

        EditText etName = sheetView.findViewById(R.id.etEditName);
        EditText etCity = sheetView.findViewById(R.id.etEditCity);

        etName.setText(tvName.getText().toString());
        etCity.setText(profilePrefs.getString(KEY_CITY, "Gafsa"));

        sheetView.findViewById(R.id.btnSaveProfile).setOnClickListener(v -> {
            String newName = etName.getText().toString().trim();
            String newCity = etCity.getText().toString().trim();

            if (TextUtils.isEmpty(newName)) {
                etName.setError("Veuillez saisir votre nom");
                return;
            }
            if (TextUtils.isEmpty(newCity)) {
                etCity.setError("Veuillez saisir votre ville");
                return;
            }

            String activeEmail = authPrefs.getString(LoginActivity.KEY_USER_EMAIL, "");
            profilePrefs.edit()
                    .putString(KEY_NAME, newName)
                    .putString(KEY_CITY, newCity)
                    .apply();
            authPrefs.edit()
                    .putString(LoginActivity.KEY_USER_NAME, newName)
                    .apply();
            if (!TextUtils.isEmpty(activeEmail)) {
                usersAuthManager.updateUserName(activeEmail, newName);
            }

            refreshProfileData();
            dialog.dismiss();
            Snackbar.make(findViewById(R.id.profileRoot),
                    "Profil mis à jour avec succès", Snackbar.LENGTH_SHORT).show();
        });

        dialog.show();
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Déconnexion")
                .setMessage("Voulez-vous vraiment quitter votre session ?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    authPrefs.edit()
                            .putBoolean(LoginActivity.KEY_LOGGED_IN, false)
                            .apply();
                    Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void applySystemBarsInsets() {
        View topBar = findViewById(R.id.profileTopBar);
        View scrollView = findViewById(R.id.profileScrollView);
        final int baseTopPadding = topBar != null ? topBar.getPaddingTop() : 0;
        final int baseBottomPadding = scrollView != null ? scrollView.getPaddingBottom() : 0;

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

        if (scrollView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(scrollView, (v, insets) -> {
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
    }
}