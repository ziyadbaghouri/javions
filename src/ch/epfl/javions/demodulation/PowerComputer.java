package ch.epfl.javions.demodulation;


import ch.epfl.javions.Preconditions;

import java.io.IOException;
import java.io.InputStream;


/**
 * Classe qui représente un calculateur de puissance
 * c.-à-d. un objet capable de calculer les échantillons de puissance du signal à partir
 * des échantillons signés produits par un décodeur d'échantillons.
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */

public final class PowerComputer {
    private int[] lastEight = new int[8];
    private SamplesDecoder decoder;
    private short[] sampleTab;
    private int powerPlaced = 0;


    /**
     * @param stream    : Flot d'entrée donné.
     * @param batchSize : taille des lots à produire.
     * @throws IllegalArgumentException si la taille des lots n'est pas strctement positive et multiple de 8.
     */
    public PowerComputer(InputStream stream, int batchSize) {
        Preconditions.checkArgument(batchSize % 8 == 0 && batchSize > 0);
        decoder = new SamplesDecoder(stream, 2 * batchSize);
        sampleTab = new short[2 * batchSize];
    }


    /**
     * @param batch : tableau qui doit contenir l'ensemble des puissances.
     * @return le nombre de puisssance effectivement converti.
     * @throws IOException              en cas d'erreur entrée/sortie.
     * @throws IllegalArgumentException si la taille du tableau passé en argument n'est pas égale à la taille d'un lot.
     */
    public int readBatch(int[] batch) throws IOException {
        powerPlaced = 0;
        Preconditions.checkArgument(batch.length == sampleTab.length / 2);
        int decoded = decoder.readBatch(sampleTab);
        for (int i = 0; i <= ((decoded) / 2) - 1; i++) {
            batch[i] = powerCalculator(i);
            powerPlaced += 1;
        }
        return powerPlaced;
    }



    private int powerCalculator(int i) {
        for (int j = 2; j <= 6; j += 2) {
            lastEight[j - 2] = lastEight[j];
            lastEight[j - 1] = lastEight[j + 1];
        }
        lastEight[6] = sampleTab[2 * i];
        lastEight[7] = sampleTab[2 * i + 1];

        return (int) (Math.pow((lastEight[1] - lastEight[3] + lastEight[5] - lastEight[7]), 2)
                + Math.pow((lastEight[0] - lastEight[2] + lastEight[4] - lastEight[6]), 2));
    }
}
