package com.example.discovertunisia;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.CommonStatusCodes;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class LoginActivity extends AppCompatActivity {

    public static final String PREFS_AUTH = "DiscoverTunisiaAuthPrefs";
    public static final String KEY_LOGGED_IN = "is_logged_in";
    public static final String KEY_USER_EMAIL = "user_email";
    public static final String KEY_USER_NAME = "user_name";

    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin, btnGoogleSignIn;
    private TextView tvGoToRegister;

    private UsersAuthManager usersAuthManager;
    private GoogleSignInClient googleSignInClient;
    private ActivityResultLauncher<Intent> googleSignInLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        usersAuthManager = new UsersAuthManager(this);

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoogleSignIn = findViewById(R.id.btnGoogleSignIn);
        tvGoToRegister = findViewById(R.id.tvGoToRegister);

        setupGoogleSignIn();

        btnLogin.setOnClickListener(v -> attemptEmailLogin());
        btnGoogleSignIn.setOnClickListener(v -> startGoogleSignIn());
        tvGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void setupGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestProfile()
                .build();

        googleSignInClient = GoogleSignIn.getClient(this, gso);

        googleSignInLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                    handleGoogleSignInResult(task);
                }
        );
    }

    private void startGoogleSignIn() {
        if (googleSignInClient == null || googleSignInLauncher == null) {
            Toast.makeText(this, "Service Google indisponible", Toast.LENGTH_SHORT).show();
            return;
        }
        googleSignInClient.signOut().addOnCompleteListener(this, task -> {
            Intent signInIntent = googleSignInClient.getSignInIntent();
            googleSignInLauncher.launch(signInIntent);
        });
    }

    private void handleGoogleSignInResult(Task<GoogleSignInAccount> completedTask) {
        try {
            GoogleSignInAccount account = completedTask.getResult(ApiException.class);
            if (account == null || TextUtils.isEmpty(account.getEmail())) {
                Toast.makeText(this, "Impossible de récupérer le compte Google", Toast.LENGTH_SHORT).show();
                return;
            }

            String email = account.getEmail().trim().toLowerCase(Locale.ROOT);
            UsersAuthManager.RegisteredUser existing = usersAuthManager.findUserByEmail(email);

            String displayName = account.getDisplayName();
            if (TextUtils.isEmpty(displayName)) {
                displayName = (existing != null && !TextUtils.isEmpty(existing.name))
                        ? existing.name
                        : UsersAuthManager.deriveNameFromEmail(email);
            }

            // الحفاظ على كلمة المرور المشفرة إن كان الحساب مسجلاً مسبقاً بكلمة مرور
            if (existing == null) {
                usersAuthManager.registerOrUpdateUser(displayName, email, null);
            } else if (!TextUtils.isEmpty(displayName) && !displayName.equals(existing.name)) {
                existing.name = displayName;
                usersAuthManager.registerOrUpdateUser(displayName, email, null);
            }

            saveSessionAndOpenMain(displayName, email);
        } catch (ApiException e) {
            int code = e.getStatusCode();
            String message;
            if (code == CommonStatusCodes.DEVELOPER_ERROR) {
                message = "Erreur de configuration Google (code 10) : vérifiez SHA-1 et le nom du package.";
            } else if (code == CommonStatusCodes.CANCELED) {
                message = "Connexion Google annulée.";
            } else {
                message = "Connexion Google échouée (code : " + code + ")";
            }
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        }
    }

    private void attemptEmailLogin() {
        tilEmail.setError(null);
        tilPassword.setError(null);

        String email = etEmail.getText() != null ? etEmail.getText().toString().trim().toLowerCase(Locale.ROOT) : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

        if (TextUtils.isEmpty(email)) {
            tilEmail.setError("Veuillez saisir votre adresse email");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Adresse email invalide");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password) || password.length() < 6) {
            tilPassword.setError("Le mot de passe doit contenir au moins 6 caractères");
            etPassword.requestFocus();
            return;
        }

        if (!usersAuthManager.isEmailRegistered(email)) {
            tilEmail.setError("Ce compte n'est pas enregistré. Créez un compte d'abord.");
            etEmail.requestFocus();
            return;
        }

        UsersAuthManager.RegisteredUser authenticatedUser = usersAuthManager.authenticate(email, password);
        if (authenticatedUser == null) {
            tilPassword.setError("Mot de passe incorrect");
            etPassword.requestFocus();
            return;
        }

        String resolvedName = !TextUtils.isEmpty(authenticatedUser.name)
                ? authenticatedUser.name
                : UsersAuthManager.deriveNameFromEmail(email);

        saveSessionAndOpenMain(resolvedName, email);
    }

    private void saveSessionAndOpenMain(String name, String email) {
        SharedPreferences prefs = getSharedPreferences(PREFS_AUTH, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putString(KEY_USER_EMAIL, email);

        if (!TextUtils.isEmpty(name)) {
            editor.putString(KEY_USER_NAME, name);
        }
        editor.apply();

        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}