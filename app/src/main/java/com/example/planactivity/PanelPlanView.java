package com.example.planactivity;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

public class PanelPlanView extends View {

    private List<Element> elements = new ArrayList<>();
    private Paint paint = new Paint();
    private Element selectedElement;

    // --- VARIABLES D'ÉTAT ---
    private String drawingMode = null;
    private boolean isResizing = false;
    private static final int RESIZE_HANDLE_SIZE = 30;

    // Zoom et Déplacement
    private float scaleFactor = 1f;
    private ScaleGestureDetector scaleDetector;
    private float offsetX = 0f, offsetY = 0f;
    private float lastTouchX, lastTouchY;
    private Element copiedElement;
    private boolean isDragging = false;

    public PanelPlanView(Context context, AttributeSet attrs) {
        super(context, attrs);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(4);
        paint.setColor(Color.BLACK);

        // CORRECTION : L'appel au constructeur utilise maintenant le nom de classe correct (ScaleListener)
        scaleDetector = new ScaleGestureDetector(context, new ScaleListener());
    }

    /**
     * Génère un plan de bureaux fixe (comme base) puis ajoute dynamiquement
     * les chambres, SDB, WC et Fenêtres demandés par l'utilisateur.
     */
    public void genererPlan(int nbChambres, int nbPortes, int nbFenetres, int nbWC, int nbSDB) {
        elements.clear();

        // --- Paramètres de positionnement ---
        int X_OFFSET = 50;
        int Y_OFFSET = 50;
        int PIECE_H_HAUT = 130;
        int PIECE_H_BAS = 180;
        int PIECE_H_ENTREE = 170;
        int PIECE_W_GAUCHE = 200;
        int MURS_EPAISSEUR = 10;

        // --- Couleurs (utilisant android.graphics.Color) ---
        int MUR_COULEUR = Color.BLACK;
        int PORTE_COULEUR = Color.rgb(0, 150, 255);
        int FENETRE_COULEUR = Color.rgb(100, 200, 255);
        int FOND_PIECE_COULEUR = Color.rgb(240, 240, 240);
        int FOND_CHAMBRE_DYNAMIQUE = Color.rgb(255, 230, 230); // Rouge clair pour distinguer
        int DETAILS_TECHNIQUES_COULEUR = Color.LTGRAY;

        Element e;

        // ************************************************
        // ÉTAPE 1 : DESSIN DU PLAN DE BUREAUX FIXE (Comme précédemment)
        // ************************************************

        // --- MURS EXTÉRIEURS ET MURS INTÉRIEURS FIXES ---
        // Mur Gauche
        e = new Element("Mur Ouest", "mur", X_OFFSET, Y_OFFSET, MURS_EPAISSEUR, 700); e.setCouleur(MUR_COULEUR); elements.add(e);
        // Mur Droit
        e = new Element("Mur Est", "mur", X_OFFSET + 700, Y_OFFSET, MURS_EPAISSEUR, 700); e.setCouleur(MUR_COULEUR); elements.add(e);
        // Mur Haut
        e = new Element("Mur Nord", "mur", X_OFFSET, Y_OFFSET, 700 + MURS_EPAISSEUR, MURS_EPAISSEUR); e.setCouleur(MUR_COULEUR); elements.add(e);
        // Mur Bas
        e = new Element("Mur Sud Ouest", "mur", X_OFFSET, Y_OFFSET + 700, PIECE_W_GAUCHE + MURS_EPAISSEUR, MURS_EPAISSEUR); e.setCouleur(MUR_COULEUR); elements.add(e);
        e = new Element("Mur Sud Est", "mur", X_OFFSET + 300, Y_OFFSET + 700, 400 + MURS_EPAISSEUR, MURS_EPAISSEUR); e.setCouleur(MUR_COULEUR); elements.add(e);

        // --- FONDS DE PIÈCES FIXES (Bureaux, Entrée, Escalier) ---
        e = new Element("BUREAU 1", "piece", X_OFFSET + MURS_EPAISSEUR, Y_OFFSET + PIECE_H_HAUT + MURS_EPAISSEUR, PIECE_W_GAUCHE - MURS_EPAISSEUR, PIECE_H_BAS); e.setCouleur(FOND_PIECE_COULEUR); elements.add(e);
        e = new Element("BUREAU 7", "piece", X_OFFSET + MURS_EPAISSEUR, Y_OFFSET + PIECE_H_HAUT + PIECE_H_BAS + 2 * MURS_EPAISSEUR, PIECE_W_GAUCHE - MURS_EPAISSEUR, PIECE_H_ENTREE); e.setCouleur(FOND_PIECE_COULEUR); elements.add(e);
        e = new Element("ENTRÉE", "piece", X_OFFSET + MURS_EPAISSEUR, Y_OFFSET + PIECE_H_HAUT + PIECE_H_BAS + PIECE_H_ENTREE + 3 * MURS_EPAISSEUR, PIECE_W_GAUCHE - MURS_EPAISSEUR, 100); e.setCouleur(FOND_PIECE_COULEUR); elements.add(e);
        e = new Element("BUREAU 2", "piece", X_OFFSET + PIECE_W_GAUCHE + 2 * MURS_EPAISSEUR, Y_OFFSET + MURS_EPAISSEUR, 150 - MURS_EPAISSEUR, PIECE_H_HAUT); e.setCouleur(FOND_PIECE_COULEUR); elements.add(e);
        e = new Element("BUREAU 3", "piece", X_OFFSET + PIECE_W_GAUCHE + 150 + 3 * MURS_EPAISSEUR, Y_OFFSET + MURS_EPAISSEUR, 150 - MURS_EPAISSEUR, PIECE_H_HAUT); e.setCouleur(FOND_PIECE_COULEUR); elements.add(e);
        e = new Element("BUREAU 4", "piece", X_OFFSET + PIECE_W_GAUCHE + 300 + 4 * MURS_EPAISSEUR, Y_OFFSET + MURS_EPAISSEUR, 200 - MURS_EPAISSEUR, PIECE_H_HAUT); e.setCouleur(FOND_PIECE_COULEUR); elements.add(e);
        e = new Element("BUREAU 6", "piece", X_OFFSET + PIECE_W_GAUCHE + 2 * MURS_EPAISSEUR, Y_OFFSET + 560, 180, 100); e.setCouleur(FOND_PIECE_COULEUR); elements.add(e);
        e = new Element("BUREAU 5", "piece", X_OFFSET + PIECE_W_GAUCHE + 180 + 3 * MURS_EPAISSEUR, Y_OFFSET + 560, 310, 100); e.setCouleur(FOND_PIECE_COULEUR); elements.add(e);

        // Zone Technique (Escaliers)
        int TECH_X = X_OFFSET + 550;
        int TECH_Y = Y_OFFSET + 150;
        e = new Element("Zone Escalier", "piece", TECH_X, Y_OFFSET + 370, 200, 180); e.setCouleur(FOND_PIECE_COULEUR); elements.add(e);

        // --- WC FIXES ---
        e = new Element("WC Zone", "piece", TECH_X, TECH_Y, 200, 100); e.setCouleur(FOND_PIECE_COULEUR); elements.add(e);
        e = new Element("Mur WC", "mur", TECH_X + 130, TECH_Y, MURS_EPAISSEUR, 100); e.setCouleur(MUR_COULEUR); elements.add(e);
        e = new Element("WC 1", "wc", TECH_X + 140, TECH_Y + 10, 40, 20); e.setCouleur(DETAILS_TECHNIQUES_COULEUR); elements.add(e);
        e = new Element("WC 2", "wc", TECH_X + 140, TECH_Y + 60, 40, 20); e.setCouleur(DETAILS_TECHNIQUES_COULEUR); elements.add(e);
        e = new Element("Lavabo 1", "lavabo", TECH_X + 20, TECH_Y + 80, 40, 10); e.setCouleur(Color.DKGRAY); elements.add(e);
        e = new Element("Lavabo 2", "lavabo", TECH_X + 70, TECH_Y + 80, 40, 10); e.setCouleur(Color.DKGRAY); elements.add(e);
        e = new Element("P. WC", "porte", TECH_X, TECH_Y + 50, MURS_EPAISSEUR / 2, 25); e.setCouleur(PORTE_COULEUR); elements.add(e);

        // --- PORTES ET FENÊTRES FIXES (À insérer ici si vous les voulez dans le plan de base) ---
        int doorThickness = MURS_EPAISSEUR / 2;
        // Exemple: Porte Entrée (Ouest)
        e = new Element("P. Entrée", "porte", X_OFFSET, Y_OFFSET + 500, doorThickness, 50);
        e.setCouleur(PORTE_COULEUR);
        elements.add(e);
        // ... ajoutez les autres portes et fenêtres fixes si nécessaire.

        // ************************************************
        // ÉTAPE 2 : AJOUT DES ÉLÉMENTS DYNAMIQUES
        // ************************************************

        // --- A. GESTION DES CHAMBRES (Placées au centre en bas) ---
        int CHAMBRE_W = 150;
        int CHAMBRE_H = 150;
        int CHAMBRE_START_Y = 800; // Positionnée sous le plan de bureaux

        for (int i = 0; i < nbChambres; i++) {
            int row = i / 3;
            int col = i % 3;
            int chamberX = X_OFFSET + 50 + col * (CHAMBRE_W + 50);
            int chamberY = CHAMBRE_START_Y + row * (CHAMBRE_H + 50);

            // Ajout du mur de la chambre
            e = new Element("Chambre Mur " + (i+1), "mur", chamberX, chamberY, CHAMBRE_W, CHAMBRE_H);
            e.setCouleur(MUR_COULEUR);
            elements.add(e);

            // Ajout de la chambre (fond)
            e = new Element("CHAMBRE " + (i+1), "chambre", chamberX + MURS_EPAISSEUR, chamberY + MURS_EPAISSEUR, CHAMBRE_W - 2 * MURS_EPAISSEUR, CHAMBRE_H - 2 * MURS_EPAISSEUR);
            e.setCouleur(FOND_CHAMBRE_DYNAMIQUE);
            elements.add(e);

            // Ajout d'une porte de chambre
            e = new Element("P. Chambre " + (i+1), "porte", chamberX + CHAMBRE_W / 2 - 25, chamberY, 50, MURS_EPAISSEUR / 2);
            e.setCouleur(PORTE_COULEUR);
            elements.add(e);
        }

        // --- B. GESTION DES SALLES DE BAIN (SDB) ET WC DYNAMIQUES (Placées à droite du plan) ---
        int TECH_DYN_X = 750;
        int TECH_DYN_Y = Y_OFFSET;
        int ELEMENT_SIZE = 50;

        // Salles de Bain (SDB)
        for (int i = 0; i < nbSDB; i++) {
            int sdbY = TECH_DYN_Y + i * (ELEMENT_SIZE + 20);

            e = new Element("SDB " + (i+1), "sdb", TECH_DYN_X + 50, sdbY, 100, 100);
            e.setCouleur(Color.rgb(200, 200, 255)); // Bleu très clair
            elements.add(e);

            // Ajout d'une douche/baignoire
            e = new Element("Douche " + (i+1), "douche_symbole", TECH_DYN_X + 60, sdbY + 10, 80, 80);
            e.setCouleur(Color.GRAY);
            elements.add(e);
        }

        // WC supplémentaires (en plus des 2 WC fixes)
        // On place les WC supplémentaires après les SDB.
        TECH_DYN_Y += nbSDB * (ELEMENT_SIZE + 50) + 100;

        for (int i = 0; i < nbWC - 2; i++) { // nbWC - 2 car 2 WC sont déjà dans la zone fixe
            int wcY = TECH_DYN_Y + i * (ELEMENT_SIZE + 10);

            e = new Element("WC Supp. " + (i+1), "wc", TECH_DYN_X + 50, wcY, 50, 50);
            e.setCouleur(DETAILS_TECHNIQUES_COULEUR);
            elements.add(e);
        }

        // --- C. GESTION DES FENÊTRES DYNAMIQUES (Placées sur le Mur Ouest de la maison) ---
        int FENETRE_W = 60;
        int FENETRE_T = MURS_EPAISSEUR / 2;
        int FENETRE_START_Y = 100;

        for (int i = 0; i < nbFenetres; i++) {
            int fenetreY = FENETRE_START_Y + i * 150; // Place une fenêtre tous les 150 pixels

            // Fenêtre placée sur le mur Ouest (Mur X_OFFSET)
            e = new Element("Fen. Dyn. " + (i+1), "fenetre", X_OFFSET, fenetreY, FENETRE_T, FENETRE_W);
            e.setCouleur(FENETRE_COULEUR);
            elements.add(e);
        }

        invalidate(); // Redessine la vue avec les nouveaux éléments
    }

