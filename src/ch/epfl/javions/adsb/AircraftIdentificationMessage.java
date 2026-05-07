package ch.epfl.javions.adsb;


import ch.epfl.javions.Preconditions;
import ch.epfl.javions.aircraft.IcaoAddress;

import java.util.Objects;


/**
 * message ADS-B d'identification et de catégorie
 *
 * @author Nada EZZITI (355731)
 * @author Ziyad BAGHOURI (342896)
 */


public record AircraftIdentificationMessage(long timeStampNs,
                                            IcaoAddress icaoAddress,
                                            int category,
                                            CallSign callSign)
        implements Message {

    private static final int CATEGORY_MASK = 0b111;
    private static final int CATEGORY_CONSTANT = 14;
    private static final int START_CATEGORY_CODE = 48;
    private static final int CATEGORY_LENGTH = 8;
    private static final int CHARACTER_CODE_MASK = 0x3F;
    private static final int MIN_CHARACTER_CODE = 1;
    private static final int MAX_CHARACTER_CODE = 26;
    private static final int CHARACTER_CONSTANT = 64;
    private static final int MIN_DIGIT_CODE = 48;
    private static final int MAX_DIGIT_CODE = 57;
    private static final int SPACE_CODE = 32;

    /**
     * Constructeur qui crée un message ADS-B d'identification et de catégorie
     *
     * @param timeStampNs l'horodatage du message, en nanosecondes,
     * @param icaoAddress l'adresse OACI de l'expéditeur du message
     * @param category    la catégorie d'aéronef de l'expéditeur
     * @param callSign    l'indicatif de l'expéditeur
     * @throws NullPointerException     si icaoAddress ou callSign sont nuls
     * @throws IllegalArgumentException si timeStampNs est strictement inférieure à 0
     */
    public AircraftIdentificationMessage {
        Objects.requireNonNull(icaoAddress);
        Objects.requireNonNull(callSign);
        Preconditions.checkArgument(timeStampNs >= 0);
    }


    /**
     * @param rawMessage
     * @return le message d'identification correspondant au message brut donné,
     * @return null si au moins un des caractères de l'indicatif qu'il contient est invalide
     */
    public static AircraftIdentificationMessage of(RawMessage rawMessage) {

        int typeCode = rawMessage.typeCode();
        long payload = rawMessage.payload();
        byte msb_category = (byte) ((CATEGORY_CONSTANT - typeCode) << 4);
        byte lsb_category = (byte) ((payload >>> START_CATEGORY_CODE) & CATEGORY_MASK);
        byte category = (byte) (msb_category | lsb_category);
        StringBuilder callSignString = new StringBuilder();

        for (int i = CATEGORY_LENGTH; i > 0; i--) {

            int bit = (int) ((payload >>> (6 * (i - 1))) & CHARACTER_CODE_MASK);

            if (bit >= MIN_CHARACTER_CODE && bit <= MAX_CHARACTER_CODE) {
                callSignString.append((char) (bit + CHARACTER_CONSTANT));

            } else if (bit >= MIN_DIGIT_CODE && bit <= MAX_DIGIT_CODE) {
                callSignString.append((char) bit);

            } else if (bit == SPACE_CODE) {
                callSignString.append(' ');

            } else {
                return null;
            }
        }

        CallSign callSign = new CallSign(callSignString.toString().stripTrailing());

        return new AircraftIdentificationMessage(
                rawMessage.timeStampNs(),
                rawMessage.icaoAddress(),
                Byte.toUnsignedInt(category),
                callSign);
    }
}