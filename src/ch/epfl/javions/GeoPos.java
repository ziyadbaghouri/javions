package ch.epfl.javions;

/**
 * représente des coordonnées géographiques (couple de longitude/latitude).
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */

public record GeoPos(int longitudeT32, int latitudeT32) {

    /**
     * Vérifie que la valeur entrée, interprété comme une latitude, est valide.
     *
     * @param latitudeT32 : latitude exprimée en t32.
     * @return vrai ssi la valeur entrée est valide.
     */
    public static boolean isValidLatitudeT32(int latitudeT32) {
        return latitudeT32 >= Math.scalb(-1.0, 30) && latitudeT32 <= Math.scalb(1.0, 30);
    }


    /**
     * constructeur compact qui valide la latitude entrée
     *
     * @throws IllegalArgumentException si la latitude est invalide.
     */
    public GeoPos {
        Preconditions.checkArgument(isValidLatitudeT32((latitudeT32)));
    }


    /**
     * @return la valeur de la longitude en unité de base (Radian).
     */
    public double longitude() {
        return Units.convertFrom(longitudeT32, Units.Angle.T32);
    }


    /**
     * @return la valeur de la latitude en unité de base (Radian).
     */
    public double latitude() {
        return Units.convertFrom(latitudeT32, Units.Angle.T32);
    }


    /**
     * @return une representation textuelle a la position dans laquelle la longitude et la latitude sont données,
     * en degrés
     */
    @Override
    public String toString() {
        return "(" + Units.convert(longitudeT32, Units.Angle.T32, Units.Angle.DEGREE) + "°, " +
                     Units.convert(latitudeT32, Units.Angle.T32, Units.Angle.DEGREE) + "°)";
    }

}
