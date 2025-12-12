package com.example.planactivity;

import android.graphics.Color;
import java.io.Serializable;

public class Element2 implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nom;
    private String type;
    private int x, y, largeur, hauteur;
    private double angle;
    private int couleur;

    // Constructeur
    public Element2(String nom, String type, int x, int y, int largeur, int hauteur) {
        this.nom = nom;
        this.type = type;
        this.x = x;
        this.y = y;
        this.largeur = largeur;
        this.hauteur = hauteur;
        this.angle = 0;
        // Couleur de fond par défaut (gris clair translucide)
        this.couleur = Color.parseColor("#80686767");
    }

    // Getters et setters classiques
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }
    public int getLargeur() { return largeur; }
    public void setLargeur(int largeur) { this.largeur = largeur; }
    public int getHauteur() { return hauteur; }
    public void setHauteur(int hauteur) { this.hauteur = hauteur; }
    public double getAngle() { return angle; }
    public void setAngle(double angle) { this.angle = angle; }
    public int getCouleur() { return couleur; }
    public void setCouleur(int couleur) { this.couleur = couleur; }

    // Spécifique pour le cercle (le rayon est stocké dans 'largeur')
    public int getRayon() {
        return largeur;
    }

    // METHODE MANQUANTE : Elle est nécessaire pour DessinPlanView.java
    public void setRayon(int rayon) {
        this.largeur = rayon;
    }

    // Méthode pour vérifier si un point (px, py) est dans l'élément
    public boolean contientPoint(int px, int py) {
        if ("Zone Circulaire".equals(type)) {
            // Détection pour un cercle
            int centerX = x;
            int centerY = y;
            double distance = Math.sqrt(Math.pow(px - centerX, 2) + Math.pow(py - centerY, 2));
            return distance <= getRayon();
        } else {
            // Détection pour un rectangle
            return px >= x && px <= (x + largeur) && py >= y && py <= (y + hauteur);
        }
    }
}