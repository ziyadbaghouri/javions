package ch.epfl.javions;

import java.util.Objects;

/**
 * classe contenant des méthodes permettant d'extraire un sous-ensemble des 64 bits d'une valeur de type long.
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */
public class Bits {

    private Bits() {
    }


    /**
     * Extrait un sous ensemble de bits de la valeur value, de longueur size, commençant à l'indice start.
     *
     * @param value : valeur de type long.
     * @param start : l'index de depart.
     * @param size  : longueur de l'ensemble souhaité.
     * @return la valeur non signée de longueur size bits commençant au bit d'index start.
     * @throws IllegalArgumentException  si la taille n'est pas valide
     * @throws IndexOutOfBoundsException si la plage décrite par start et size n'est pas valide.
     */
    public static int extractUInt(long value, int start, int size) {
        Preconditions.checkArgument(size > 0 && size < Integer.SIZE);
        Objects.checkFromIndexSize(start, size, Long.SIZE);

        long mask = (1L << size) - 1;
        return (int) (value >>> start & mask);
    }


    /**
     * @param value : valeur de type long.
     * @param index : indice du bit souhaité.
     * @return vrai ssi le bit de value, d'index donné, vaut 1.
     * @throws IndexOutOfBoundsException si l'indice entré n'est pas valide.
     */
    public static boolean testBit(long value, int index) {
        Objects.checkIndex(index, Long.SIZE);

        return (value >> index & 1L) == 1;
    }
}
