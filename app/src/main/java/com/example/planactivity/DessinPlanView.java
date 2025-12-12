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

import java.util.ArrayList;
import java.util.List;

public class DessinPlanView extends View {

    // --- Constantes de Mode de Dessin ---
    public static final String MODE_SELECT = null;
    public static final String LINE = "Line";
    public static final String RECTANGLE = "Rectangle";
    public static final String BEDROOM = "Bedroom";
    public static final String LIVING = "Living";
    public static final String KITCHEN = "Kitchen";
    public static final String BATHROOM = "Bathroom";
    public static final String CIRCLE = "Circle";

    private List<Element2> elements = new ArrayList<>();
    private Paint paint = new Paint(); // Peinture par défaut pour la grille
    private Element2 selectedElement;

    // État du mode de dessin (MODE_SELECT pour sélection/déplacement)
    private String drawingMode = MODE_SELECT;

    // Zoom et Déplacement
    private float scaleFactor = 1f;
    private ScaleGestureDetector scaleDetector;
    private float offsetX = 0f, offsetY = 0f;
    private float lastTouchX, lastTouchY;
    private boolean isDragging = false;
    private boolean isResizing = false;
    private static final int RESIZE_HANDLE_SIZE = 40; // En pixels écran

    // Coordonnées de départ pour le dessin de nouveaux éléments (coordonnées Grille)
    private int startDrawX = -1, startDrawY = -1;

    // --- Outils de dessin réutilisables ---
    private Paint elementPaint = new Paint();
    private Paint borderPaint = new Paint();
    private Paint textPaint = new Paint();
    private Paint resizePaint = new Paint();

    public DessinPlanView(Context context, AttributeSet attrs) {
        super(context, attrs);

        // Initialisation de la détection de zoom
        scaleDetector = new ScaleGestureDetector(context, new ScaleListener());

        // Initialisation des outils de dessin
        elementPaint.setStyle(Paint.Style.FILL);

        textPaint.setColor(Color.BLACK);

        resizePaint.setColor(Color.BLUE);
        resizePaint.setStyle(Paint.Style.FILL);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        canvas.save();
        // Appliquer la transformation pour le panoramique et le zoom
        canvas.translate(offsetX, offsetY);
        canvas.scale(scaleFactor, scaleFactor);

        drawGrid(canvas);
        drawElements(canvas);

        canvas.restore();
    }

    private void drawGrid(Canvas canvas) {
        // ... (Logique drawGrid inchangée) ...
        paint.setColor(Color.LTGRAY);
        // L'épaisseur de la ligne doit être ajustée pour rester constante à l'écran
        paint.setStrokeWidth(1 / scaleFactor);
        int step = 50;

        // Calculer l'origine de la grille visible (coordonnées de la grille)
        float startX = ((-offsetX) / scaleFactor);
        float startY = ((-offsetY) / scaleFactor);

        // Trouver le premier multiple de 'step' qui est visible
        int gridStartX = (int) (Math.floor(startX / step) * step);
        int gridStartY = (int) (Math.floor(startY / step) * step);

        // Déterminer la zone de dessin visible (coordonnées de la grille)
        float viewWidthGrid = getWidth() / scaleFactor;
        float viewHeightGrid = getHeight() / scaleFactor;

        // Dessiner les lignes verticales
        for (int i = gridStartX; i < startX + viewWidthGrid; i += step)
            // Les lignes doivent s'étendre sur toute la hauteur de la vue visible
            canvas.drawLine(i, startY, i, startY + viewHeightGrid, paint);

        // Dessiner les lignes horizontales
        for (int j = gridStartY; j < startY + viewHeightGrid; j += step)
            // Les lignes doivent s'étendre sur toute la largeur de la vue visible
            canvas.drawLine(startX, j, startX + viewWidthGrid, j, paint);
    }

