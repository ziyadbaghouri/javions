package ch.epfl.javions.adsb;




import ch.epfl.javions.ByteString;
import ch.epfl.javions.Crc24;
import ch.epfl.javions.Preconditions;
import ch.epfl.javions.aircraft.IcaoAddress;

/**
 * Cette classe représente un message brut ADS-B
 *
 *@author Ziyad BAGHOURI (342896)
 *@author Nada EZZITI (355731)
 */

public record RawMessage(long timeStampNs, ByteString bytes) {
    public final static int LENGTH= 14;


    /**
     * Constructeur pour créer un nouveau message brut.
     * Vérifie que l'argument `timeStampNs` est supérieur ou égal à zéro
     * ou que la taille de `bytes` est égale à la constante `LENGTH`.
     *
     *@param timeStampNs L'horodatage du message brut en nanosecondes.
     *@param bytes Le contenu du message brut sous forme d'octets.
     */
    public RawMessage {
        Preconditions.checkArgument(timeStampNs >= 0 && bytes.size() == LENGTH);
    }


    /**
     * Crée un nouveau message brut à partir d'un timestamp et d'un tableau d'octets.
     * Calcule le CRC des octets et renvoie un nouveau message brut si le CRC est égal à zéro.
     * Sinon, renvoie null.
     *
     *@param timeStampNs Le timestamp du message brut en nanosecondes.
     *@param bytes Le contenu du message brut sous forme de tableau d'octets.
     *@return Un nouveau message brut si le CRC est égal à zéro, sinon null.
     */
    public static RawMessage of(long timeStampNs, byte[] bytes) {
        Crc24 crc24 = new Crc24(Crc24.GENERATOR);
        int returnedCrc = crc24.crc(bytes);
        if (returnedCrc != 0) {
            return null;
        } else {
            return new RawMessage(timeStampNs, new ByteString(bytes));
        }
    }


    /**
     * Détermine la taille d'un message brut à partir du premier octet du message.
     *
     *@param byte0 Le premier octet du message brut.
     *@return La taille du message brut si le premier octet correspond à un format de message valide, sinon 0.
     */
    public static int size(byte byte0) {
        int masque = 0xFF;
        int poidsFort = (byte0 & masque) >> 3;
        if (poidsFort == 17) {
            return LENGTH;
        } else {
            return 0;
        }
    }


    /**
     * Détermine le code de type d'un message brut à partir du payload.
     *
     *@param payload Le payload du message brut.
     *@return Le code de type du message brut.
     */
    public static int typeCode(long payload) {
        return (int) ((payload >>> 51) & 0x1F);
    }


    /**
     *@return le downLink du message brut.
     */
    public int downLinkFormat() {
        int masque = 0xFF;
        int df = (bytes.byteAt(0) & masque) >> 3;
        return df;
    }

    /**
     *@return L'adresse ICAO du message brut.
     */
    public IcaoAddress icaoAddress() {
        String rep = bytes.toString();
        return new IcaoAddress(rep.substring(2, 8));
    }


    /**
     *@return L'attribut ME du message brut.
     */
    public long payload() {
        return bytes.bytesInRange(4, 11);
    }


    /**
     *@return Le code de type du message brut.
     */
    public int typeCode() {
        return RawMessage.typeCode(payload());
    }

}

