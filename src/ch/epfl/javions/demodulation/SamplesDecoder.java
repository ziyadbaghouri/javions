package ch.epfl.javions.demodulation;


import ch.epfl.javions.Preconditions;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;


/**
 * Classe qui représente un décodeur d'échantillons
 * c.-à-d. un objet capable de transformer les octets provenant de la AirSpy en des échantillons de 12 bits signés.
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */

public final class SamplesDecoder {
    private int count = 0;
    private byte[] bytes;
    private InputStream flot;


    /**
     * @param stream    : Flot d'entrée donné.
     * @param batchSize : taille des lots à produire.
     * @throws IllegalArgumentException si la taille des lots n'est pas strctement positive.
     * @throws NullPointerException     si le flot est nul.
     */
    public SamplesDecoder(InputStream stream, int batchSize) {
        Preconditions.checkArgument(batchSize > 0);
        Objects.requireNonNull(stream);
        bytes = new byte[2 * batchSize];
        flot = stream;
    }


    /**
     * @param batch : tableau qui doit contenir l'ensemble des echantillions.
     * @return le nombre d'échantillons effectivement converti.
     * @throws IOException              en cas d'erreur entrée/sortie.
     * @throws NullPointerException     si le flot est nul.
     * @throws IllegalArgumentException si la taille du tableau passé en argument n'est pas égale à la taille d'un lot.
     */
    public int readBatch(short[] batch) throws IOException {
        count = 0;
        Preconditions.checkArgument(batch.length == bytes.length / 2);
        int read = flot.readNBytes(bytes, 0, bytes.length);
        for (int i = 0; i < read; i += 2) {
            int sequence = Byte.toUnsignedInt(bytes[i]);
            sequence = sequence | (Byte.toUnsignedInt(bytes[i + 1]) << Byte.SIZE);
            batch[i / 2] = (short) (sequence - (1 << 11));
            count += 1;
        }
        return count;
    }
}