    /**
     * Nettoie le plan
     */
    public void clearPlan() {
        elements.clear();
        selectedElement = null;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        canvas.save();
        canvas.translate(offsetX, offsetY);
        canvas.scale(scaleFactor, scaleFactor);

        drawGrid(canvas);
        drawElements(canvas);

        canvas.restore();
    }

    private void drawGrid(Canvas canvas) {
        paint.setColor(Color.LTGRAY);
        paint.setStrokeWidth(1);
        int step = 50;
        // La grille doit couvrir la zone visible après translation/zoom
        for (int i = (int) (-offsetX / scaleFactor) * step; i < getWidth() / scaleFactor + (-offsetX / scaleFactor) * step + step; i += step) {
            canvas.drawLine(i, (int) (-offsetY / scaleFactor), i, getHeight() / scaleFactor + (int) (-offsetY / scaleFactor), paint);
        }
        for (int j = (int) (-offsetY / scaleFactor) * step; j < getHeight() / scaleFactor + (-offsetY / scaleFactor) * step + step; j += step) {
            canvas.drawLine((int) (-offsetX / scaleFactor), j, getWidth() / scaleFactor + (int) (-offsetX / scaleFactor), j, paint);
        }
    }

    /**
     * Dessine tous les éléments et gère les différentes formes (Rectangle/Cercle).
     */
    private void drawElements(Canvas canvas) {
        for (Element e : elements) {
            Paint p = new Paint();
            p.setColor(e.getCouleur());
            p.setStyle(Paint.Style.FILL);

            // --- Logique de dessin de forme ---
            if (e.getType() != null && e.getType().contains("Circulaire")) {
                // Pour un cercle, x et y sont le centre, rayon = largeur/2 (ou rayon si on utilise getRayon)
                int rayon = e.getRayon();
                float centerX = e.getX() + rayon;
                float centerY = e.getY() + rayon;
                canvas.drawCircle(centerX, centerY, rayon, p);

                // Contour du cercle
                Paint border = new Paint();
                border.setColor(e == selectedElement ? Color.RED : Color.BLACK);
                border.setStyle(Paint.Style.STROKE);
                border.setStrokeWidth(3);
                canvas.drawCircle(centerX, centerY, rayon, border);

            } else {
                // Logique pour les rectangles (y compris les murs/portes/fenêtres)
                RectF rect = new RectF(e.getX(), e.getY(), e.getX() + e.getLargeur(), e.getY() + e.getHauteur());
                canvas.drawRect(rect, p);

                // Contour du rectangle
                Paint border = new Paint();
                border.setColor(e == selectedElement ? Color.RED : Color.BLACK);
                border.setStyle(Paint.Style.STROKE);
                border.setStrokeWidth(3);
                canvas.drawRect(rect, border);
            }
            // ----------------------------------

            // Nom de l’élément
            Paint text = new Paint();
            text.setColor(Color.BLACK);
            text.setTextSize(24);
            canvas.drawText(e.getNom(), e.getX() + 10, e.getY() + 30, text);

            // Dessiner la poignée de redimensionnement si l'élément est sélectionné et n'est pas un élément de base (comme la maison)
            if (e == selectedElement && !e.getType().equals("maison")) {
                drawResizeHandle(canvas, e);
            }
        }
    }

