package com.example.planactivity;



import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.example.planactivity.adapter.PlanAdapter;
import com.example.planactivity.database.AppDatabase;
import com.example.planactivity.database.PlanDao;
import com.example.planactivity.database.PlanEntity;

import java.util.List;

public class AdminActivity extends AppCompatActivity {

    private AppDatabase db;
    private PlanDao planDao;
    private RecyclerView recyclerView;
    private PlanAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        db = Room.databaseBuilder(getApplicationContext(), AppDatabase.class, "plan_db")
                .allowMainThreadQueries() // pour simplifier; idéalement faire en background
                .build();

        planDao = db.planDao();

        recyclerView = findViewById(R.id.recyclerPlans);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadPlans();
    }

    private void loadPlans() {
        List<PlanEntity> plans = planDao.getAllPlans();
//        adapter = new PlanAdapter(plans, new PlanAdapter.PlanClickListener(){
//            @Override
//            public void onApproveClick(PlanEntity plan) {
//                plan.isApproved = true;
//                planDao.updatePlan(plan);
//                Toast.makeText(AdminActivity.this, "Plan approuvé", Toast.LENGTH_SHORT).show();
//                loadPlans();
//            }
//
//            @Override
//            public void onDeleteClick(PlanEntity plan) {
//                planDao.deletePlan(plan);
//                Toast.makeText(AdminActivity.this, "Plan supprimé", Toast.LENGTH_SHORT).show();
//                loadPlans();
//            }
//
//            @Override
//            public void onEditClick(PlanEntity plan) {
//                // Ici tu peux lancer une autre activité pour modifier le plan
//                Toast.makeText(AdminActivity.this, "Modifier le plan (à implémenter)", Toast.LENGTH_SHORT).show();
//            }
//        });
//        recyclerView.setAdapter(adapter);
    }
}
