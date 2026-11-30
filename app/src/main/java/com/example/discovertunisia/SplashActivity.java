package com.example.discovertunisia;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

@SuppressWarnings("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    private ImageView ivFlagTn;
    private TextView tvAppName, tvTagline;
    private ValueAnimator waveAnimator;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ivFlagTn = findViewById(R.id.ivFlagTn);
        tvAppName = findViewById(R.id.tvAppName);
        tvTagline = findViewById(R.id.tvTagline);

        // إعداد بداية حركة العلم قبل النزول
        ivFlagTn.setTranslationY(-350f);
        ivFlagTn.setScaleX(0.85f);
        ivFlagTn.setScaleY(0.85f);
        ivFlagTn.setAlpha(0f);

        ObjectAnimator moveDown = ObjectAnimator.ofFloat(ivFlagTn, "translationY", -350f, 0f);
        moveDown.setDuration(1050);
        moveDown.setInterpolator(new OvershootInterpolator(1.12f));

        ObjectAnimator scaleUpX = ObjectAnimator.ofFloat(ivFlagTn, "scaleX", 0.85f, 1.05f, 1f);
        scaleUpX.setDuration(1050);

        ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(ivFlagTn, "scaleY", 0.85f, 1.05f, 1f);
        scaleUpY.setDuration(1050);

        ObjectAnimator fadeInFlag = ObjectAnimator.ofFloat(ivFlagTn, "alpha", 0f, 1f);
        fadeInFlag.setDuration(550);

        // إظهار اسم التطبيق ثم السطر التعريفي أسفل البطاقة
        ObjectAnimator fadeInTitle = ObjectAnimator.ofFloat(tvAppName, "alpha", 0f, 1f);
        fadeInTitle.setStartDelay(500);
        fadeInTitle.setDuration(700);

        ObjectAnimator fadeInTagline = ObjectAnimator.ofFloat(tvTagline, "alpha", 0f, 1f);
        fadeInTagline.setStartDelay(700);
        fadeInTagline.setDuration(700);

        AnimatorSet startSet = new AnimatorSet();
        startSet.playTogether(moveDown, scaleUpX, scaleUpY, fadeInFlag, fadeInTitle, fadeInTagline);
        startSet.start();

        // بدء حركة التموج والرفرفة بعد استقرار العلم
        handler.postDelayed(this::startFlagWave, 1000);

        // الانتقال إلى شاشة تسجيل الدخول بعد 3.2 ثانية
        handler.postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
            startActivity(intent);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, android.R.anim.fade_in, android.R.anim.fade_out);
            } else {
                @SuppressWarnings("deprecation")
                int enterAnim = android.R.anim.fade_in;
                @SuppressWarnings("deprecation")
                int exitAnim = android.R.anim.fade_out;
                overridePendingTransition(enterAnim, exitAnim);
            }
            finish();
        }, 3200);
    }

    private void startFlagWave() {
        waveAnimator = ValueAnimator.ofFloat(-1f, 1f);
        waveAnimator.setDuration(480);
        waveAnimator.setRepeatMode(ValueAnimator.REVERSE);
        waveAnimator.setRepeatCount(ValueAnimator.INFINITE);
        waveAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        waveAnimator.addUpdateListener(animation -> {
            float v = (float) animation.getAnimatedValue();
            ivFlagTn.setRotation(v * 6.5f);
            ivFlagTn.setTranslationX(v * 7f);
            ivFlagTn.setScaleX(1f + (v * 0.065f));
            ivFlagTn.setScaleY(1f - (v * 0.035f));
        });
        waveAnimator.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        if (waveAnimator != null) {
            waveAnimator.cancel();
        }
    }
}