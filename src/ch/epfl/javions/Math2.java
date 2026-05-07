package ch.epfl.javions;

/**
 * classe offrant des méthodes permettant d'effectuer certains calculs mathématiques.
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */


public final class Math2 {

    private Math2() {
    }

    /**
     * Limite la valeur v à l'intervalle allant de min à max.
     *
     * @param max : borne supérieure de l'intervalle.
     * @param min : borne inférieure de l'intervalle.
     * @throws IllegalArgumentException : si l'intervalle donné n'est pas valide.
     */
    public static int clamp(int min, int v, int max) {
        if (v < min) {
            return min;
        } else {
            return Math.min(v, max);
        }
    }


    /**
     * Permet d'obtenir un sinus hyperbolique réciproque
     *
     * @param x : nombre dont on cherche le sinus hyperbolique réciproque
     * @return la valeur du sinus hyperbolique réciproque pour le x entré.
     */
    public static double asinh(double x) {
        return Math.log( x + Math.sqrt( 1 + Math.pow(x, 2.0) ) );
    }
}
