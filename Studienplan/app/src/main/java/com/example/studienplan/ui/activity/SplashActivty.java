package com.example.studienplan.ui.activity;
import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Handler;
import com.example.studienplan.R;
import com.example.studienplan.ui.view.WeekView;

/**
 * Splash-Activity der App.
 *
 * <p>Zeigt ein Splash-Screen für eine kurze Zeitspanne an und startet danach automatisch die
 * Haupt-Activity {@link WeekView}.</p>
 *
 * <p>Dauer des Splash-Screens wird durch {@link #SPLASH_DURATION} festgelegt.</p>
 *
 * Erstellt von Nurettin Dursun
 */

public class SplashActivty extends AppCompatActivity {

    private static final int SPLASH_DURATION = 2000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.Theme_Studienplan);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_activty);
        new Handler().postDelayed(() -> {
            Intent mainIntent
             = new Intent(SplashActivty.this, WeekView.class);
            startActivity(mainIntent);
            finish();
        }, SPLASH_DURATION);
    }


}

