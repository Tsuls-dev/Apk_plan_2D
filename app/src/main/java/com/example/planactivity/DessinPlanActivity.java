package com.example.planactivity;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;
import android.content.Context;
import android.view.View;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.List;
import java.util.ArrayList;

public class DessinPlanActivity extends AppCompatActivity
        implements BottomNavigationView.OnNavigationItemSelectedListener {

    private DessinPlanView dessinPlanView;
    private BottomNavigationView bottomNavigationView;
    private static final String FILENAME = "plan_data.json";

    // Simuler le menu secondaire pour les pièces
    private static final int MENU_ROOM_BEDROOM = 1;
    private static final int MENU_ROOM_LIVING = 2;
    private static final int MENU_ROOM_KITCHEN = 3;
    private static final int MENU_ROOM_BATHROOM = 4;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dessin_plan);

        dessinPlanView = findViewById(R.id.dessinPlanView);
        bottomNavigationView = findViewById(R.id.bottom_navigation_view);

        bottomNavigationView.setOnNavigationItemSelectedListener(this);

        chargerPlan();

        // Initialisation du mode sur Sélection
        dessinPlanView.setDrawingMode(DessinPlanView.MODE_SELECT);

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
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.menu_toolbar_plan, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_save) {
            sauvegarderPlan();
            return true;
        } else if (id == R.id.action_delete) {
            supprimerElement();
            return true;
        }

        if (id == android.R.id.home) {
            onBackPressed();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        // Mode Sélection (si vous avez un bouton dédié, ex: nav_select)
        if (id == R.id.nav_select) {
            Toast.makeText(this, "Mode Sélection activé.", Toast.LENGTH_SHORT).show();
            dessinPlanView.setDrawingMode(DessinPlanView.MODE_SELECT);
            return true;
        }

        // Mode Ligne
        if (id == R.id.nav_line) {
            Toast.makeText(this, "Mode Ligne activé.", Toast.LENGTH_SHORT).show();
            dessinPlanView.setDrawingMode(DessinPlanView.LINE);
            return true;
        }

        // Mode Rectangle
        else if (id == R.id.nav_rectangle) {
            Toast.makeText(this, "Mode Rectangle activé.", Toast.LENGTH_SHORT).show();
            dessinPlanView.setDrawingMode(DessinPlanView.RECTANGLE);
            return true;
        }

        // Mode Outils/Divers (si vous en avez un)
        // else if (id == R.id.nav_misc) {
        //     dessinPlanView.setDrawingMode(DessinPlanView.CIRCLE);
        //     return true;
        // }

        // Mode Pièces (le nouveau bouton qui remplace les 4 autres)
        else if (id == R.id.nav_rooms) {
            // Affiche le sous-menu pour choisir la pièce
            showRoomSelectionMenu();
            // On ne change pas le mode tout de suite, on le fait dans le clic du sous-menu
            return true;
        }

        return false;
    }

    /**
     * Affiche un menu flottant (PopupMenu) pour choisir le type de pièce.
     */
    private void showRoomSelectionMenu() {
        // Crée le PopupMenu ancré à la BottomNavigationView
        PopupMenu popup = new PopupMenu(this, bottomNavigationView);

        // Ajouter les options de pièces
        popup.getMenu().add(0, MENU_ROOM_BEDROOM, 0, "Chambre").setIcon(R.drawable.ic_bed_solid);
        popup.getMenu().add(0, MENU_ROOM_LIVING, 1, "Salon").setIcon(R.drawable.ic_couch_solid);
        popup.getMenu().add(0, MENU_ROOM_KITCHEN, 2, "Cuisine").setIcon(R.drawable.ic_kitchen_solid);
        popup.getMenu().add(0, MENU_ROOM_BATHROOM, 3, "Salle de Bain").setIcon(R.drawable.ic_bathroom);

        popup.setOnMenuItemClickListener(menuItem -> {
            int itemId = menuItem.getItemId();

            if (itemId == MENU_ROOM_BEDROOM) {
                Toast.makeText(this, "Mode Chambre activé.", Toast.LENGTH_SHORT).show();
                dessinPlanView.setDrawingMode(DessinPlanView.BEDROOM);
                return true;
            } else if (itemId == MENU_ROOM_LIVING) {
                Toast.makeText(this, "Mode Salon activé.", Toast.LENGTH_SHORT).show();
                dessinPlanView.setDrawingMode(DessinPlanView.LIVING);
                return true;
            } else if (itemId == MENU_ROOM_KITCHEN) {
                Toast.makeText(this, "Mode Cuisine activé.", Toast.LENGTH_SHORT).show();
                dessinPlanView.setDrawingMode(DessinPlanView.KITCHEN);
                return true;
            } else if (itemId == MENU_ROOM_BATHROOM) {
                Toast.makeText(this, "Mode Salle de Bain activé.", Toast.LENGTH_SHORT).show();
                dessinPlanView.setDrawingMode(DessinPlanView.BATHROOM);
                return true;
            }
            return false;
        });

        // Tenter d'afficher le menu
        try {
            popup.show();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur d'affichage du menu Pièces. Vérifiez l'ID.", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }


    /**
     * Convertit les éléments en JSON et les sauvegarde dans un fichier interne.
     */
    private void sauvegarderPlan() {
        Gson gson = new Gson();
        String json = gson.toJson(dessinPlanView.getElements());

        FileOutputStream fos = null;
        try {
            fos = openFileOutput(FILENAME, Context.MODE_PRIVATE);
            fos.write(json.getBytes());
            Toast.makeText(this, "Plan sauvegardé avec succès.", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Erreur lors de la sauvegarde : " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            if (fos != null) {
                try {
                    fos.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Lit le fichier JSON et charge les éléments dans la vue.
     */
    private void chargerPlan() {
        FileInputStream fis = null;
        try {
            fis = openFileInput(FILENAME);
            InputStreamReader isr = new InputStreamReader(fis);
            BufferedReader br = new BufferedReader(isr);
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }

            Gson gson = new Gson();
            Type listType = new TypeToken<ArrayList<Element2>>(){}.getType();
            List<Element2> loadedElements = gson.fromJson(sb.toString(), listType);

            if (loadedElements != null) {
                dessinPlanView.setElements(loadedElements);
                Toast.makeText(this, "Plan chargé avec succès (" + loadedElements.size() + " éléments).", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Fichier de sauvegarde vide ou invalide.", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Toast.makeText(this, "Aucun plan sauvegardé trouvé.", Toast.LENGTH_SHORT).show();
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void supprimerElement() {
        final Element2 selectedElement = dessinPlanView.getSelectedElement();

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
                        dessinPlanView.removeElement(selectedElement); // Appel à la méthode de PanelPlanView
                        Toast.makeText(DessinPlanActivity.this, selectedElement.getNom() + " a été supprimé.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Non", null)
                .show();
    }
}