package com.example.planactivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.example.planactivity.adapter.PlanAdapter;
import com.example.planactivity.database.AppDatabase;
import com.example.planactivity.database.PlanEntity;
import com.example.planactivity.database.UserEntity;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private RecyclerView rvPlans;
    private MaterialButton btnGeneratePlan, btnAdmin;
    private AppDatabase db;
    private UserEntity currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

//        rvPlans = findViewById(R.id.rvPlans);
//        btnGeneratePlan = findViewById(R.id.btnGeneratePlan);
//        btnAdmin = findViewById(R.id.btnAdmin);

        // Initialisation DB
        db = Room.databaseBuilder(getApplicationContext(),
                        AppDatabase.class, "plan_db")
                .allowMainThreadQueries()
                .build();

        // Récupérer l'utilisateur connecté (passé via intent)
        int userId = getIntent().getIntExtra("USER_ID", -1);
        if(userId == -1){
            Toast.makeText(this, "Utilisateur non trouvé", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        currentUser = db.userDao().getUserById(userId);

        // Afficher bouton Admin uniquement si admin
        btnAdmin.setVisibility(currentUser.isAdmin ? MaterialButton.VISIBLE : MaterialButton.GONE);

        // Charger les plans récents
        loadPlans();

        // Actions des boutons
        btnGeneratePlan.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, MainActivity.class);
            intent.putExtra("USER_ID", currentUser.id);
            startActivity(intent);
        });

        btnAdmin.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, AdminActivity.class);
            startActivity(intent);
        });
    }

    private void loadPlans() {
        List<PlanEntity> plans = db.planDao().getAllPlans();

        PlanAdapter adapter = new PlanAdapter(plans, plan -> {
            // Action si on clique sur un plan (exemple : afficher ou modifier)
            Toast.makeText(this, "Plan : " + plan.name, Toast.LENGTH_SHORT).show();
        });

        rvPlans.setLayoutManager(new LinearLayoutManager(this));
        rvPlans.setAdapter(adapter);
    }
}