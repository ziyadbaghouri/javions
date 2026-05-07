package ch.epfl.javions.adsb;


import ch.epfl.javions.Preconditions;
import ch.epfl.javions.Units;
import ch.epfl.javions.aircraft.IcaoAddress;
import java.util.Objects;


/**
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */


/**
 * @param timeStampNs    l'horodatage du message, en nanosecondes.
 * @param icaoAddress    l'adresse OACI de l'expéditeur du message.
 * @param speed          la vitesse de l'aéronef, en m/s.
 * @param trackOrHeading la direction de déplacement de l'aéronef, en radians.
 */
public record AirborneVelocityMessage(long timeStampNs, IcaoAddress icaoAddress, double speed, double trackOrHeading)
        implements Message {
    private final static int UNUSED_BIT_SHIFT = 48;
    private final static int FIRST_BIT_SHIFT = 21;
    private final static int SECOND_BIT_SHIFT_TEN_LENGTH = 11;
    private final static int TWELFTH_BIT_SHIFT = 10;


    /**
     * @throws NullPointerException     si icaoAddress est nul.
     * @throws IllegalArgumentException si timeStampNs, speed ou trackOrHeading sont strictement négatifs.
     */
    public AirborneVelocityMessage {
        Objects.requireNonNull(icaoAddress);
        Preconditions.checkArgument(timeStampNs >= 0 && speed >= 0 && trackOrHeading >= 0);
    }


    /**
     * @param rawMessage message reçu.
     * @return le message de vitesse en vol correspondant au message brut donné, ou null si le sous-type est invalide,
     * ou si la vitesse ou la direction de déplacement ne peuvent pas être déterminés.
     */
    public static AirborneVelocityMessage of(RawMessage rawMessage) {
        long timeStampNs = rawMessage.timeStampNs();
        IcaoAddress icaoAddress = rawMessage.icaoAddress();
        long payload = rawMessage.payload();
        int st = (int) ((payload >>> UNUSED_BIT_SHIFT) & 0x7);
        if (st != 1 && st != 2 && st != 3 && st != 4) return  null;
        long message = (payload >>> FIRST_BIT_SHIFT) & 0x3FFFFF;
        if (st == 1 || st == 2) {
            int dew = (int) ((message >>> FIRST_BIT_SHIFT ) & 0x1);
            int vew = (int) ((message >>> SECOND_BIT_SHIFT_TEN_LENGTH ) & 0x3FF);
            int dns = (int) ((message >>> TWELFTH_BIT_SHIFT) & 0x1);
            int vns = (int) (message & 0x3FF);
            if (vns == 0 || vew ==0 ) return null;
            vns = dns == 0 ? vns - 1 : - (vns - 1);
            vew = dew == 0 ? vew - 1 : - (vew - 1);
            double degree = Math.atan2(vew, vns);
            if (degree < 0) degree += 2 * Math.PI;
            double speed = Math.hypot(vns, vew);
            if (st == 2) speed *= 4;
            speed = Units.convertFrom(speed, Units.Speed.KNOT);
            return new AirborneVelocityMessage(timeStampNs, icaoAddress, speed, degree);
        }
        if (((message >>> FIRST_BIT_SHIFT) & 0x1) == 0) return null;
        double degree = ((message >>> SECOND_BIT_SHIFT_TEN_LENGTH) & 0x3FF) * Math.scalb(1d, -10);
        double speed = message & 0x3FF;
        if (speed == 0) return null;
        speed -= 1;
        if (st == 4) speed *= 4;
        speed = Units.convertFrom(speed, Units.Speed.KNOT);
        degree = Units.convertFrom(degree, Units.Angle.TURN);
        return new AirborneVelocityMessage(timeStampNs, icaoAddress, speed, degree);
    }
}