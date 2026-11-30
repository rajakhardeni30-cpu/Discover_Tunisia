package com.example.discovertunisia;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;
import java.util.Random;

public class VerifyOtpActivity extends AppCompatActivity {

    public static final String EXTRA_USER_NAME = "extra_user_name";
    public static final String EXTRA_USER_EMAIL = "extra_user_email";
    public static final String EXTRA_GENERATED_OTP = "extra_generated_otp";

    private TextView tvOtpSentInfo, tvResendOtp;
    private TextInputLayout tilOtpCode;
    private TextInputEditText etOtpCode;
    private MaterialButton btnVerifyOtp;

    private String userName;
    private String userEmail;
    private String currentOtp;
    private CountDownTimer resendTimer;
    private boolean canResend = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verify_otp);

        tvOtpSentInfo = findViewById(R.id.tvOtpSentInfo);
        tvResendOtp = findViewById(R.id.tvResendOtp);
        tilOtpCode = findViewById(R.id.tilOtpCode);
        etOtpCode = findViewById(R.id.etOtpCode);
        btnVerifyOtp = findViewById(R.id.btnVerifyOtp);

        userName = getIntent().getStringExtra(EXTRA_USER_NAME);
        userEmail = getIntent().getStringExtra(EXTRA_USER_EMAIL);
        currentOtp = getIntent().getStringExtra(EXTRA_GENERATED_OTP);

        if (!TextUtils.isEmpty(userEmail)) {
            tvOtpSentInfo.setText("Code envoyé à : " + userEmail);
        }

        startResendCountdown();

        btnVerifyOtp.setOnClickListener(v -> verifyCode());

        tvResendOtp.setOnClickListener(v -> {
            if (!canResend) return;
            currentOtp = String.format(Locale.US, "%06d", new Random().nextInt(1000000));
            Toast.makeText(
                    this,
                    "Nouveau code d'activation : " + currentOtp,
                    Toast.LENGTH_LONG
            ).show();
            startResendCountdown();
        });
    }

    private void verifyCode() {
        tilOtpCode.setError(null);
        String enteredCode = etOtpCode.getText() != null ? etOtpCode.getText().toString().trim() : "";

        if (TextUtils.isEmpty(enteredCode) || enteredCode.length() != 6) {
            tilOtpCode.setError("Saisissez les 6 chiffres du code");
            etOtpCode.requestFocus();
            return;
        }

        if (!enteredCode.equals(currentOtp)) {
            tilOtpCode.setError("Code d'activation incorrect");
            etOtpCode.requestFocus();
            return;
        }

        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_AUTH, MODE_PRIVATE);
        prefs.edit()
                .putBoolean(LoginActivity.KEY_LOGGED_IN, true)
                .putString(LoginActivity.KEY_USER_EMAIL, userEmail)
                .putString("user_name", userName)
                .apply();

        Toast.makeText(this, "Compte activé avec succès !", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(VerifyOtpActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void startResendCountdown() {
        canResend = false;
        tvResendOtp.setTextColor(getColor(R.color.tn_muted));

        if (resendTimer != null) {
            resendTimer.cancel();
        }

        resendTimer = new CountDownTimer(60000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long seconds = millisUntilFinished / 1000;
                tvResendOtp.setText("Renvoyer le code (" + seconds + "s)");
            }

            @Override
            public void onFinish() {
                canResend = true;
                tvResendOtp.setTextColor(getColor(R.color.tn_navy));
                tvResendOtp.setText("Renvoyer le code maintenant");
            }
        }.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (resendTimer != null) {
            resendTimer.cancel();
        }
    }
}