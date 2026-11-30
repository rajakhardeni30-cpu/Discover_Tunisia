package com.example.discovertunisia;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;
import java.util.Random;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilFullName, tilRegEmail, tilRegPassword, tilConfirmPassword;
    private TextInputEditText etFullName, etRegEmail, etRegPassword, etConfirmPassword;
    private MaterialButton btnRegister;
    private TextView tvBackToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        tilFullName = findViewById(R.id.tilFullName);
        tilRegEmail = findViewById(R.id.tilRegEmail);
        tilRegPassword = findViewById(R.id.tilRegPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);

        etFullName = findViewById(R.id.etFullName);
        etRegEmail = findViewById(R.id.etRegEmail);
        etRegPassword = findViewById(R.id.etRegPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnRegister = findViewById(R.id.btnRegister);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        btnRegister.setOnClickListener(v -> validateAndSendCode());
        tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void validateAndSendCode() {
        tilFullName.setError(null);
        tilRegEmail.setError(null);
        tilRegPassword.setError(null);
        tilConfirmPassword.setError(null);

        String name = etFullName.getText() != null ? etFullName.getText().toString().trim() : "";
        String email = etRegEmail.getText() != null ? etRegEmail.getText().toString().trim() : "";
        String password = etRegPassword.getText() != null ? etRegPassword.getText().toString() : "";
        String confirm = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString() : "";

        if (TextUtils.isEmpty(name)) {
            tilFullName.setError("Veuillez saisir votre nom complet");
            etFullName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilRegEmail.setError("Veuillez saisir une adresse email valide");
            etRegEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password) || password.length() < 6) {
            tilRegPassword.setError("Le mot de passe doit contenir au moins 6 caractères");
            etRegPassword.requestFocus();
            return;
        }

        if (!password.equals(confirm)) {
            tilConfirmPassword.setError("Les mots de passe ne correspondent pas");
            etConfirmPassword.requestFocus();
            return;
        }

        // توليد كود تفعيل من 6 أرقام
        String otpCode = String.format(Locale.US, "%06d", new Random().nextInt(1000000));

        // تنبيه اختباري يوضح الكود المولد حتى يتم ربط خدمة الإرسال الفعلية عبر Gmail/Backend
        Toast.makeText(
                this,
                "Code d'activation généré : " + otpCode,
                Toast.LENGTH_LONG
        ).show();

        Intent intent = new Intent(RegisterActivity.this, VerifyOtpActivity.class);
        intent.putExtra(VerifyOtpActivity.EXTRA_USER_NAME, name);
        intent.putExtra(VerifyOtpActivity.EXTRA_USER_EMAIL, email);
        intent.putExtra(VerifyOtpActivity.EXTRA_GENERATED_OTP, otpCode);
        startActivity(intent);
    }
}