    /**
     * Dessine la poignée de redimensionnement pour l'élément sélectionné.
     */
    private void drawResizeHandle(Canvas canvas, Element e) {
        float xMax, yMax;
        if (e.getType() != null && e.getType().contains("Circulaire")) {
            xMax = e.getX() + e.getRayon() * 2;
            yMax = e.getY() + e.getRayon() * 2;
        } else {
            xMax = e.getX() + e.getLargeur();
            yMax = e.getY() + e.getHauteur();
        }

        Paint handlePaint = new Paint();
        handlePaint.setColor(Color.BLUE);
        handlePaint.setStyle(Paint.Style.FILL);

        canvas.drawRect(
                xMax - RESIZE_HANDLE_SIZE,
                yMax - RESIZE_HANDLE_SIZE,
                xMax,
                yMax,
                handlePaint
        );
    }



    /**
     * Vérifie si le point de contact est sur la poignée de redimensionnement.
     */
    private boolean hitResizeHandle(Element e, float touchXGrid, float touchYGrid) {
        if (e == null || e.getType().equals("maison")) return false; // Ne pas redimensionner la maison principale

        float xMax, yMax;
        if (e.getType() != null && e.getType().contains("Circulaire")) {
            xMax = e.getX() + e.getRayon() * 2;
            yMax = e.getY() + e.getRayon() * 2;
        } else {
            xMax = e.getX() + e.getLargeur();
            yMax = e.getY() + e.getHauteur();
        }

        return touchXGrid >= (xMax - RESIZE_HANDLE_SIZE) && touchXGrid <= xMax &&
                touchYGrid >= (yMax - RESIZE_HANDLE_SIZE) && touchYGrid <= yMax;
    }


