package com.example.planactivity.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

// ... imports

@Dao
public interface UserDao {

    @Insert
    long insertUser(UserEntity user);

    @Update
    void updateUser(UserEntity user);

    @Delete
    void deleteUser(UserEntity user);

    // CORRECTION APPLIQUÉE : La recherche de connexion utilise maintenant la colonne 'email' de la DB.
    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    UserEntity getUser(String email, String password); // Ceci est votre méthode de LOGIN

    // CORRECTION APPLIQUÉE : La vérification d'existence utilise maintenant la colonne 'email'.
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    UserEntity getUserByEmail(String email);

    // Récupérer user par id
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    UserEntity getUserById(int id);
}
