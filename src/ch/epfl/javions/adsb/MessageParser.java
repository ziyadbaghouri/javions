package ch.epfl.javions.adsb;


/**
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */


import java.util.List;

/**
 *  cette classe a pour but de transformer les messages ADS-B bruts en messages d'un des trois types,
 *  décrits précédemment : identification, position en vol, vitesse en vol.
 */
public abstract class MessageParser {
    private final static int AIRBORNE_VELOCITY_MESSAGE_TYPECODE = 19;
    private final static List<Integer> AIRCRAFT_IDENTIFICATION_MESSAGE_TYPECODE = List.of(1,2,3,4);
    private final static int AIRBORNE_POSITION_MESSAGE_TYPECODE_INF_BORNE_1 = 9;
    private final static int AIRBORNE_POSITION_MESSAGE_TYPECODE_SUP_BORNE_1 = 18;
    private final static int AIRBORNE_POSITION_MESSAGE_TYPECODE_INF_BORNE_2 = 20;
    private final static int AIRBORNE_POSITION_MESSAGE_TYPECODE_SUP_BORNE_2 = 22;


    /**
     *
     * @param rawMessage   message reçu.
     * @return qui retourne l'instance de AircraftIdentificationMessage,
     * de AirbornePositionMessage ou de AirborneVelocityMessage correspondant au message brut donné,
     * ou null si le code de type de ce dernier ne correspond à aucun de ces trois types de messages, ou si il est invalide.
     */
    public static Message parse (RawMessage rawMessage){
        int typeCode = rawMessage.typeCode();
        if (typeCode == AIRBORNE_VELOCITY_MESSAGE_TYPECODE){
            return AirborneVelocityMessage.of(rawMessage);
        } else if (AIRCRAFT_IDENTIFICATION_MESSAGE_TYPECODE.contains(typeCode)) {
            return AircraftIdentificationMessage.of(rawMessage);
        } else if ((typeCode >= AIRBORNE_POSITION_MESSAGE_TYPECODE_INF_BORNE_1 && typeCode<=AIRBORNE_POSITION_MESSAGE_TYPECODE_SUP_BORNE_1)
                || (typeCode >=AIRBORNE_POSITION_MESSAGE_TYPECODE_INF_BORNE_2 && typeCode<=AIRBORNE_POSITION_MESSAGE_TYPECODE_SUP_BORNE_2)){
            return AirbornePositionMessage.of(rawMessage);
        }else {
            return null;
        }
    }
}