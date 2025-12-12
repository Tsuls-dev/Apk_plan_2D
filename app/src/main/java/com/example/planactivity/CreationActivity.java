package com.example.planactivity;

// ... (Imports existants) ...
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.planactivity.adapter.PlanElementAdapter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;

public class CreationActivity extends AppCompatActivity {

    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_creation);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Mes Créations");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerView = findViewById(R.id.plans_recycler_view);

        // 1. Charger les données
        // Le fichier plan_data.json a été sauvegardé dans DessinPlanActivity.
        // Assurez-vous d'utiliser le nom de fichier correct. J'utilise "plan_data.json"
        // car c'est le nom utilisé dans DessinPlanActivity.
        List<Element> savedElements = loadPlanFromFile("plan.json");

        // Si vous voulez charger le fichier qui a été uploadé :
        // List<Element2> savedElements = loadPlanFromFile("plan.json");

        // 2. Initialiser le RecyclerView
        PlanElementAdapter adapter = new PlanElementAdapter(savedElements);
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        if (savedElements.isEmpty()) {
            Toast.makeText(this, "Aucun plan trouvé.", Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Lit le fichier JSON du stockage interne de l'application et le désérialise
     * en une liste d'objets Element2.
     */
    private List<Element> loadPlanFromFile(String filename) {
        // 1. Définir le chemin d'accès au fichier dans le stockage interne
        File file = new File(getFilesDir(), filename);

        // Si le fichier n'existe pas, on arrête et affiche un message
        if (!file.exists()) {
            // Dans le cas d'un premier lancement ou si le nom de fichier est incorrect
            // Toast.makeText(this, "Fichier de plan non trouvé : " + filename, Toast.LENGTH_LONG).show();
            return Collections.emptyList();
        }

        try (FileReader reader = new FileReader(file)) {
            // Outil Gson pour la conversion JSON
            Gson gson = new Gson();

            // TypeToken est obligatoire pour que Gson sache convertir le JSON en une liste générique (List<Element2>)
            Type listType = new TypeToken<List<Element>>() {}.getType();

            // Désérialisation : lecture du fichier et conversion en List<Element2>
            List<Element> elements = gson.fromJson(reader, listType);

            if (elements == null) {
                return Collections.emptyList();
            }

            // Retourne la liste des éléments chargés (ex: Maison, Chambre, Porte, Fenetre)
            return elements;

        } catch (FileNotFoundException e) {
            // Cette exception ne devrait pas être atteinte car nous vérifions file.exists()
            return Collections.emptyList();
        } catch (Exception e) {
            // Erreur de lecture/désérialisation (JSON mal formé, classe Element2 incomplète, etc.)
            e.printStackTrace();
            Toast.makeText(this, "Erreur lors de la lecture du plan : " + e.getMessage(), Toast.LENGTH_LONG).show();
            return Collections.emptyList();
        }
    }
}