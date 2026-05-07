package ch.epfl.javions.aircraft;


import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;

/**
 * enregistrement qui représente une immatriculation
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */

public record AircraftRegistration(String string) {
    private static final Pattern test = Pattern.compile("[A-Z0-9 .?/_+-]+");

    /**
     * Le constructeur compact de cet enregistrement valide la chaîne qui lui est passée.
     *
     * @param string : la chaîne contenant la représentation textuelle de l'immatriculation.
     * @throws IllegalArgumentException si la representation n'est pas une immatriculation valide.
     */
    public AircraftRegistration {
        Preconditions.checkArgument(test.matcher(string).matches());
    }


}