    private void drawElements(Canvas canvas) {
        for (Element2 e : elements) {

            // --- Configuration des outils ---
            elementPaint.setColor(e.getCouleur()); // Couleur principale

            borderPaint.setColor(e == selectedElement ? Color.RED : Color.BLACK); // Bordure
            borderPaint.setStyle(Paint.Style.STROKE);
            // Ajustement de l'épaisseur du trait au zoom
            borderPaint.setStrokeWidth(e == selectedElement ? 5 / scaleFactor : 3 / scaleFactor);

            textPaint.setTextSize(24 / scaleFactor); // Texte

            // --- Dessin de la forme ---
            if (e.getType().equals(CIRCLE)) {
                int radius = e.getLargeur(); // On utilise Largeur pour stocker le rayon
                canvas.drawCircle(e.getX(), e.getY(), radius, elementPaint);
                canvas.drawCircle(e.getX(), e.getY(), radius, borderPaint);

                // Texte
                canvas.drawText(e.getNom(), e.getX() + radius + 10, e.getY() + 30, textPaint);

            } else if (e.getType().equals(LINE)) {
                // Pour une ligne, X, Y est le point de départ, Largeur, Hauteur est le point d'arrivée
                canvas.drawLine(e.getX(), e.getY(), e.getLargeur(), e.getHauteur(), borderPaint);
                // Le texte peut être dessiné près du milieu ou ignoré selon le cas.
                canvas.drawText(e.getNom(), e.getX() + 10, e.getY() + 30, textPaint);
            }
            else {
                // Rectangle (inclut "Rectangle", "Maison", "Chambre", "Porte", etc.)
                RectF rect = new RectF(e.getX(), e.getY(), e.getX() + e.getLargeur(), e.getY() + e.getHauteur());
                canvas.drawRect(rect, elementPaint);
                canvas.drawRect(rect, borderPaint);

                // Texte
                canvas.drawText(e.getNom(), e.getX() + 10, e.getY() + 30, textPaint);
            }

            // --- Dessiner la poignée de redimensionnement si sélectionné ---
            // On ne permet pas le redimensionnement de la LIGNE (pour l'instant), PORTE, FENETRE
            if (e == selectedElement && !e.getType().equals(LINE) && !e.getType().equals("Porte") && !e.getType().equals("Fenetre")) {

                int handleX, handleY;
                if (e.getType().equals(CIRCLE)) {
                    // Poignée pour le cercle : sur le bord droit
                    handleX = e.getX() + e.getLargeur();
                    handleY = e.getY();
                } else {
                    // Poignée pour le rectangle : coin bas-droit
                    handleX = e.getX() + e.getLargeur();
                    handleY = e.getY() + e.getHauteur();
                }

                float handleSize = RESIZE_HANDLE_SIZE / scaleFactor;
                float halfHandleSize = handleSize / 2;

                canvas.drawRect(handleX - halfHandleSize,
                        handleY - halfHandleSize,
                        handleX + halfHandleSize,
                        handleY + halfHandleSize,
                        resizePaint);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        // Toujours gérer d'abord le geste d'échelle
        scaleDetector.onTouchEvent(event);

        float x = event.getX();
        float y = event.getY();

        // Conversion des coordonnées de l'écran à la grille
        final float touchXGrid = (x - offsetX) / scaleFactor;
        final float touchYGrid = (y - offsetY) / scaleFactor;

        // Calcul de la différence depuis le dernier point de contact
        float dx = x - lastTouchX;
        float dy = y - lastTouchY;
        float dxGrid = dx / scaleFactor;
        float dyGrid = dy / scaleFactor;

        // La zone de détection de la poignée de redimensionnement
        RectF resizeHandleArea = null;
        float resizeHandleSizeGrid = RESIZE_HANDLE_SIZE / scaleFactor;
        float halfResizeHandleSizeGrid = resizeHandleSizeGrid / 2;

        if (selectedElement != null && !selectedElement.getType().equals(LINE) && !selectedElement.getType().equals("Porte") && !selectedElement.getType().equals("Fenetre")) {
            int handleX, handleY;
            if (selectedElement.getType().equals(CIRCLE)) {
                handleX = selectedElement.getX() + selectedElement.getLargeur(); // Largeur stocke le rayon
                handleY = selectedElement.getY();
            } else {
                handleX = selectedElement.getX() + selectedElement.getLargeur();
                handleY = selectedElement.getY() + selectedElement.getHauteur();
            }

            // Créer la zone de détection
            resizeHandleArea = new RectF(handleX - halfResizeHandleSizeGrid, handleY - halfResizeHandleSizeGrid,
                    handleX + halfResizeHandleSizeGrid, handleY + halfResizeHandleSizeGrid);
        }


        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                lastTouchX = x;
                lastTouchY = y;
                isDragging = false;
                isResizing = false;

                if (drawingMode != MODE_SELECT) {
                    // Si on est en mode dessin (Ligne, Rectangle, Chambre, etc.), on enregistre le point de départ
                    startDrawX = (int)touchXGrid;
                    startDrawY = (int)touchYGrid;
                } else {
                    // 1. Détecter si on clique sur la poignée de redimensionnement
                    if (selectedElement != null && resizeHandleArea != null
                            && resizeHandleArea.contains(touchXGrid, touchYGrid)) {
                        isResizing = true;
                    }

                    // 2. Tenter de sélectionner un nouvel élément ou de commencer le panoramique
                    else {
                        // Tenter de sélectionner un élément (le plus récent en premier)
                        Element2 previouslySelected = selectedElement;
                        selectedElement = null;
                        for (int i = elements.size() - 1; i >= 0; i--) {
                            Element2 e = elements.get(i);
                            if (e.contientPoint((int)touchXGrid, (int)touchYGrid)) {
                                selectedElement = e;
                                break;
                            }
                        }
                        // Si un élément est sélectionné, on le déplace (isDragging devient true à ACTION_MOVE)
                        // Si aucun n'est sélectionné, on fera un panoramique (isDragging devient true à ACTION_MOVE)
                    }
                }
                invalidate();
                return true;

            case MotionEvent.ACTION_MOVE:
                // Si l'échelle est en cours, on ne fait rien d'autre (le ScaleDetector gère invalidate)
                if (scaleDetector.isInProgress()) {
                    return true;
                }

                // Détecter un mouvement suffisant pour le glissement/déplacement
                if (Math.abs(dx) > 5 || Math.abs(dy) > 5) {
                    isDragging = true;
                }

                if (isResizing && selectedElement != null) {
                    // ACTION 1: REDIMENSIONNER L'ÉLÉMENT SÉLECTIONNÉ
                    if (selectedElement.getType().equals(CIRCLE)) {
                        int centerX = selectedElement.getX();
                        int centerY = selectedElement.getY();
                        // Rayon = distance entre le centre et le point de contact
                        int radius = (int) Math.sqrt(Math.pow(touchXGrid - centerX, 2) + Math.pow(touchYGrid - centerY, 2));
                        // Largeur stocke le rayon
                        selectedElement.setLargeur(Math.max(20, radius));

                    } else { // Rectangles et autres
                        selectedElement.setLargeur(Math.max(20, (int)(touchXGrid - selectedElement.getX())));
                        selectedElement.setHauteur(Math.max(20, (int)(touchYGrid - selectedElement.getY())));
                    }

                } else if (selectedElement != null && drawingMode == MODE_SELECT && isDragging) {
                    // ACTION 2: DÉPLACER L'ÉLÉMENT SÉLECTIONNÉ
                    selectedElement.setX(selectedElement.getX() + (int)dxGrid);
                    selectedElement.setY(selectedElement.getY() + (int)dyGrid);

                } else if (selectedElement == null && drawingMode == MODE_SELECT) {
                    // ACTION 3: DÉPLACER LA TOILE (PANORAMIQUE)
                    offsetX += dx;
                    offsetY += dy;

                } else if (drawingMode != MODE_SELECT) {
                    // ACTION 4: PRÉ-VISUALISER LE NOUVEL ÉLÉMENT EN COURS DE DESSIN (pourrait être implémenté ici)
                    // Pour l'instant, on n'a pas de pré-visualisation dynamique, mais on met à jour le lastTouch pour le panoramique si le dessin n'est pas actif
                }

                invalidate();
                lastTouchX = x;
                lastTouchY = y;
                return true;

            case MotionEvent.ACTION_UP:
                // Si on était en mode dessin (Ligne, Rectangle, etc.), on crée l'élément
                if (drawingMode != MODE_SELECT && startDrawX != -1) {
                    // S'assurer d'avoir un mouvement minimum pour créer un élément
                    if (Math.abs(touchXGrid - startDrawX) > 10 || Math.abs(touchYGrid - startDrawY) > 10) {
                        creerNouvelElement(touchXGrid, touchYGrid);
                    }
                }

                // Si on a relâché sans avoir bougé (ni glissé, ni redimensionné) en mode sélection, on désélectionne
                if (!isDragging && !isResizing && drawingMode == MODE_SELECT) {
                    // On ne désélectionne que si le tapotement est en dehors de l'élément sélectionné actuel
                    if (selectedElement != null && !selectedElement.contientPoint((int)touchXGrid, (int)touchYGrid)) {
                        selectedElement = null;
                        invalidate();
                    }
                }

                // Réinitialiser les états
                startDrawX = -1;
                startDrawY = -1;
                isDragging = false;
                isResizing = false;
                return true;
        }

        return super.onTouchEvent(event);
    }

    // Logique de création de l'élément au relâchement
    private void creerNouvelElement(float endX, float endY) {
        // Pour les rectangles (y compris chambre, cuisine, etc.)
        int x = Math.min(startDrawX, (int)endX);
        int y = Math.min(startDrawY, (int)endY);
        int width = Math.abs(startDrawX - (int)endX);
        int height = Math.abs(startDrawY - (int)endY);

        Element2 newElement = null;

        if (drawingMode.equals(LINE)) {
            // Pour la ligne, X, Y est le point de départ, Largeur, Hauteur est le point d'arrivée
            newElement = new Element2("Ligne", LINE, startDrawX, startDrawY, (int)endX, (int)endY);
            newElement.setCouleur(Color.BLACK);

        } else if (drawingMode.equals(RECTANGLE) || drawingMode.equals(BEDROOM) || drawingMode.equals(LIVING) || drawingMode.equals(KITCHEN) || drawingMode.equals(BATHROOM)) {

            // On peut définir des couleurs par défaut différentes ici pour chaque type
            int color = Color.parseColor("#CCCCCC"); // Gris par défaut
            String nom = "Nouvel Élément";

            if (drawingMode.equals(BEDROOM)) { color = Color.parseColor("#ADD8E6"); nom = "Chambre"; } // Bleu clair
            else if (drawingMode.equals(LIVING)) { color = Color.parseColor("#90EE90"); nom = "Salon"; } // Vert clair
            else if (drawingMode.equals(KITCHEN)) { color = Color.parseColor("#FFFFE0"); nom = "Cuisine"; } // Jaune clair
            else if (drawingMode.equals(BATHROOM)) { color = Color.parseColor("#E6E6FA"); nom = "SDB"; } // Lavande
            else { nom = "Rectangle"; }

            newElement = new Element2(nom, drawingMode, x, y, width, height);
            newElement.setCouleur(color);

        } else if (drawingMode.equals(CIRCLE)) {
            int centerX = startDrawX;
            int centerY = startDrawY;
            int radius = (int) Math.sqrt(Math.pow(endX - centerX, 2) + Math.pow(endY - centerY, 2));

            if (radius > 10) {
                // Pour le cercle, X, Y est le centre, Largeur stocke le rayon
                newElement = new Element2("Cercle", CIRCLE, centerX, centerY, radius, 0);
                newElement.setCouleur(Color.parseColor("#F08080")); // Corail clair
            }
        }

        if (newElement != null) {
            elements.add(newElement);
            selectedElement = newElement;
        }

        invalidate();
    }


    private class ScaleListener extends ScaleGestureDetector.SimpleOnScaleGestureListener {
        @Override
        public boolean onScale(ScaleGestureDetector detector) {
            scaleFactor *= detector.getScaleFactor();
            // Limiter le zoom
            scaleFactor = Math.max(0.5f, Math.min(scaleFactor, 5.0f));
            invalidate();
            return true;
        }
    }

    // --- Méthodes publiques pour l'Activity ---
    public void setDrawingMode(String mode) {
        // Gère le passage à null pour le mode sélection
        this.drawingMode = (mode == null) ? MODE_SELECT : mode;
        this.selectedElement = null; // Désélectionne lors du changement de mode
        invalidate();
    }
    // ... (autres accesseurs inchangés) ...
    public String getDrawingMode() { return drawingMode; }
    public Element2 getSelectedElement() { return selectedElement; }
    public void setSelectedElement(Element2 e) { this.selectedElement = e; invalidate(); }
    public void removeElement(Element2 e) { elements.remove(e); selectedElement = null; invalidate(); }
    public List<Element2> getElements() { return elements; }
    public void setElements(List<Element2> elems) { elements.clear(); elements.addAll(elems); invalidate(); }
    public void clearPlan() { elements.clear(); selectedElement = null; invalidate(); }
}