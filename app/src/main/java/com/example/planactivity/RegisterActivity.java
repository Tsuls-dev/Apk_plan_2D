package com.example.planactivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;

import com.example.planactivity.database.AppDatabase;
import com.example.planactivity.database.UserEntity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etName, etEmail, etPassword;
    private MaterialButton btnRegister;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);

        // Initialisation de la base Room
        db = Room.databaseBuilder(getApplicationContext(),
                        AppDatabase.class, "plan_db")
                .allowMainThreadQueries()
                .build();

        // Bouton inscription
        btnRegister.setOnClickListener(v -> registerUser());

        // Redirection vers login si utilisateur existant
        findViewById(R.id.loginId).setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if(name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        // Vérification si utilisateur existe (utilisation de la méthode getUserByEmail)
        UserEntity existingUser = db.userDao().getUserByEmail(email);
        if(existingUser != null){
            Toast.makeText(this, "Cet email est déjà utilisé", Toast.LENGTH_SHORT).show();
            return;
        }

        // Création nouvel utilisateur
        UserEntity user = new UserEntity();

        // CORRECTION : Le nom saisi par l'utilisateur est utilisé pour fullname ET username
        user.username = name;        // Le nom saisi devient le username
        user.fullname = name;        // Le nom saisi devient le nom complet

        user.email = email;
        user.password = password;

        // Initialisation des champs booléens non saisis
        user.isAdmin = false;
        user.isApproved = true; // Approuvé par défaut

        db.userDao().insertUser(user);
        Toast.makeText(this, "Inscription réussie ! Connectez-vous", Toast.LENGTH_SHORT).show();

        // Redirection vers LoginActivity
        startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
        finish();
    }
}
