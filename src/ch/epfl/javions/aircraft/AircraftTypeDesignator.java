package ch.epfl.javions.aircraft;

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;

/**
 * enregistrement qui représente un indicateur de type
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */


public record AircraftTypeDesignator(String string) {
    private static final Pattern test = Pattern.compile("[A-Z0-9]{2,4}");


    /**
     * Le constructeur compact de cet enregistrement valide la chaîne qui lui est passée.
     *
     * @param string : la chaîne contenant la représentation textuelle de l'indication du type.
     * @throws IllegalArgumentException si la representation n'est pas une indication du type valide.
     */
    public AircraftTypeDesignator {
        Preconditions.checkArgument(test.matcher(string).matches() || string.isEmpty());
    }
}
