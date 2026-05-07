package ch.epfl.javions.gui;


import ch.epfl.javions.Math2;
import ch.epfl.javions.Preconditions;
import javafx.beans.property.*;


/**
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */


/**
 * Cette classe représente les paramètres de la portion de la carte visible dans l'interface graphique.
 */
public final class MapParameters {

    private final IntegerProperty zoom;
    private final DoubleProperty minX;
    private final DoubleProperty minY;

    private static final int MIN_ZOOM = 6;
    private static final int MAX_ZOOM = 19;


    /**
     *
     * @param zoom le niveau de zoom.
     * @param minX la coordonnée x du coin haut-gauche de la portion visible de la carte.
     * @param minY la coordonnée y du coin haut-gauche de la portion visible de la carte.
     */
    public MapParameters(int zoom, double minX, double minY){
        Preconditions.checkArgument(MIN_ZOOM <= zoom && zoom<= MAX_ZOOM);

        this.zoom = new SimpleIntegerProperty(zoom);
        this.minX = new SimpleDoubleProperty(minX);
        this.minY = new SimpleDoubleProperty(minY);

    }


    /**
     * La méthode zoomProperty() retourne une ReadOnlyIntegerProperty représentant la propriété de zoom.
     * Cette propriété ne peut être modifiée que par la classe elle-même.
     *
     * @return la propriété de zoom de type ReadOnlyIntegerProperty
     */
    public ReadOnlyIntegerProperty zoomProperty(){
        return zoom;
    }


    /**
     * La méthode minXProperty() retourne une ReadOnlyDoubleProperty représentant la propriété minX.
     * Cette propriété ne peut être modifiée que par la classe elle-même.
     *
     * @return la propriété minX de type ReadOnlyDoubleProperty
     */
    public ReadOnlyDoubleProperty minXProperty(){
        return minX;
    }


    /**
     * La méthode minXProperty() retourne une ReadOnlyDoubleProperty représentant la propriété minY.
     * Cette propriété ne peut être modifiée que par la classe elle-même.
     *
     * @return la propriété minY de type ReadOnlyDoubleProperty
     */
    public ReadOnlyDoubleProperty minYProperty(){
        return minY;
    }


    /**
     * La méthode minYProperty() retourne une ReadOnlyDoubleProperty représentant la propriété minY.
     * Cette propriété ne peut être modifiée que par la classe elle-même.
     *
     * @return la propriété minY de type ReadOnlyDoubleProperty
     */
    public int getZoom(){
        return zoom.get();
    }


    /**
     * La méthode getMinX() retourne la valeur actuelle de la propriété minX.
     *
     * @return la valeur actuelle de la propriété minX de type double
     */
    public double getMinX(){
        return minX.get();
    }


    /**
     * La méthode getMinY() retourne la valeur actuelle de la propriété minY.
     *
     * @return la valeur actuelle de la propriété minY de type double
     */
    public double getMinY(){
        return minY.get();
    }


    /**
     * La méthode scroll déplace la vue en ajustant les propriétés minX et minY.
     *
     * @param x la quantité de déplacement horizontal de type double
     * @param y la quantité de déplacement vertical de type double
     */
    public void scroll(double x, double y){
        double newMinX = getMinX() + x;
        double newMinY = getMinY() + y;

        minX.set(newMinX);
        minY.set(newMinY);
    }


    /**
     *
     * @param changeZoom la difference de niveau de zoom.
     */

    public void changeZoomLevel(int changeZoom){

        int oldZoomLevel = getZoom();
        int newZoomLevel = Math2.clamp(MIN_ZOOM, oldZoomLevel + changeZoom , MAX_ZOOM);
        zoom.set(newZoomLevel);

        int change = newZoomLevel - oldZoomLevel;

        double newMinX = getMinX() * Math.pow(2, change);
        double newMinY = getMinY() * Math.pow(2, change);


        minX.set(newMinX);
        minY.set(newMinY);

    }

}