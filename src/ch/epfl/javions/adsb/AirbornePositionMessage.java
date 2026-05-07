package ch.epfl.javions.adsb;

import ch.epfl.javions.Bits;
import ch.epfl.javions.Preconditions;
import ch.epfl.javions.Units;
import ch.epfl.javions.aircraft.IcaoAddress;

import java.util.Objects;

/**
 * message ADS-B de positionnement en vol
 *
 * @author Nada EZZITI (355731)
 * @author Ziyad BAGHOURI (342896)
 */


public record AirbornePositionMessage(long timeStampNs,
                                      IcaoAddress icaoAddress,
                                      double altitude,
                                      int parity,
                                      double x,
                                      double y)
        implements Message {


    private static final int ALTITUDE_MASK = 0xFFF;
    private static final int ALTITUDE_START_CODE = 36;
    private static final int MASK_1 = 0x1;
    private static final int MASK_2 = 0x7F;
    private static final int MASK_3 = 0xF;
    private static final int MASK_4 = 0x7;
    private static final int A1_MASK = 0x400;
    private static final int A2_MASK = 0x100;
    private static final int A4_MASK = 0x40;
    private static final int B1_MASK = 0x20;
    private static final int B2_MASK = 0x8;
    private static final int B4_MASK = 0x2;
    private static final int C1_MASK = 0x800;
    private static final int C2_MASK = 0x200;
    private static final int C4_MASK = 0x80;
    private static final int D1_MASK = 0x10;
    private static final int D2_MASK = 0x4;
    private static final int D4_MASK = 0x1;
    private static final int X_Y_LENGTH_CODE = 17;
    private static final int PARITY_LENGTH_CODE = 1;
    private static final int X_START_CODE = 0;
    private static final int Y_START_CODE = 17;
    private static final int PARITY_START_CODE = 34;
    private static final double NORMALISATION_CONSTANT = Math.scalb(1.0, 17);


    /**
     * Constructeur qui crée un message ADS-B de positionnement en vol
     *
     * @param timeStampNs l'horodatage du message, en nanosecondes,
     * @param icaoAddress l'adresse OACI de l'expéditeur du message
     * @param altitude    l'altitude à laquelle se trouvait l'aéronef au moment de l'envoi du message, en mètres
     * @param parity      la parité du message (0 s'il est pair, 1 s'il est impair)
     * @param x           la longitude locale et normalisée—donc comprise entre 0 et 1—à laquelle se trouvait l'aéronef au
     *                    moment de l'envoi du message
     * @param y           la latitude locale et normalisée à laquelle se trouvait l'aéronef au moment de l'envoi du message
     * @throws NullPointerException     si icaoAddress est nul
     * @throws IllegalArgumentException si timeStamp est strictement inférieure à 0, ou parity est différent de 0 ou 1,
     *                                  ou x ou y ne sont pas compris entre 0 (inclus) et 1 (exclu)
     */
    public AirbornePositionMessage {
        Objects.requireNonNull(icaoAddress);
        Preconditions.checkArgument(timeStampNs >= 0);
        Preconditions.checkArgument(parity == 0 || parity == 1);
        Preconditions.checkArgument(x >= 0 && x < 1);
        Preconditions.checkArgument(y >= 0 && y < 1);
    }


    /**
     * @param rawMessage
     * @return le message de positionnement en vol correspondant au message brut donné
     * @return null si l'altitude est invalide
     */
    public static AirbornePositionMessage of(RawMessage rawMessage) {

        long payload = rawMessage.payload();
        double altitude;

        boolean invalidAlt = false;

        int alt = (int) ((payload >>> ALTITUDE_START_CODE) & ALTITUDE_MASK);
        int q = (alt >> 4) & MASK_1;

        if (q == 1) {
            int result1 = (((alt >>> 5) & MASK_2) << 4) | (alt & MASK_3);
            int result2 = -1000 + (result1 * 25);

            altitude = Units.convertFrom(result2, Units.Length.FOOT);

        } else {
            //démêlage des bits
            int A1 = alt & A1_MASK;
            int A2 = alt & A2_MASK;
            int A4 = alt & A4_MASK;
            int B1 = alt & B1_MASK;
            int B2 = alt & B2_MASK;
            int B4 = alt & B4_MASK;
            int C1 = alt & C1_MASK;
            int C2 = alt & C2_MASK;
            int C4 = alt & C4_MASK;
            int D1 = alt & D1_MASK;
            int D2 = alt & D2_MASK;
            int D4 = alt & D4_MASK;

            int result = D1 << 7
                    | D2 << 8
                    | D4 << 9
                    | A1 >>> 2
                    | A2 >>> 1
                    | A4
                    | B1
                    | B2 << 1
                    | B4 << 2
                    | C1 >>> 9
                    | C2 >>> 8
                    | C4 >>> 7;

            //séparation en deux groupes
            // interprétation comme un code de Gray

            int group1 = 0;
            for (int i = 0; i < 9; i++) {
                group1 ^= (result >>> 3) >> i;
            }

            int group2 = 0;
            for (int i = 0; i < 3; i++) {
                group2 ^= (result & MASK_4) >> i;
            }

            //conditions

            if (group2 == 0 || group2 == 5 || group2 == 6) {
                invalidAlt = true;
            }

            if (group2 == 7) {
                group2 = 5;
            }

            if ((group1 % 2) != 0) {
                group2 = 6 - group2;
            }

            int result3 = -1300 + (group2 * 100) + (group1 * 500);
            altitude = Units.convertFrom(result3, Units.Length.FOOT);
        }


        if (invalidAlt) {
            return null;
        } else {

            return new AirbornePositionMessage(rawMessage.timeStampNs(),
                    rawMessage.icaoAddress(),
                    altitude,
                    Bits.extractUInt(payload, PARITY_START_CODE, PARITY_LENGTH_CODE),
                    Bits.extractUInt(payload, X_START_CODE, X_Y_LENGTH_CODE) / NORMALISATION_CONSTANT,
                    Bits.extractUInt(payload, Y_START_CODE, X_Y_LENGTH_CODE) / NORMALISATION_CONSTANT);
        }


    }

}

