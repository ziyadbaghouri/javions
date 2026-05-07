package ch.epfl.javions;

/**
 * classe qui représente un calculateur de CRC de 24 bits
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */

public final class Crc24 {

    private Crc24() {
    }

    public final static int GENERATOR = 0xFFF409;
    private final static int CRC_LENGTH = 24;
    private int[] table;


    /**
     * constructeur public qui retourne un calculateur de CRC24
     *
     * @param generator: représente les 24 bits de poids faible du générateur.
     */
    public Crc24(int generator) {
        table = buildTable(generator);
    }


    /**
     * @param bytes: représente les octets du message ADS-B reçu.
     * @return le CRC24.
     */
    public int crc(byte[] bytes) {

        int crc = 0;
        for (byte b : bytes) {
            crc = ((crc << Byte.SIZE) | Byte.toUnsignedInt(b))
                    ^ table[Bits.extractUInt(crc, CRC_LENGTH - Byte.SIZE, Byte.SIZE)];
        }

        for (int i = 0; i < 3; i++) {
            crc = (crc << Byte.SIZE)
                    ^ table[Bits.extractUInt(crc, CRC_LENGTH - Byte.SIZE, Byte.SIZE)];
        }

        return Bits.extractUInt(crc, 0, CRC_LENGTH);

    }


    /**
     * @param generator : le générateur
     * @param bytes     : tableau d'octets dont le CRC24 doit être calculé
     * @return le CRC24 du tableau donné en paramètre
     */
    private static int crc_bitwise(int generator, byte[] bytes) {

        int[] table = {0, generator};
        int crc = 0;

        for (byte b : bytes) {
            for (int i = (Byte.SIZE - 1); i >= 0; i--) {
                crc = ((crc << 1) | Byte.toUnsignedInt((byte) Bits.extractUInt(b, i, 1)))
                        ^ table[Bits.extractUInt(crc, CRC_LENGTH - 1, 1)];
            }
        }

        for (int i = 0; i < CRC_LENGTH; i++) {
            crc = (crc << 1) ^ table[Bits.extractUInt(crc, CRC_LENGTH - 1, 1)];
        }

        return Bits.extractUInt(crc, 0, CRC_LENGTH);
    }


    /**
     * @param generator : le générateur
     * @return la table de 256 entrées correspondant à un générateur
     */
    private static int[] buildTable(int generator) {

        int[] table = new int[256];

        for (int i = 0; i < table.length; i++) {
            table[i] = crc_bitwise(generator, new byte[]{(byte) i});
        }

        return table;
    }

}
