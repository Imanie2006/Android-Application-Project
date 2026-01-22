package com.example.u_taste;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.SoundEffectConstants;
import android.view.View;

public abstract class BaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enable back arrow if the screen has one
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    public void finish() {
        super.finish();
        // Smooth fade-out when closing a screen
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }

    @Override
    public void startActivity(android.content.Intent intent) {
        super.startActivity(intent);
        // Smooth fade-in when opening a screen
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // UNIVERSAL FEEDBACK: haptic + sound
    public void feedback(View v) {
        if (v == null) return;

        v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        v.playSoundEffect(SoundEffectConstants.CLICK);
    }
}
