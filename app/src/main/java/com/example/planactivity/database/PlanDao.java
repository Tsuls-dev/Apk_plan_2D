package com.example.planactivity.database;


import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import java.util.List;

@Dao
public interface PlanDao {

    @Insert
    void insertPlan(PlanEntity plan);

    @Update
    void updatePlan(PlanEntity plan);

    @Delete
    void deletePlan(PlanEntity plan);

    @Query("SELECT * FROM plans ORDER BY id DESC")
    List<PlanEntity> getAllPlans();

    @Query("SELECT * FROM plans WHERE id = :id")
    PlanEntity getPlanById(int id);
}
