package com.example.planactivity;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class PaintCalculatorActivity extends AppCompatActivity {

    private EditText etLength, etHeight, etCoats;
    private Button btnCalculate;

    // Rendement standard d'une peinture (par exemple, 10 mètres carrés par litre)
    private static final double COVERAGE_RATE = 10.0; // m² par litre

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_paint_calculator);

        // Configuration de la barre d'action
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Paint Calculator");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etLength = findViewById(R.id.etLength);
        etHeight = findViewById(R.id.etHeight);
        etCoats = findViewById(R.id.etCoats);
        btnCalculate = findViewById(R.id.btnCalculate);

        btnCalculate.setOnClickListener(v -> calculatePaint());

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // 2. Configuration du bouton de navigation (Home - à gauche)
        toolbar.setNavigationIcon(R.drawable.ic_action_home);
        toolbar.setNavigationOnClickListener(v -> {
            // Ferme cette activité pour revenir à l'activité principale
            finish();
        });

        getSupportActionBar().setTitle("Paint Calculator");
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    // 3. Implémenter le menu pour les éléments de droite (Save et Load)
    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        // Charge le menu_toolbar_plan.xml ou un menu spécifique
        getMenuInflater().inflate(R.menu.menu_toolbar_plan, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_save) {
            Toast.makeText(this, "Save Cliqued", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_delete) {
            Toast.makeText(this, "Remove Cliqued", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void calculatePaint() {
        try {
            double length = Double.parseDouble(etLength.getText().toString());
            double height = Double.parseDouble(etHeight.getText().toString());
            int coats = Integer.parseInt(etCoats.getText().toString());

            if (coats <= 0) {
                Toast.makeText(this, "Le nombre de couches doit être au moins 1.", Toast.LENGTH_SHORT).show();
                return;
            }

            // 1. Calculer la surface totale
            double totalArea = length * height;

            // 2. Calculer le total de peinture requis (en litres)
            // Volume total = (Surface totale * Nombre de couches) / Rendement
            double paintVolumeLiters = (totalArea * coats) / COVERAGE_RATE;

            String result = String.format("Surface à peindre : %.2f m².\nNécessite %.2f litres de peinture.", totalArea, paintVolumeLiters);
            Toast.makeText(this, result, Toast.LENGTH_LONG).show();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Veuillez entrer des valeurs numériques valides.", Toast.LENGTH_SHORT).show();
        }
    }
}