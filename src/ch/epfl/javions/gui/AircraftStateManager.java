package ch.epfl.javions.gui;


import ch.epfl.javions.adsb.*;
import ch.epfl.javions.aircraft.AircraftData;
import ch.epfl.javions.aircraft.AircraftDatabase;
import ch.epfl.javions.aircraft.IcaoAddress;
import javafx.collections.FXCollections;
import javafx.collections.ObservableSet;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;


/**
 * La classe AircraftStateManager est responsable de la gestion de l'état de tous les avions dans l'espace aérien.
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */


public final class AircraftStateManager {
    private final static double ONE_MINUTE = 6 * Math.pow(10d, 10);
    private final Map<IcaoAddress, AircraftStateAccumulator<ObservableAircraftState>> map = new HashMap<>();
    private final ObservableSet<ObservableAircraftState> states = FXCollections.observableSet();
    private final ObservableSet<ObservableAircraftState> statesToReturn = FXCollections.unmodifiableObservableSet(states);
    private final AircraftDatabase database;
    private long lastMessageTimeStamps = 0;


    /**
     * Construit un AircraftStateManager avec le AircraftDatabase donné.
     *
     * @param database un AircraftDatabase contenant des informations sur tous les avions dans l'espace aérien
     */
    public AircraftStateManager(AircraftDatabase database) {
        this.database = database;
    }


    /**
     * Retourne un ensemble observable non modifiable de tous les états des avions.
     *
     * @return un ensemble observable non modifiable de tous les états des avions
     */
    public ObservableSet<ObservableAircraftState> states() {
        return statesToReturn;
    }


    /**
     * Supprime les accumulateurs et les  états des avions qui n'ont pas été mis à jour depuis plus de 60 secondes.
     */
    public void purge() {
        states.removeIf(state -> lastMessageTimeStamps - state.getLastMessageTimeStampNs() > ONE_MINUTE);
        map.entrySet().removeIf(entry -> {
            AircraftStateAccumulator<ObservableAircraftState> accumulator = entry.getValue();
            return lastMessageTimeStamps - accumulator.stateSetter().getLastMessageTimeStampNs() > ONE_MINUTE;
        });
    }


    /**
     * Met à jour l'état d'un avion en fonction du message ADS-B donné.
     *
     * @param message le message ADS-B contenant des informations sur l'avion
     * @throws IOException si une erreur se produit lors de la récupération d'informations depuis le AircraftDatabase
     */
    public void updateWithMessage(Message message) throws IOException {
        if (message != null) {
            IcaoAddress icaoAddress = message.icaoAddress();
            lastMessageTimeStamps = message.timeStampNs();
            if (map.containsKey(icaoAddress)) {
                AircraftStateAccumulator<ObservableAircraftState> aircraftStateAircraftStateAccumulator = map.get(icaoAddress);
                aircraftStateAircraftStateAccumulator.update(message);
                if (aircraftStateAircraftStateAccumulator.stateSetter().getPosition() != null) {
                    states.add(aircraftStateAircraftStateAccumulator.stateSetter());
                }
            } else {
                AircraftData aircraftData = database.get(icaoAddress);
                ObservableAircraftState observableAircraftState = new ObservableAircraftState(icaoAddress, aircraftData);
                AircraftStateAccumulator<ObservableAircraftState> accumulator = new AircraftStateAccumulator<>(observableAircraftState);
                accumulator.update(message);
                map.put(icaoAddress, accumulator);
            }
        }
    }
}