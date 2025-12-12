package com.example.planactivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Looper;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Handler;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONObject;

public class AIGeneratorActivity extends AppCompatActivity {

    // 🛑 TRÈS IMPORTANT : Votre clé API Gemini DOIT être ici (AIza...).
    // C'est l'approche la plus simple, mais toujours non sécurisée pour une clé en production.
    private static final String GEMINI_API_KEY = "AIzaSyAqBq5-RCMFQUKbyVU2R40w58aHGwq9Swk";
    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + GEMINI_API_KEY;

    private final OkHttpClient httpClient = new OkHttpClient();
    public static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final String TAG = "AIGeneratorActivity";


    // Plan par défaut si la connexion Internet/API échoue (Fallback)
    private static final String FALLBACK_PLAN_JSON =
            "[{\"angle\":0.0,\"couleur\":1751607295,\"hauteur\":300,\"largeur\":500,\"nom\":\"Maison\",\"type\":\"maison\",\"x\":100,\"y\":100}," +
                    "{\"angle\":0.0,\"couleur\":1751607295,\"hauteur\":120,\"largeur\":150,\"nom\":\"Chambre Parentale\",\"type\":\"chambre\",\"x\":120,\"y\":120}," +
                    "{\"angle\":0.0,\"couleur\":1751607295,\"hauteur\":100,\"largeur\":100,\"nom\":\"Salon\",\"type\":\"salon\",\"x\":300,\"y\":150}," +
                    "{\"angle\":0.0,\"couleur\":1751607295,\"hauteur\":10,\"largeur\":40,\"nom\":\"Porte Entrée\",\"type\":\"porte\",\"x\":350,\"y\":100}]";


