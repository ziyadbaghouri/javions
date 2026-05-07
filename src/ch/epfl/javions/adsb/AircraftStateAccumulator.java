package ch.epfl.javions.adsb;


import ch.epfl.javions.GeoPos;
import java.util.Objects;


/**
 *@author Ziyad BAGHOURI (342896)
 *@author Nada EZZITI (355731)
 */


/**
 * La classe AircraftStateAccumulator est un accumulateur d'état d'aéronef générique associé à un état modifiable donné.
 *
 * @param <T> le type de l'état modifiable donné qui doit étendre AircraftStateSetter
 */
public class AircraftStateAccumulator <T extends AircraftStateSetter> {
    private final T stateSetter;
    private AirbornePositionMessage messagePair;
    private AirbornePositionMessage messageImpair;


    /**
     * constructeur qui retourne un accumulateur d'état d'aéronef associé à l'état modifiable donné.
     *
     * @param stateSetter
     * @throws NullPointerException si l'état modifiable donné est nul
     */
    public AircraftStateAccumulator(T stateSetter){
        Objects.requireNonNull(stateSetter);
        this.stateSetter = stateSetter;
    }


    /**
     *
     * @return l'état modifiable de l'aéronef passé à son constructeur
     */
    public T stateSetter(){
        return stateSetter;
    }


    /**
     * met à jour l'état modifiable en fonction du message donné.
     *
     * @param message  dernier message reçu.
     * @throws Error si ce n'est oas un message d'identification, de positionnement ou de vitesse en vol
     */
    public void update(Message message){
        stateSetter().setLastMessageTimeStampNs(message.timeStampNs());
        switch (message){
            case AircraftIdentificationMessage aim -> {
                stateSetter().setCategory(aim.category());
                stateSetter().setCallSign(aim.callSign());
            }
            case AirbornePositionMessage aim -> {
                stateSetter().setAltitude(aim.altitude());
                int parity = aim.parity();
                if(parity == 0){
                    messagePair = aim;
                }else{
                    messageImpair = aim;
                }
                if((messageImpair!= null && messagePair!=null) && (Math.abs(messagePair.timeStampNs() - messageImpair.timeStampNs())<= Math.pow(10d, 10))){
                    GeoPos position = CprDecoder.decodePosition(messagePair.x(), messagePair.y(), messageImpair.x(), messageImpair.y(), parity);
                    if(position!=null) stateSetter.setPosition(position);
                }
            }
            case AirborneVelocityMessage aim -> {
                stateSetter().setVelocity(aim.speed());
                stateSetter().setTrackOrHeading(aim.trackOrHeading());
            }
            default -> throw new Error();
        }
    }
}