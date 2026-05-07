package ch.epfl.javions.aircraft;

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;

/**
 * enregistrement qui représente une adresse OACI
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */

public record IcaoAddress(String string) {
    private static final Pattern test = Pattern.compile("[0-9A-F]{6}");

    /**
     * Le constructeur compact de cet enregistrement valide la chaîne qui lui est passée.
     *
     * @param string : la chaîne contenant la représentation textuelle de l'adresse OACI.
     * @throws IllegalArgumentException si la representation n'est pas une adresse OACI valide.
     */
    public IcaoAddress {
        Preconditions.checkArgument(test.matcher(string).matches());
    }

}