    private EditText iaPromptEditText;
    private Button generateButton;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aigenerator);

        iaPromptEditText = findViewById(R.id.edit_text_ia_prompt);
        generateButton = findViewById(R.id.button_generate_ia_plan);
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Génération du plan par API Gemini...");
        progressDialog.setCancelable(false);

        generateButton.setOnClickListener(v -> {
            String userPrompt = iaPromptEditText.getText().toString().trim();

            if (userPrompt.isEmpty()) {
                Toast.makeText(this, "Veuillez décrire votre plan pour l'IA.", Toast.LENGTH_SHORT).show();
            } else {
                lancerGenerationIA(userPrompt);
            }
        });
    }

    private void lancerGenerationIA(String prompt) {
        progressDialog.show();

        // 1. Construction du corps de la requête JSON pour Gemini
        String jsonInput = buildGeminiRequestBody(prompt);
        RequestBody body = RequestBody.create(jsonInput, JSON);

        // 2. Création de la requête HTTP
        Request request = new Request.Builder()
                .url(GEMINI_API_URL) // La clé API est incluse dans l'URL
                .post(body)
                .build();

        // 3. Exécution de la requête asynchrone
        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                // SOLUTION DE SECOURS (FALLBACK) en cas d'erreur réseau
                new Handler(Looper.getMainLooper()).post(() -> {
                    progressDialog.dismiss();

                    Log.e(TAG, "Erreur réseau: " + e.getMessage());
                    Toast.makeText(AIGeneratorActivity.this,
                            "Pas de connexion IA. Affichage d'un plan par défaut.",
                            Toast.LENGTH_LONG).show();

                    // Utiliser le plan par défaut
                    traiterReponseIA(FALLBACK_PLAN_JSON);
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String responseData = response.body() != null ? response.body().string() : null;

                new Handler(Looper.getMainLooper()).post(() -> {
                    progressDialog.dismiss();

                    if (response.isSuccessful()) {
                        // Extraction du JSON du plan depuis la réponse complexe de Gemini
                        String planJson = extractPlanJson(responseData);
                        traiterReponseIA(planJson);
                    } else {
                        // Gérer les erreurs d'API (clé invalide, quota, etc.)
                        Log.e(TAG, "Erreur Gemini (" + response.code() + ") : " + responseData);
                        Toast.makeText(AIGeneratorActivity.this,
                                "Erreur Gemini (" + response.code() + ") : " + responseData,
                                Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    /**
     * Construit le corps JSON (Payload) attendu par l'API Gemini.
     */
    /**
     * Construit le corps JSON (Payload) attendu par l'API Gemini.
     * Utilise les bonnes structures pour l'instruction système et la réponse JSON forcée.
     */
    /**
     * Construit le corps JSON (Payload) attendu par l'API Gemini.
     * Utilisation de 'config' pour le forçage JSON et 'systemInstruction' au niveau racine.
     */
    /**
     * Construit le corps JSON (Payload) attendu par l'API Gemini.
     * Utilise UNIQUEMENT le rôle 'user' et met toutes les instructions dans le prompt
     * pour contourner les erreurs de validation de structure avancée.
     */
    private String buildGeminiRequestBody(String userPrompt) {

        // Nous combinons l'instruction système et le prompt utilisateur en UN SEUL message.
        String fullPrompt =
                "Vous êtes un assistant de conception de plans. Votre unique tâche est de convertir la description du plan de l'utilisateur en un tableau JSON. Le JSON DOIT ABSOLUMENT respecter le format des éléments de plan (angle, couleur, hauteur, largeur, nom, type, x, y). Renvoyez UNIQUEMENT le tableau JSON, sans aucun texte explicatif. Les coordonnées et dimensions sont en pixels (utilisez des nombres entiers > 10).\n\n" +
                        "DESCRIPTION DU PLAN : " + userPrompt;

        try {
            // 1. Définir le message utilisateur (Part)
            JSONObject userPart = new JSONObject();
            userPart.put("text", fullPrompt); // Contient TOUTES les instructions

            // 2. Définir le Content (rôle 'user' avec les parts)
            JSONObject userContent = new JSONObject();
            userContent.put("role", "user");
            userContent.put("parts", new JSONArray().put(userPart));

            // 3. Définir le corps principal de la requête
            JSONObject body = new JSONObject();
            body.put("contents", new JSONArray().put(userContent));

            // AUCUN champ 'config' ou 'systemInstruction' n'est ajouté.

            return body.toString();

        } catch (Exception e) {
            e.printStackTrace();
            return "{}";
        }
    }
    /**
     * Extrait la chaîne JSON du plan de la réponse Gemini.
     */
    private String extractPlanJson(String responseData) {
        try {
            JSONObject jsonResponse = new JSONObject(responseData);
            JSONArray candidates = jsonResponse.getJSONArray("candidates");
            if (candidates.length() > 0) {
                JSONObject firstCandidate = candidates.getJSONObject(0);
                JSONObject content = firstCandidate.getJSONObject("content");
                JSONArray parts = content.getJSONArray("parts");

                if (parts.length() > 0) {
                    JSONObject part = parts.getJSONObject(0);
                    // Le plan JSON brut se trouve ici
                    return part.getString("text");
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Erreur lors de l'extraction du JSON du plan depuis la réponse Gemini.", e);
            Toast.makeText(this, "Erreur lors de l'extraction du JSON de la réponse Gemini.", Toast.LENGTH_LONG).show();
        }
        return null;
    }

    // Le reste de la méthode traiterReponseIA reste le même
    private void traiterReponseIA(String jsonPlanResult) {
        if (jsonPlanResult == null || jsonPlanResult.isEmpty()) {
            Toast.makeText(this, "Erreur : L'IA n'a retourné aucune donnée.", Toast.LENGTH_LONG).show();
            return;
        }

        try {
            Gson gson = new Gson();
            // REMARQUE : Assurez-vous que votre classe 'Element' est définie
            Type listType = new TypeToken<List<Element>>() {}.getType();
            List<Element> generatedElements = gson.fromJson(jsonPlanResult, listType);

            if (generatedElements != null && !generatedElements.isEmpty()) {
                Intent intent = new Intent(AIGeneratorActivity.this, MainActivity.class);
                intent.putExtra("PLAN_JSON", jsonPlanResult);
                startActivity(intent);
                finish();

            } else {
                Toast.makeText(this, "L'IA a généré un plan vide. Veuillez reformuler votre demande.", Toast.LENGTH_LONG).show();
            }

        } catch (Exception e) {
            Toast.makeText(this, "Erreur de format JSON lors de la désérialisation. Le format généré est invalide.", Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }
}