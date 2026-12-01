package com.example.discovertunisia;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 3400L;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable navigateRunnable;
    private AnimatorSet flagAnimatorSet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        View flagView = findViewById(R.id.ivFlagTn);
        View sceneView = findViewById(R.id.ivTnBackground);
        View appNameView = findViewById(R.id.tvAppName);
        View taglineView = findViewById(R.id.tvTagline);

        animateOtherViews(sceneView, appNameView, taglineView);

        if (flagView != null) {
            flagView.post(() -> startFlagAnimation(flagView));
        }

        navigateRunnable = () -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            SharedPreferences authPrefs = getSharedPreferences(LoginActivity.PREFS_AUTH, MODE_PRIVATE);
            boolean isLoggedIn = authPrefs.getBoolean(LoginActivity.KEY_LOGGED_IN, false);

            Class<?> targetActivity = isLoggedIn ? MainActivity.class : LoginActivity.class;
            Intent intent = new Intent(SplashActivity.this, targetActivity);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        };
        handler.postDelayed(navigateRunnable, SPLASH_DELAY_MS);
    }

    private void startFlagAnimation(View flagView) {
        if (isFinishing() || isDestroyed() || flagView == null) {
            return;
        }

        float centerX = flagView.getWidth() / 2f;
        float centerY = flagView.getHeight() / 2f;
        flagView.setPivotX(centerX > 0 ? centerX : flagView.getMeasuredWidth() / 2f);
        flagView.setPivotY(centerY > 0 ? centerY : flagView.getMeasuredHeight() / 2f);

        flagView.setTranslationY(0f);
        flagView.setRotation(0f);
        flagView.setScaleX(1f);
        flagView.setScaleY(1f);

        ObjectAnimator jumpUpY = ObjectAnimator.ofFloat(flagView, View.TRANSLATION_Y, 0f, -52f);
        jumpUpY.setDuration(550);
        jumpUpY.setInterpolator(new DecelerateInterpolator(1.3f));

        ObjectAnimator scaleUpX = ObjectAnimator.ofFloat(flagView, View.SCALE_X, 1f, 1.2f);
        scaleUpX.setDuration(550);
        scaleUpX.setInterpolator(new DecelerateInterpolator());

        ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(flagView, View.SCALE_Y, 1f, 1.2f);
        scaleUpY.setDuration(550);
        scaleUpY.setInterpolator(new DecelerateInterpolator());

        ObjectAnimator spin360 = ObjectAnimator.ofFloat(flagView, View.ROTATION, 0f, 360f);
        spin360.setDuration(1050);
        spin360.setInterpolator(new AccelerateDecelerateInterpolator());

        AnimatorSet jumpAndSpinPhase = new AnimatorSet();
        jumpAndSpinPhase.playTogether(jumpUpY, scaleUpX, scaleUpY, spin360);

        ObjectAnimator fallDownY = ObjectAnimator.ofFloat(flagView, View.TRANSLATION_Y, -52f, 0f);
        fallDownY.setDuration(500);
        fallDownY.setInterpolator(new AccelerateInterpolator(1.3f));

        ObjectAnimator scaleBackX = ObjectAnimator.ofFloat(flagView, View.SCALE_X, 1.2f, 1f);
        scaleBackX.setDuration(500);
        scaleBackX.setInterpolator(new OvershootInterpolator(0.9f));

        ObjectAnimator scaleBackY = ObjectAnimator.ofFloat(flagView, View.SCALE_Y, 1.2f, 1f);
        scaleBackY.setDuration(500);
        scaleBackY.setInterpolator(new OvershootInterpolator(0.9f));

        AnimatorSet returnPhase = new AnimatorSet();
        returnPhase.playTogether(fallDownY, scaleBackX, scaleBackY);

        flagAnimatorSet = new AnimatorSet();
        flagAnimatorSet.playSequentially(jumpAndSpinPhase, returnPhase);
        flagAnimatorSet.setStartDelay(250);
        flagAnimatorSet.start();
    }

    private void animateOtherViews(View sceneView, View appNameView, View taglineView) {
        if (sceneView != null) {
            sceneView.setAlpha(0.25f);
            sceneView.setScaleX(0.95f);
            sceneView.setScaleY(0.95f);
            sceneView.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(650)
                    .setInterpolator(new AccelerateDecelerateInterpolator())
                    .start();
        }

        if (appNameView != null) {
            appNameView.setTranslationY(18f);
            appNameView.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(220)
                    .setDuration(600)
                    .setInterpolator(new AccelerateDecelerateInterpolator())
                    .start();
        }

        if (taglineView != null) {
            taglineView.setTranslationY(18f);
            taglineView.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(400)
                    .setDuration(600)
                    .setInterpolator(new AccelerateDecelerateInterpolator())
                    .start();
        }
    }

    @Override
    protected void onDestroy() {
        if (navigateRunnable != null) {
            handler.removeCallbacks(navigateRunnable);
        }
        if (flagAnimatorSet != null) {
            flagAnimatorSet.cancel();
        }
        super.onDestroy();
    }
}