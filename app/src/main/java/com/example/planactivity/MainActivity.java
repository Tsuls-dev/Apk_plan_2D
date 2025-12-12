package com.example.planactivity;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.reflect.Type;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private PanelPlanView panelPlan;

    private TextView nbrChambr ,nbrPorte,txtNbFenetres,txtNbWC,txtNbSDB;
    // Ajout des boutons de Copier/Coller
    private Button btnModifier, btnSupprimer, btnExporter, btnCharger, btnGenerer, btnCopier, btnColler;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Initialisation des Vues
        panelPlan = findViewById(R.id.panelPlan);
        nbrChambr = findViewById(R.id.txtNbChambres);
        nbrPorte = findViewById(R.id.txtNbPortes);
        txtNbFenetres = findViewById(R.id.txtNbFenetres);
        txtNbWC = findViewById(R.id.txtNbWC);
        txtNbSDB = findViewById(R.id.txtNbSDB);

        // Initialisation des boutons existants
        btnGenerer = findViewById(R.id.btnGenerer);
        btnModifier = findViewById(R.id.btnModifier);
        btnSupprimer = findViewById(R.id.btnSupprimer);
        btnExporter = findViewById(R.id.btnExporter);
        btnCharger = findViewById(R.id.btnCharger);

        // Initialisation des NOUVEAUX boutons Copier/Coller (Assurez-vous que ces IDs existent dans votre activity_main.xml)
        btnCopier = findViewById(R.id.btnCopier);
        btnColler = findViewById(R.id.btnColler);

        ImageButton btnHome = findViewById(R.id.btnHome);

        // 2. Définir l'action pour le bouton Home
        btnHome.setOnClickListener(v -> {
            // Ferme cette activité pour revenir à l'activité principale
            finish();
        });


        // 3. Logique de Génération du plan
        btnGenerer.setOnClickListener(v -> {
            try {
                // Lecture et conversion des valeurs au moment du clic
                int nbrCham = Integer.parseInt(nbrChambr.getText().toString().trim());
                int nbrPort = Integer.parseInt(nbrPorte.getText().toString().trim());
                int fenetr = Integer.parseInt(txtNbFenetres.getText().toString().trim());
                int nbrWC = Integer.parseInt(txtNbWC.getText().toString().trim());
                int nbrSdb = Integer.parseInt(txtNbSDB.getText().toString().trim());

                panelPlan.genererPlan(nbrCham, nbrPort, fenetr, nbrWC, nbrSdb);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "⚠️ Erreur: Veuillez entrer des nombres valides (0 ou plus) pour tous les éléments.", Toast.LENGTH_LONG).show();
            }
        });

        // 4. Logique des autres boutons (Modification, Suppression, Export/Charge)
        btnModifier.setOnClickListener(v -> modifierElement());
        btnSupprimer.setOnClickListener(v -> supprimerElement());
        btnExporter.setOnClickListener(this::exporterPlan);
        btnCharger.setOnClickListener(this::chargerPlan);

        // 5. Logique des NOUVEAUX boutons Copier/Coller
        btnCopier.setOnClickListener(v -> {
            if (panelPlan.copySelectedElement()) {
                Toast.makeText(this, "✂️ Élément copié.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Sélectionnez un élément à copier.", Toast.LENGTH_SHORT).show();
            }
        });

        btnColler.setOnClickListener(v -> {
            if (panelPlan.pasteCopiedElement()) {
                Toast.makeText(this, "📋 Élément collé (décalé).", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Rien à coller. Copiez un élément d'abord.", Toast.LENGTH_SHORT).show();
            }
        });


        // 6. Logique de chargement initial (IA ou local)
        Intent intent = getIntent();
        String iaPlanJson = intent.getStringExtra("PLAN_JSON");

        if (iaPlanJson != null) {
            // C'est un plan de l'IA, on le charge directement
            try {
                Gson gson = new Gson();
                Type listType = new TypeToken<List<Element>>(){}.getType();
                List<Element> loadedElements = gson.fromJson(iaPlanJson, listType);

                if (loadedElements != null) {
                    panelPlan.setElements(loadedElements);
                    Toast.makeText(this, "Plan IA chargé et prêt à être modifié.", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "Plan IA invalide.", Toast.LENGTH_SHORT).show();
                    // Utilisation de null pour la View pour charger par défaut
                    chargerPlan(null);
                }
            } catch (Exception e) {
                Toast.makeText(this, "Erreur de format du plan IA.", Toast.LENGTH_LONG).show();
                // Utilisation de null pour la View pour charger par défaut
                chargerPlan(null);
            }
        } else {
            // Aucun plan IA, on charge le dernier plan sauvegardé
            // Utilisation de null pour la View pour charger par défaut
            chargerPlan(null);
        }
    }

    // --- Méthodes pour encapsuler la logique de chaque bouton ---

    /**
     * Affiche une boîte de dialogue pour modifier le nom, la largeur et la hauteur (ou le rayon) de l'élément sélectionné.
     */
    private void modifierElement() {
        final Element selectedElement = panelPlan.getSelectedElement();

        if (selectedElement == null) {
            Toast.makeText(this, "Veuillez sélectionner un élément à modifier.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Création du layout pour la boîte de dialogue
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 50, 50, 50);

        // Champ 1: Nom
        final EditText inputNom = new EditText(this);
        inputNom.setHint("Nom de l'élément");
        inputNom.setText(selectedElement.getNom());
        layout.addView(inputNom);

        // Champ 2: Largeur / Rayon
        final EditText inputLargeur = new EditText(this);
        inputLargeur.setInputType(InputType.TYPE_CLASS_NUMBER);
        inputLargeur.setHint("Largeur (px)");
        inputLargeur.setText(String.valueOf(selectedElement.getLargeur()));
        layout.addView(inputLargeur);

        // Champ 3: Hauteur
        final EditText inputHauteur = new EditText(this);
        inputHauteur.setInputType(InputType.TYPE_CLASS_NUMBER);
        inputHauteur.setHint("Hauteur (px)");
        inputHauteur.setText(String.valueOf(selectedElement.getHauteur()));
        layout.addView(inputHauteur);

        // Si c'est un cercle, on affiche seulement le rayon (dans le champ Largeur)
        if (selectedElement.getType() != null && selectedElement.getType().contains("Circulaire")) {
            inputLargeur.setHint("Rayon (px)");
            inputLargeur.setText(String.valueOf(selectedElement.getRayon()));
            layout.removeView(inputHauteur); // Cache la hauteur pour le cercle
        }


        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Modifier : " + selectedElement.getNom())
                .setView(layout)
                .setPositiveButton("Appliquer", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        try {
                            // Mise à jour du nom
                            selectedElement.setNom(inputNom.getText().toString());

                            // Mise à jour des dimensions
                            int nouvelleLargeur = Integer.parseInt(inputLargeur.getText().toString().trim());
                            selectedElement.setLargeur(nouvelleLargeur); // Le setter gère le rayon si c'est un cercle

                            if (selectedElement.getType() != null && !selectedElement.getType().contains("Circulaire")) {
                                int nouvelleHauteur = Integer.parseInt(inputHauteur.getText().toString().trim());
                                selectedElement.setHauteur(nouvelleHauteur);
                            }

                            panelPlan.invalidate(); // Redessine le plan avec les nouvelles valeurs
                            Toast.makeText(MainActivity.this, selectedElement.getNom() + " modifié.", Toast.LENGTH_SHORT).show();

                        } catch (NumberFormatException e) {
                            Toast.makeText(MainActivity.this, "Veuillez entrer des valeurs numériques valides.", Toast.LENGTH_LONG).show();
                        }
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }


    /**
     * Supprime l'élément sélectionné après confirmation.
     */
    private void supprimerElement() {
        final Element selectedElement = panelPlan.getSelectedElement();

        if (selectedElement == null) {
            Toast.makeText(this, "Aucun élément sélectionné", Toast.LENGTH_SHORT).show();
            return;
        }

        // Confirmation de la suppression via une boîte de dialogue
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Confirmer la suppression")
                .setMessage("Êtes-vous sûr de vouloir supprimer l'élément : " + selectedElement.getNom() + " ?")
                .setPositiveButton("Oui", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        panelPlan.removeElement(selectedElement); // Appel à la méthode de PanelPlanView
                        Toast.makeText(MainActivity.this, selectedElement.getNom() + " a été supprimé.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Non", null)
                .show();
    }


    /**
     * Exporte l'intégralité du plan (liste des éléments) au format JSON dans un fichier local.
     */
    private void exporterPlan(View v) {
        try (FileOutputStream fos = openFileOutput("plan.json", MODE_PRIVATE)) {
            String json = new Gson().toJson(panelPlan.getElements());
            fos.write(json.getBytes());
            Toast.makeText(this, "✅ Plan exporté dans plan.json", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "❌ Erreur export: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Charge le plan (liste des éléments) depuis un fichier JSON local et l'affiche.
     */
    private void chargerPlan(View v) {
        try (FileInputStream fis = openFileInput("plan.json")) {
            byte[] buffer = new byte[fis.available()];
            fis.read(buffer);
            String json = new String(buffer);

            // Gère la désérialisation de la liste d'objets Element
            Type listType = new TypeToken<List<Element>>() {}.getType();
            List<Element> elements = new Gson().fromJson(json, listType);

            // Assurez-vous que les éléments chargés ne sont pas nuls
            if (elements != null) {
                panelPlan.setElements(elements);
            }

            Toast.makeText(this, "✅ Plan chargé depuis plan.json", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            // Afficher le message d'erreur uniquement si ce n'est pas le chargement initial.
            // Le chargement initial (onCreate) est géré pour ne pas perturber l'utilisateur si le fichier n'existe pas encore.
            // Si v est null, on suppose que c'est le chargement initial/IA.
            if (v != null) {
                Toast.makeText(this, "❌ Erreur chargement (Le fichier plan.json est introuvable ou corrompu)", Toast.LENGTH_LONG).show();
            }
        }
    }
}