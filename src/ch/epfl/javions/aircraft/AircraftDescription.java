package ch.epfl.javions.aircraft;


import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;


/**
 * enregistrement qui désigne une description
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */


public record AircraftDescription(String string) {
    private static final Pattern test = Pattern.compile("[ABDGHLPRSTV-][0123468][EJPT-]");

    /**
     * Le constructeur compact de cet enregistrement valide la chaîne qui lui est passée.
     *
     * @param string : la chaîne contenant la représentation textuelle de la description.
     * @throws IllegalArgumentException si la representation n'est pas une description valide.
     */
    public AircraftDescription {
        Preconditions.checkArgument(test.matcher(string).matches() || string.isEmpty());
    }
}