    @Override
    public boolean onTouchEvent(MotionEvent event) {
        scaleDetector.onTouchEvent(event);

        float x = event.getX();
        float y = event.getY();

        // Conversion des coordonnées de l'écran à la grille
        float touchXGrid = (x - offsetX) / scaleFactor;
        float touchYGrid = (y - offsetY) / scaleFactor;

        // Calcul de la différence depuis le dernier point de contact
        float dx = x - lastTouchX;
        float dy = y - lastTouchY;

        // Facteur de déplacement sur la grille (inversement proportionnel au zoom)
        float dxGrid = dx / scaleFactor;
        float dyGrid = dy / scaleFactor;

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                lastTouchX = x;
                lastTouchY = y;
                isDragging = false;
                isResizing = false; // Réinitialisation du redimensionnement

                // 1. Tente de sélectionner un élément ou la poignée de redimensionnement
                selectedElement = null;
                for (int i = elements.size() - 1; i >= 0; i--) {
                    Element e = elements.get(i);

                    // Vérifie si la poignée de redimensionnement est touchée
                    if (hitResizeHandle(e, touchXGrid, touchYGrid)) {
                        selectedElement = e;
                        isResizing = true;
                        break;
                    }

                    // Vérifie si l'élément est touché (si non redimensionnement)
                    if (e.contientPoint((int)touchXGrid, (int)touchYGrid)) {
                        selectedElement = e;
                        break;
                    }
                }

                // Si on est en mode dessin, on enregistre le point de départ
                if (drawingMode != null) {
                    // Si on est en mode dessin, on commence à dessiner
                    return true;
                }

                invalidate();
                return true;

            case MotionEvent.ACTION_MOVE:
                // Vérifie si c'est un glissement (dragging)
                if (Math.abs(dx) > 5 || Math.abs(dy) > 5) {
                    isDragging = true;
                }

                if (!scaleDetector.isInProgress()) {
                    if (selectedElement != null) {
                        if (isResizing) {
                            // ACTION 1a: REDIMENSIONNER L'ÉLÉMENT

                            // Nouvelle largeur/rayon basée sur la position de la poignée
                            float newWidth = touchXGrid - selectedElement.getX();
                            float newHeight = touchYGrid - selectedElement.getY();

                            if (selectedElement.getType() != null && selectedElement.getType().contains("Circulaire")) {
                                // Pour un cercle, la dimension est le rayon. On prend la plus petite dimension pour éviter l'ovale
                                int newRadius = (int) Math.max(Math.min(newWidth, newHeight) / 2, 10);
                                selectedElement.setLargeur(newRadius);
                            } else {
                                // Pour un rectangle
                                selectedElement.setLargeur((int) Math.max(newWidth, 10));
                                selectedElement.setHauteur((int) Math.max(newHeight, 10));
                            }

                        } else {
                            // ACTION 1b: DÉPLACER L'ÉLÉMENT SÉLECTIONNÉ
                            selectedElement.setX(selectedElement.getX() + (int)dxGrid);
                            selectedElement.setY(selectedElement.getY() + (int)dyGrid);
                        }

                    } else if (drawingMode == null) {
                        // ACTION 2: DÉPLACER LA TOILE (PANORAMIQUE)
                        offsetX += dx;
                        offsetY += dy;
                    }
                    invalidate();
                }

                lastTouchX = x;
                lastTouchY = y;
                return true;

            case MotionEvent.ACTION_UP:
                // 1. GESTION DE LA CRÉATION D'UN NOUVEL ÉLÉMENT
                if (drawingMode != null && !isDragging && selectedElement == null) {
                    // C'était un simple TAP en mode dessin, on crée un nouvel élément
                    int initialSize = 100;
                    String nomElement = drawingMode.contains("Circulaire") ? "Zone Circulaire" : "Nouvel Élément";

                    // Création de l'élément au point de clic
                    Element newElement = new Element(
                            nomElement,
                            drawingMode,
                            (int)touchXGrid - initialSize / 2,
                            (int)touchYGrid - initialSize / 2,
                            initialSize,
                            initialSize
                    );
                    elements.add(newElement);
                    selectedElement = newElement;

                    // Réinitialiser le mode de dessin après la création
                    drawingMode = null;
                }

                // 2. GESTION DE LA DÉSÉLECTION/FIN
                if (!isDragging && !isResizing && selectedElement != null) {
                    // Si c'était un TAP sans glissement ni redimensionnement, on garde la sélection
                } else if (!isDragging && !isResizing) {
                    // Désélectionner si on a cliqué dans le vide
                    selectedElement = null;
                }

                // Réinitialiser les drapeaux
                isDragging = false;
                isResizing = false;
                invalidate();
                return true;
        }

