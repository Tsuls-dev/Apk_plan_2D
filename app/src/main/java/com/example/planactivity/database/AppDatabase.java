package com.example.planactivity.database;


import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {UserEntity.class, PlanEntity.class}, version = 4)
public abstract class AppDatabase extends RoomDatabase {
    public abstract UserDao userDao();
    public abstract PlanDao planDao();
}

