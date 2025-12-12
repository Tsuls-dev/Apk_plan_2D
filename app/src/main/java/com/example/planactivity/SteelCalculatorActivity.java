package com.example.planactivity;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.widget.Toolbar;

import androidx.appcompat.app.AppCompatActivity;

public class SteelCalculatorActivity extends AppCompatActivity {

    private EditText etLength, etQuantity, etSpan;
    private Spinner spinnerBarDiameter;
    private Button btnCalculate;
    private ImageView steel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_steel_calculator);

        // Configuration de la barre d'action
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Steel Calculator");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etLength = findViewById(R.id.etLength);
        etQuantity = findViewById(R.id.etQuantity);
        etSpan = findViewById(R.id.etSpan);
        spinnerBarDiameter = findViewById(R.id.spinnerBarDiameter);
        btnCalculate = findViewById(R.id.btnCalculate);


        btnCalculate.setOnClickListener(v -> calculateSteel());
        Toolbar toolbar = findViewById(R.id.toolbar);
        // Utiliser cette toolbar comme ActionBar de l'activité
        setSupportActionBar(toolbar);

        // Configuration du bouton de navigation (Home - à gauche)
        toolbar.setNavigationIcon(R.drawable.ic_action_home);
        toolbar.setNavigationOnClickListener(v -> {
            // Ferme cette activité pour revenir à l'activité principale
            finish();
        });

        // Optionnel : Définir un titre
        getSupportActionBar().setTitle("Steel Calculator");
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        // Charge le menu_toolbar_plan.xml (si vous voulez les mêmes actions)
        // NOTE: Vous pourriez vouloir créer un menu spécifique pour cette activité.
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

    private void calculateSteel() {
        // Logique de calcul simple pour l'exemple
        try {
            double length = Double.parseDouble(etLength.getText().toString());
            int quantity = Integer.parseInt(etQuantity.getText().toString());

            // Diamètre de la barre sélectionnée (simulée pour l'exemple)
            // En réalité, vous liriez la valeur du Spinner
            String selectedDiameter = spinnerBarDiameter.getSelectedItem().toString();
            double diameterMM = 10; // Valeur par défaut pour le calcul

            if (selectedDiameter.contains("12mm")) {
                diameterMM = 12;
            } else if (selectedDiameter.contains("16mm")) {
                diameterMM = 16;
            }

            // Calcul du poids de l'acier (Poids = (D² / 162) * Longueur totale)
            // 162 est une constante pour obtenir le poids en kg/m pour l'acier standard
            double totalLength = length * quantity;
            double weightKG = (diameterMM * diameterMM / 162.2) * totalLength;

            String result = String.format("Poids estimé: %.2f kg pour %d barres de %.0fmm.", weightKG, quantity, diameterMM);
            Toast.makeText(this, result, Toast.LENGTH_LONG).show();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Veuillez entrer des valeurs numériques valides.", Toast.LENGTH_SHORT).show();
        }
    }
}