        return super.onTouchEvent(event);
    }

    /**
     * Correction : J'ai gardé le nom de classe interne cohérent (ScaleListener)
     */
    private class ScaleListener extends ScaleGestureDetector.SimpleOnScaleGestureListener {
        @Override
        public boolean onScale(ScaleGestureDetector detector) {
            scaleFactor *= detector.getScaleFactor();
            scaleFactor = Math.max(0.5f, Math.min(scaleFactor, 3.0f));
            invalidate();
            return true;
        }
    }


    // -----------------------------------------------------------------
    // --- NOUVELLES MÉTHODES PUBLIQUES POUR COPIER/COLLER ---
    // -----------------------------------------------------------------

    /**
     * Copie l'élément actuellement sélectionné dans la mémoire tampon.
     * Utilise la sérialisation pour créer une COPIE PROFONDE (deep copy) de l'objet Element.
     */
    public boolean copySelectedElement() {
        if (selectedElement != null) {
            try {
                // Utilisation de la sérialisation pour copier l'objet (Element implémente Serializable)
                // Cela garantit que la copie n'est pas juste une référence.
                copiedElement = deepCopyElement(selectedElement);
                return true;
            } catch (Exception e) {
                e.printStackTrace();
                copiedElement = null;
                return false;
            }
        }
        return false;
    }

    /**
     * Colle l'élément copié sur le plan, légèrement décalé.
     */
    public boolean pasteCopiedElement() {
        if (copiedElement != null) {
            try {
                // Créer une nouvelle COPIE PROFONDE pour l'élément collé (pour pouvoir coller plusieurs fois)
                Element newElement = deepCopyElement(copiedElement);

                // Décaler légèrement le nouvel élément pour qu'il ne soit pas exactement sur l'original
                int offset = 30;
                newElement.setX(newElement.getX() + offset);
                newElement.setY(newElement.getY() + offset);

                // Ajouter le nouvel élément à la liste et le sélectionner
                elements.add(newElement);
                selectedElement = newElement;

                // Mettre à jour la variable copiedElement pour qu'une nouvelle copie
                // puisse être faite à partir de cet élément pour un collage ultérieur
                copiedElement = deepCopyElement(newElement);

                invalidate();
                return true;
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }
        return false;
    }

    /**
     * Méthode utilitaire pour effectuer une copie profonde d'un objet Element sérialisable.
     */
    private Element deepCopyElement(Element original) throws Exception {
        // J'utilise les imports pour rendre le code plus propre
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(bos);
        oos.writeObject(original);
        oos.flush();
        oos.close();
        bos.close();

        byte[] byteData = bos.toByteArray();

        ByteArrayInputStream bais = new ByteArrayInputStream(byteData);
        ObjectInputStream ois = new ObjectInputStream(bais);
        Element copy = (Element) ois.readObject();
        ois.close();

        return copy;
    }

    // --- AUTRES MÉTHODES PUBLIQUES ---

    /**
     * Définit le mode de dessin actif (utilisé par MainActivity).
     */
    public void setDrawingMode(String mode) {
        this.drawingMode = mode;
        this.selectedElement = null;
    }

    public String getDrawingMode() {
        return this.drawingMode;
    }

    public Element getSelectedElement() { return selectedElement; }
    public List<Element> getElements() { return elements; }
    public  void  setElements(List<Element> elems) { elements.clear(); elements.addAll(elems); invalidate(); }
    public void removeElement(Element e) { elements.remove(e); selectedElement = null; invalidate(); }
}