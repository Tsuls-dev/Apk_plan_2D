package com.example.planactivity.database;



import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "plans")
public class PlanEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public int nbChambres;
    public int nbPortes;
    public int nbFenetres;
    public int nbWC;
    public int nbSDB;
    public boolean isApproved;

    public PlanEntity(String name, int nbChambres, int nbPortes, int nbFenetres, int nbWC, int nbSDB) {
        this.name = name;
        this.nbChambres = nbChambres;
        this.nbPortes = nbPortes;
        this.nbFenetres = nbFenetres;
        this.nbWC = nbWC;
        this.nbSDB = nbSDB;
    }
}

