package com.example.planactivity;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.widget.Toolbar;

import androidx.appcompat.app.AppCompatActivity;

public class BricksCalculatorActivity extends AppCompatActivity {

    private EditText etLength, etWidth, etHeight;
    private Button btnCalculate;
    // La Spinner (pour Wall Thickness) serait récupérée ici si nécessaire

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Assurez-vous que le nom du fichier layout est correct
        setContentView(R.layout.activity_bricks_calculator);

        // Configuration de la barre d'action pour le bouton retour (flèche)
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Bricks Calculator");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etLength = findViewById(R.id.etLength);
        etWidth = findViewById(R.id.etWidth);
        etHeight = findViewById(R.id.etHeight);
        btnCalculate = findViewById(R.id.btnCalculate);

        btnCalculate.setOnClickListener(v -> calculateBricks());
        // 1. Trouver et configurer la Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        // Utiliser cette toolbar comme ActionBar de l'activité
        setSupportActionBar(toolbar);

        // Optionnel : Définir un titre pour la barre
        getSupportActionBar().setTitle("Brick Calculator");

        // 2. Implémenter le gestionnaire de clic pour le bouton de navigation (Home à gauche)
        toolbar.setNavigationIcon(R.drawable.ic_action_home); // Utiliser votre icône Home
        toolbar.setNavigationOnClickListener(v -> {
            // Logique pour le bouton Home (à gauche)
            finish();
            // Ici, vous ajouteriez la logique de navigation (ex: finish() ou Intent vers MainActivity)
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        // Gère l'action du bouton retour (flèche) dans la barre d'action
        onBackPressed();
        return true;
    }

    private void calculateBricks() {
        // Logique de calcul simple pour l'exemple
        try {
            double length = Double.parseDouble(etLength.getText().toString());
            double width = Double.parseDouble(etWidth.getText().toString());
            double height = Double.parseDouble(etHeight.getText().toString());

            // Exemple de calcul (Volume du mur)
            double volume = length * width * height;

            Toast.makeText(this, "Calcul du volume : " + String.format("%.2f", volume) + " pieds cubes.", Toast.LENGTH_LONG).show();
            // Ici, vous ajouteriez la logique réelle de calcul de briques basée sur l'épaisseur du mur.

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Veuillez entrer des valeurs numériques valides.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        // Charge le menu_toolbar_plan.xml pour les éléments de droite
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
}