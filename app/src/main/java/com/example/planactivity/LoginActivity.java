package com.example.planactivity;



import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.room.Room;

import com.example.planactivity.database.AppDatabase;
import com.example.planactivity.database.UserEntity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        // Initialiser Room Database
        db = Room.databaseBuilder(getApplicationContext(),
                        AppDatabase.class, "plan_db")
                .allowMainThreadQueries() // pour simplifier (à changer pour Async)
                .build();

        // Exemple : créer un admin par défaut s'il n'existe pas
        UserEntity admin = db.userDao().getUserByEmail("admin@admin.com");
        if (admin == null) {
            UserEntity u = new UserEntity();
            u.email = "admin@admin.com";
            u.password = "admin123";
            u.isAdmin = true;
            db.userDao().insertUser(u);
        }

        btnLogin.setOnClickListener(v -> loginUser());

        // Redirection vers inscription si on clique sur registerId
        findViewById(R.id.registerId).setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void saveLoginState(UserEntity user) {
        getSharedPreferences("LoginPrefs", MODE_PRIVATE)
                .edit()
                .putBoolean("isLoggedIn", true)
                .putString("userEmail", user.email) // CORRECTION ICI
                .apply();
    }


    // ... (à l'intérieur de la classe LoginActivity)

// Dans LoginActivity.java, dans la méthode loginUser()

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if(email.isEmpty() || password.isEmpty()){
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        // VÉRIFICATION 1 : db.userDao().getUser(email, password)
        // Assurez-vous que le DAO utilise la colonne 'email' dans la requête SQL
        UserEntity user = db.userDao().getUser(email, password);

        if(user != null){
            Toast.makeText(this, "Connexion réussie", Toast.LENGTH_SHORT).show();

            // 1. Enregistrer l'état de connexion
            // Le saveLoginState doit aussi utiliser user.email
            saveLoginState(user);

            // 2. Lancer l'activité suivante (MainActivity ou Principale)
            // J'utilise ici 'Principale.class' car c'est souvent la destination après le login
            Intent intent = new Intent(LoginActivity.this, Principale.class);

            // 3. Passer les données à l'activité suivante
            // ATTENTION : Le champ user.isAdmin doit exister dans UserEntity.
            // Si vous l'avez retiré, vous aurez un crash. Je le laisse, en supposant que vous le rajouterez.
            intent.putExtra("isAdmin", user.isAdmin);

            // CORRECTION : Nous passons user.email car user.username n'existe plus
            intent.putExtra("userEmail", user.email);

            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Email ou mot de passe incorrect", Toast.LENGTH_SHORT).show();
        }
    }

    // Assurez-vous de corriger saveLoginState pour qu'il utilise user.email

// ... (reste de la classe)
}

