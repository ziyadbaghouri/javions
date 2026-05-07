package ch.epfl.javions.aircraft;

/**
 * type énuméré qui représente la catégorie de turbulence de sillage d'un aéronef avec quatre valeurs :
 * LIGHT,MEDIUM,HEAVY,UNKNOWN;
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */

public enum WakeTurbulenceCategory {
    LIGHT, MEDIUM, HEAVY, UNKNOWN;


    /**
     * @param s : Valeur textuelle (String) donnée.
     * @return la catégorie de turbulence correspondant à la valeur textuelle entrée.
     */
    public static WakeTurbulenceCategory of(String s) {
        return switch (s) {
            case "L" -> LIGHT;
            case "M" -> MEDIUM;
            case "H" -> HEAVY;
            default -> UNKNOWN;
        };
    }
}

