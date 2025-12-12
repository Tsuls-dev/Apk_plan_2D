package com.example.planactivity.database;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class UserEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    // Champ utilisé pour la connexion (username/pseudo)
    @ColumnInfo(name = "username")
    public String username;

    // NOUVEAU CHAMP AJOUTÉ : Pour stocker le nom complet de l'utilisateur
    @ColumnInfo(name = "fullname")
    public String fullname;

    @ColumnInfo(name = "email")
    public String email;

    @ColumnInfo(name = "password")
    public String password;

    // Champ pour l'état administrateur
    @ColumnInfo(name = "is_admin")
    public boolean isAdmin;

    // NOUVEAU CHAMP AJOUTÉ : Pour l'approbation du compte (utilisé dans RegisterActivity)
    @ColumnInfo(name = "is_approved")
    public boolean isApproved;

    // Constructeur mis à jour pour inclure fullname, email, et isApproved
    public UserEntity(String username, String fullname, String email, String password, boolean isAdmin, boolean isApproved) {
        this.username = username;
        this.fullname = fullname;
        this.email = email;
        this.password = password;
        this.isAdmin = isAdmin;
        this.isApproved = isApproved;
    }

    // Room nécessite un constructeur sans argument pour certains usages (non requis si vous n'en avez qu'un avec tous les champs)
    public UserEntity() {
        // Constructeur vide nécessaire si Room ne peut pas utiliser le constructeur principal
    }


    // Getters and Setters...
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getFullname() { return fullname; } // Nouveau Getter
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public boolean isAdmin() { return isAdmin; }
    public boolean isApproved() { return isApproved; } // Nouveau Getter
}
