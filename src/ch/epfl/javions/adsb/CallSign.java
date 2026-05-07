package ch.epfl.javions.adsb;

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;

/**
 * enregistrement qui représente l'indicatif (call sign) d'un aéronef
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */


public record CallSign(String string) {
    private static final Pattern test = Pattern.compile("[A-Z0-9 ]{0,8}+");


    /**
     * Le constructeur compact de cet enregistrement valide la chaîne qui lui est passée.
     *
     * @param string : la chaîne contenant la représentation textuelle de l'indicatif.
     * @throws IllegalArgumentException si la representation n'est pas un indicatif valide.
     */
    public CallSign {
        Preconditions.checkArgument((test.matcher(string).matches() || string.isEmpty()));
    }
}
