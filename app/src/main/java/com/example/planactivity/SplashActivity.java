package com.example.planactivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class SplashActivity extends AppCompatActivity {

    private static final long LOADING_DELAY = 3000; // 3 secondes pour simuler le chargement
    private ProgressBar progressBar;
    private TextView loadingText;
    private MaterialButton getStartedButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        progressBar = findViewById(R.id.pb_loading);
        loadingText = findViewById(R.id.tv_loading_text);
        getStartedButton = findViewById(R.id.btn_get_started);

        // 1. Démarrer la simulation de chargement
        simulateLoading();

        // 2. Configuration du clic sur le bouton "Get Started"
        getStartedButton.setOnClickListener(v -> {
            // Lancer l'activité principale de l'application
            Intent intent = new Intent(SplashActivity.this, Principale.class);
            startActivity(intent);
            finish(); // Fermer la SplashActivity pour ne pas pouvoir y revenir
        });
    }

    private void simulateLoading() {
        // Le Handler retarde l'exécution du code pour simuler un chargement
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // 1. Cacher le texte de chargement et la barre de progression
                progressBar.setVisibility(View.GONE);
                loadingText.setVisibility(View.GONE);

                // 2. Afficher le bouton "Get Started"
                getStartedButton.setVisibility(View.VISIBLE);
            }
        }, LOADING_DELAY);
    }
}