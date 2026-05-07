package ch.epfl.javions;

import java.util.Arrays;
import java.util.HexFormat;
import java.util.Objects;

/**
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */

public final class ByteString {

    private byte[] bytes;
    private static HexFormat hf = HexFormat.of().withUpperCase();


    /**
     * constructeur public qui retourne une chaîne d'octets dont le contenu est celui du tableau passé en argument
     *
     * @param bytes
     */
    public ByteString(byte[] bytes) {
        this.bytes = bytes.clone();
    }

    /**
     * @param hexString : la représentation hexadécimale en String.
     * @return des sequences d'octet après conversion de leur representation textuelle.
     * @throws NumberFormatException    si la chaîne donnée n'est pas de longueur paire.
     * @throws IllegalArgumentException si la chaine contient un caractère qui n'est pas un chiffre hexadécimal
     *                                  (c'est la methode parseHex qui se charge de verifier cette condition).
     */
    public static ByteString ofHexadecimalString(String hexString) {

        if (hexString.length() % 2 != 0) {
            throw new NumberFormatException();
        }

        return new ByteString(hf.parseHex(hexString));
    }

    /**
     * @return la taille de la chaîne, le nombre d'octets qu'elle contient.
     */
    public int size() {
        return bytes.length;
    }


    /**
     * @param index : index.
     * @return l'octet interprété en non signé à l'index donné.
     * @throws IndexOutOfBoundsException si l'indice n'est pas valide.
     */
    public int byteAt(int index) {
        Objects.checkIndex(index, size());
        return Byte.toUnsignedInt(bytes[index]);
    }


    /**
     * @param fromIndex :l'index de depart(inclus).
     * @param toIndex   : l'index d'arriver(exclus).
     * @return les octets compris entre les index fromIndex et toIndex sous forme d'une valeur de type long(en non signé).
     * @throws IndexOutOfBoundsException si la plage décrite par fromIndex et toIndex n'est pas totalement comprise
     *                                   entre 0 et la taille de la chaîne
     * @throws IllegalArgumentException  si la différence entre toIndex et fromIndex n'est pas strictement
     *                                   inférieure au nombre d'octets contenus dans une valeur de type long
     */
    public long bytesInRange(int fromIndex, int toIndex) {

        int size = (toIndex - fromIndex) - 1;
        Objects.checkFromIndexSize(fromIndex, size, size());
        Preconditions.checkArgument(size < Long.BYTES);


        long result = 0;
        for (int i = fromIndex; i < toIndex; i++) {
            result = (result << Byte.SIZE) | byteAt(i);
        }

        return result;
    }


    /**
     * @param thatO : l'octet à comparer.
     * @return vrai ssi la valeur entrée est une instance de ByteString et que ses octets sont identiques à
     * ceux du récepteur
     */
    @Override
    public boolean equals(Object thatO) {
        if (thatO instanceof ByteString that) {
            return Arrays.equals(this.bytes, that.bytes);
        } else {
            return false;
        }
    }


    /**
     * @return la valeur retournée par la méthode hashCode de Arrays appliquée au tableau contenant les octets.
     */
    @Override
    public int hashCode() {
        return Arrays.hashCode(bytes);
    }


    /**
     * @return une représentation des octets de la chaîne en hexadécimal.
     */
    @Override
    public String toString() {
        return hf.formatHex(bytes);
    }

}
