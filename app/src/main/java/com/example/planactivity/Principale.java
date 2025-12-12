package com.example.planactivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.Layout;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatDelegate;
import android.view.MenuItem; // NÉCESSAIRE
import androidx.annotation.NonNull; // NÉCESSAIRE
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

// CORRECTION 1: Suppression du mot-clé 'abstract'
// CORRECTION 2: Implémentation de l'interface OnNavigationItemSelectedListener
public class Principale extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private TextView button2DPlan,button_ia_small,pro;
    private NavigationView navView;
    private LinearLayout button_2d_small;
    private DrawerLayout drawerLayout;
    private ImageView buttonMenu,bricks,steel,paint,nightModeToggle;

    private static final String PREFS_NAME = "AppPrefs";
    private static final String THEME_KEY = "appTheme";

    // ... autres déclarations

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        loadAndSetTheme();
        setContentView(R.layout.activity_principale);

        drawerLayout = findViewById(R.id.drawer_layout);
        buttonMenu = findViewById(R.id.button_menu);
        navView = findViewById(R.id.nav_view);
        button_2d_small = findViewById(R.id.button_2d_small);// Initialisation de la vue de navigation
        bricks = findViewById(R.id.bricks);
        steel = findViewById(R.id.steel);
        paint = findViewById(R.id.paint);
        pro = findViewById(R.id.pro);
        // Attacher l'écouteur d'éléments au NavigationView
        navView.setNavigationItemSelectedListener(this);
        button_ia_small = findViewById(R.id.button_ia_small);

        nightModeToggle = findViewById(R.id.button_night_mode_toggle); // <-- INITIALISATION

        // Gestionnaire de clic du bouton Menu (qui ouvre le tiroir)
        buttonMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        // Gestionnaire de clic du bouton de fermeture dans l'en-tête (s'il existe)
        // ATTENTION: Assurez-vous que l'ID nav_close_button existe dans nav_header_app_menu.xml
        View headerView = navView.getHeaderView(0);
        ImageButton closeButton = headerView.findViewById(R.id.nav_close_button);
        if (closeButton != null) {
            closeButton.setOnClickListener(v -> drawerLayout.closeDrawer(GravityCompat.START));
        }

        button2DPlan = findViewById(R.id.button_2d_plan);

        // Assurez-vous que l'ID @id/button_2d_plan est correctement assigné dans le XML
        if (button2DPlan != null) {
            button2DPlan.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    lancerCreationPlan2D();
                }
            });
        }

        if (button_2d_small != null) {
            button_2d_small.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    DesignCreationPlan2D();
                }
            });
        }

        if (bricks != null) {
            bricks.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    bricksCreate();
                }
            });
        }

        if (steel != null) {
            steel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    steelCreate();
                }
            });
        }

        if (paint != null) {
            paint.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    paintCreate();
                }
            });
        }
        if (button_ia_small != null) {
            button_ia_small.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    lancerPlanParIA(); // <-- Nouvelle méthode de lancement
                }
            });
        }if (nightModeToggle != null) {
            nightModeToggle.setOnClickListener(v -> toggleNightMode());
        }
        if (pro != null) {
            pro.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    lancerPro(); // <-- Nouvelle méthode de lancement
                }
            });
        }
    }

    // NOUVEAU: Lecture de l'état de connexion
    private boolean isUserLoggedIn() {
        SharedPreferences prefs = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        return prefs.getBoolean("isLoggedIn", false);
    }
    private void handleLogout() {
        // Effacer l'état de connexion
        SharedPreferences.Editor editor = getSharedPreferences("LoginPrefs", MODE_PRIVATE).edit();
        editor.putBoolean("isLoggedIn", false);
        editor.apply();

        Toast.makeText(this, "Vous avez été déconnecté.", Toast.LENGTH_SHORT).show();

        // Redirection vers l'Activity de Connexion
        Intent intent = new Intent(Principale.this, LoginActivity.class);
        // Ces flags empêchent l'utilisateur de revenir à l'Activity Principale après la déconnexion
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Lance l'éditeur de plan 2D ou l'Activity de connexion.
     */
    private void lancerCreationPlan2D() {
        if (isUserLoggedIn()) {
            Toast.makeText(this, "Lancement de calculatrice ...", Toast.LENGTH_SHORT).show();
             Intent intent = new Intent(Principale.this, MainActivity.class);
             startActivity(intent);
        } else {
            Toast.makeText(this, "Veuillez vous connecter pour créer un plan.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(Principale.this, LoginActivity.class);
            startActivity(intent);
        }
    }



    private void lancerPro() {
        if (isUserLoggedIn()) {
            try {
                Uri uri = Uri.parse("market://details?id=" + getPackageName());
                Intent rateIntent = new Intent(Intent.ACTION_VIEW, uri);
                startActivity(rateIntent);
            } catch (android.content.ActivityNotFoundException e) {
                // Si Play Store non trouvé
                Toast.makeText(this, "Impossible d'ouvrir le Play Store.", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Veuillez vous connecter pour le mode pro.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(Principale.this, LoginActivity.class);
            startActivity(intent);
        }
    }


    private void DesignCreationPlan2D() {
        if (isUserLoggedIn()) {
            Toast.makeText(this, "Lancement de calculatrice ...", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(Principale.this, DessinPlanActivity.class);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Veuillez vous connecter pour créer un plan.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(Principale.this, LoginActivity.class);
            startActivity(intent);
        }
    }


    private void bricksCreate() {
        if (isUserLoggedIn()) {
            Toast.makeText(this, "Lancement de calculatrice ...", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(Principale.this, BricksCalculatorActivity.class);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Veuillez vous connecter pour créer un plan.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(Principale.this, LoginActivity.class);
            startActivity(intent);
        }
    }

    private void paintCreate() {
        if (isUserLoggedIn()) {
            Toast.makeText(this, "Lancement de calculatrice ...", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(Principale.this, PaintCalculatorActivity.class);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Veuillez vous connecter pour créer un plan.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(Principale.this, LoginActivity.class);
            startActivity(intent);
        }
    }
    private void loadAndSetTheme() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        // La valeur par défaut est MODE_NIGHT_FOLLOW_SYSTEM si rien n'est enregistré.
        int savedTheme = prefs.getInt(THEME_KEY, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        AppCompatDelegate.setDefaultNightMode(savedTheme);
    }

    /**
     * Inverse le mode nuit (Nuit -> Jour ou Jour -> Nuit) et l'enregistre.
     */
    private void toggleNightMode() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        // On récupère le thème actuel pour déterminer l'état suivant
        int currentTheme = prefs.getInt(THEME_KEY, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        int newTheme;

        if (currentTheme == AppCompatDelegate.MODE_NIGHT_YES || currentTheme == AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM) {
            // Passer en mode Jour (Light Mode)
            newTheme = AppCompatDelegate.MODE_NIGHT_NO;
        } else {
            // Passer en mode Nuit (Dark Mode)
            newTheme = AppCompatDelegate.MODE_NIGHT_YES;
        }

        // 1. Sauvegarder le nouveau thème
        prefs.edit().putInt(THEME_KEY, newTheme).apply();

        // 2. Appliquer le nouveau thème (cela va recréer l'activité)
        AppCompatDelegate.setDefaultNightMode(newTheme);
    }
    private void steelCreate() {
        if (isUserLoggedIn()) {
            Toast.makeText(this, "Lancement de l'éditeur 2D...", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(Principale.this, SteelCalculatorActivity.class);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Veuillez vous connecter pour créer un plan.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(Principale.this, LoginActivity.class);
            startActivity(intent);
        }
    }

    /**
     * Lance l'activité de génération de plan par IA, après vérification de la connexion.
     */
    private void lancerPlanParIA() {
        if (isUserLoggedIn()) {
            Toast.makeText(this, "Lancement du générateur IA...", Toast.LENGTH_SHORT).show();
            // Lancer une nouvelle activité dédiée à l'interaction avec l'IA
            Intent intent = new Intent(Principale.this, AIGeneratorActivity.class);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Veuillez vous connecter pour utiliser l'IA.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(Principale.this, LoginActivity.class);
            startActivity(intent);
        }
    }



    // CORRECTION 3: Ajout de la méthode onNavigationItemSelected() requise par l'interface
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        // Logique de gestion des clics du menu de navigation
        if (id == R.id.nav_my_creation) { // Assurez-vous que ces IDs sont dans app_drawer_menu.xml
            Toast.makeText(this, "Ouverture de Mes Créations...", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, CreationActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_rate_app) {
            try {
                Uri uri = Uri.parse("market://details?id=" + getPackageName());
                Intent rateIntent = new Intent(Intent.ACTION_VIEW, uri);
                startActivity(rateIntent);
            } catch (android.content.ActivityNotFoundException e) {
                // Si Play Store non trouvé
                Toast.makeText(this, "Impossible d'ouvrir le Play Store.", Toast.LENGTH_SHORT).show();
            }
        }else if (id == R.id.nav_more_apps) {
            try {
                Uri uri = Uri.parse("market://details?id=" + getPackageName());
                Intent rateIntent = new Intent(Intent.ACTION_VIEW, uri);
                startActivity(rateIntent);
            } catch (android.content.ActivityNotFoundException e) {
                // Si Play Store non trouvé
                Toast.makeText(this, "Impossible d'ouvrir le Play Store.", Toast.LENGTH_SHORT).show();
            }
        }else if (id == R.id.nav_remove_ads) {
            try {
                Uri uri = Uri.parse("market://details?id=" + getPackageName());
                Intent rateIntent = new Intent(Intent.ACTION_VIEW, uri);
                startActivity(rateIntent);
            } catch (android.content.ActivityNotFoundException e) {
                // Si Play Store non trouvé
                Toast.makeText(this, "Impossible d'ouvrir le Play Store.", Toast.LENGTH_SHORT).show();
            }
        }else if (id == R.id.nav_privacy_policy) {
            try {
                Uri uri = Uri.parse("market://details?id=" + getPackageName());
                Intent rateIntent = new Intent(Intent.ACTION_VIEW, uri);
                startActivity(rateIntent);
            } catch (android.content.ActivityNotFoundException e) {
                // Si Play Store non trouvé
                Toast.makeText(this, "Impossible d'ouvrir le Play Store.", Toast.LENGTH_SHORT).show();
            }
        } else if (id == R.id.nav_share_app) {
            try {
                Uri uri = Uri.parse("market://details?id=" + getPackageName());
                Intent rateIntent = new Intent(Intent.ACTION_VIEW, uri);
                startActivity(rateIntent);
            } catch (android.content.ActivityNotFoundException e) {
                // Si Play Store non trouvé
                Toast.makeText(this, "Impossible d'ouvrir le Play Store.", Toast.LENGTH_SHORT).show();
            }
        }else if (id == R.id.nav_exit) {
            finish(); // Ferme l'Activity
        }else if (id == R.id.nav_deconnexion) { // <-- Gère la déconnexion (Assurez-vous que cet ID est dans votre menu XML)
            handleLogout();
        }
        // Ferme le tiroir après le clic
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }
}