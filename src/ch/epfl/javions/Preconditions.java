package ch.epfl.javions;

/**
 * classe qui facilite l'écriture de préconditions devant être satisfaites avant l'appel d'une méthode
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */

public final class Preconditions {

    private Preconditions() {
    }

    /**
     * lève l'exception IllegalArgumentException si son argument est faux, et ne fait rien sinon
     *
     * @param shouldBeTrue : l'expression booléenne.
     * @throws IllegalArgumentException : si le paramètre est faux.
     */
    public static void checkArgument(boolean shouldBeTrue) {
        if (!shouldBeTrue) {
            throw new IllegalArgumentException();
        }
    }

}
