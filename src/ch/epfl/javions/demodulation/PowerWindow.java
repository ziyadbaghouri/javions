package ch.epfl.javions.demodulation;


import ch.epfl.javions.Preconditions;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;


/**
 * Classe qui représente une fenêtre de taille fixe sur une séquence d'échantillons de puissance
 * produits par un calculateur de puissance
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */


public final class PowerWindow {
    private final int windowSize;
    private PowerComputer powerComputer;
    private long position = 0;
    private int[] tab_1 = new int[(1 << 16)];
    private int[] tab_2 = new int[(1 << 16)];
    private int echNumber;
    private int TabFullIndex = 0;


    /**
     * @param stream     : Flot d'entrée donné.
     * @param windowSize : taille de la fenêtre.
     * @throws IOException              en cas d'erreur entrée/sortie.
     * @throws IllegalArgumentException si la taille de la fenêtre donnée n'est pas comprise entre 0 (exclu) et 216 (inclus).
     */
    public PowerWindow(InputStream stream, int windowSize) throws IOException {
        Preconditions.checkArgument(windowSize > 0 && windowSize <= Math.pow(2, 16));
        this.windowSize = windowSize;
        powerComputer = new PowerComputer(stream, (1 << 16));
        echNumber = powerComputer.readBatch(tab_1);
        if (echNumber != (1 << 16)) {
            TabFullIndex = 1;
        }
    }


    /**
     * @return la taille de la fenêtre.
     */
    public int size() {
        return windowSize;
    }


    /**
     * @return la position actuelle de la fenêtre par rapport au début du flot de valeurs de puissance
     * qui vaut initialement 0
     */
    public long position() {
        return position;
    }


    /**
     * @return vrai ssi la fenêtre est pleine, c.-à-d. qu'elle contient autant d'échantillons que sa taille,
     * cela est toujours vrai, sauf lorsque la fin du flot d'échantillons a été atteinte,
     * et que la fenêtre la dépasse
     */
    public boolean isFull() {
        long lastIndexWindow = windowSize + (position % (1 << 16)) - 1;
        if (echNumber != (1 << 16) && TabFullIndex == 1) {
            return lastIndexWindow <= echNumber - 1;
        } else if (echNumber != (1 << 16) && TabFullIndex == 2) {
            long index = windowSize + (position % (1 << 16)) - (1 << 16);
            return index <= echNumber;
        } else {
            return true;
        }
    }


    /**
     * @param i: l'index donné de la fenêtre.
     * @return l'échantillon de puissance à l'index donné de la fenêtre.
     * @throws IndexOutOfBoundsException si cet index n'est pas compris entre 0 (inclus) et la taille de la fenêtre (exclu).
     */
    public int get(int i) {
        Objects.checkIndex(i, size());

        long lastIndexWindow = windowSize + (position % (1 << 16)) - 1;
        if (lastIndexWindow < (1 << 16)) {
            return tab_1[(int) (position % (1 << 16) + i)];
        } else {
            long index = i + (position % (1 << 16));
            if (index < (1 << 16)) {
                return tab_1[(int) index];
            } else {
                return tab_2[(int) (index - (1 << 16))];
            }
        }
    }


    /**
     * avance la fenêtre d'un échantillon.
     *
     * @throws IOException en cas d'erreur entrée/sortie.
     */
    public void advance() throws IOException {
        position++;
        long lastIndexWindow = windowSize + (position % (1 << 16)) - 1;
        if (lastIndexWindow == (1 << 16)) {
            echNumber = powerComputer.readBatch(tab_2);
            if (echNumber != (1 << 16)) {
                TabFullIndex = 2;
            }
        } else if ((position % (1 << 16)) == 0) {
            tab_1 = tab_2;
            if (echNumber != (1 << 16)) {
                TabFullIndex = 1;
            }
            tab_2 = new int[(1 << 16)];
        }
    }


    /**
     * avance la fenêtre du nombre d'échantillons donné.
     *
     * @param offset : avancement de la fenêtre.
     * @throws IOException              en cas d'erreur entrée/sortie.
     * @throws IllegalArgumentException si L'avancement n'est pas positif ou nul.
     */
    public void advanceBy(int offset) throws IOException {
        Preconditions.checkArgument(offset >= 0);
        for (int i = 0; i < offset; i++) {
            advance();
        }
    }
}
