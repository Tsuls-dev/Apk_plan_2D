package com.example.planactivity;

import android.graphics.Color;
import java.io.Serializable;
import static java.lang.Math.pow; // Import statique pour pow, plus lisible

public class Element implements Serializable{
    private static final long serialVersionUID = 1L; // recommandé

    private String nom;
    private String type; // Ex: "Chambre", "Porte", "Zone Circulaire (Ex: Puit)"
    private int x, y, largeur, hauteur;
    private double angle;
    private int couleur;

    // Constructeur
    public Element(String nom, String type, int x, int y, int largeur, int hauteur) {
        this.nom = nom;
        this.type = type;
        this.x = x;
        this.y = y;
        this.largeur = largeur;
        this.hauteur = hauteur;
        this.angle = 0;
        this.couleur = Color.parseColor("#686767FF"); // gris clair

        // Si c'est un élément circulaire, largeur = rayon et hauteur doit être ignorée
        if (type != null && type.contains("Circulaire")) {
            this.hauteur = largeur; // On définit hauteur = largeur pour faciliter le dessin si besoin, mais seule la largeur compte
        }
    }

    // Getters et setters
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

    // Ajout de getRayon, il retourne la largeur pour les éléments circulaires
    public int getRayon() {
        return largeur;
    }

    public int getHauteur() { return hauteur; }
    public void setHauteur(int hauteur) { this.hauteur = hauteur; }
    public double getAngle() { return angle; }
    public void setAngle(double angle) { this.angle = angle; }
    public int getCouleur() { return couleur; }
    public void setCouleur(int couleur) { this.couleur = couleur; }

    /**
     * Vérifie si un point (px, py) est contenu dans l'élément.
     * Gère les rectangles et les cercles.
     */
    public boolean contientPoint(int px, int py) {
        if (type != null && type.contains("Circulaire")) {
            // Logique pour les éléments circulaires (cercle)
            // Centre du cercle: (x + rayon, y + rayon)
            int rayon = getRayon();
            int centerX = x + rayon;
            int centerY = y + rayon;

            // Distance entre le point cliqué (px, py) et le centre
            double distance = pow(px - centerX, 2) + pow(py - centerY, 2);

            // Le point est dans le cercle si la distance est inférieure ou égale au rayon au carré
            return distance <= pow(rayon, 2);

        } else {
            // Logique pour les éléments rectangulaires (Rectangle)
            return px >= x && px <= (x + largeur) && py >= y && py <= (y + hauteur);
        }
    }
}
