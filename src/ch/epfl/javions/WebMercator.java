package ch.epfl.javions;

/**
 * classe contenant des méthodes permettant de projeter des coordonnées géographiques selon la projection WebMercator.
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */


public class WebMercator {

    private WebMercator() {
    }

    /**
     * @param zoomLevel : niveau de zoom souhaité.
     * @param longitude : longitude exprimée en radians.
     * @return la coordonnée x correspondant à la longitude donnée (en radians) au niveau de zoom donné.
     */
    public static double x(int zoomLevel, double longitude) {
        return Math.scalb(Units.convertTo(longitude, Units.Angle.TURN) + 0.5,
                8 + zoomLevel);
    }


    /**
     * @param zoomLevel : niveau de zoom souhaité.
     * @param latitude  : latitude exprimée en radians.
     * @return la coordonnée y correspondant à la latitude donnée (en radians) au niveau de zoom donné.
     */
    public static double y(int zoomLevel, double latitude) {
        return Math.scalb(0.5 - Units.convertTo(Math2.asinh(Math.tan(latitude)), Units.Angle.TURN),
                8 + zoomLevel);
    }
}


