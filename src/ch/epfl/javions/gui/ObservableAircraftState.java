package ch.epfl.javions.gui;


import ch.epfl.javions.GeoPos;
import ch.epfl.javions.adsb.AircraftStateSetter;
import ch.epfl.javions.adsb.CallSign;
import ch.epfl.javions.aircraft.*;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;


/**
 * Classe qui représente l'état d'un aéronef.
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */


public final class ObservableAircraftState implements AircraftStateSetter {

    private final IcaoAddress icaoAddress;
    private final AircraftData aircraftData;

    private final LongProperty lastMessageTimeStampNs = new SimpleLongProperty();
    private final IntegerProperty category = new SimpleIntegerProperty();

    private final ObjectProperty<CallSign> callSign = new SimpleObjectProperty<>();
    private final ObjectProperty<GeoPos> position = new SimpleObjectProperty<>();

    private final ObservableList<AirbornePos> trajectoryModifiable = FXCollections.observableArrayList();
    private final ObservableList<AirbornePos> trajectoryUnmodifiable = FXCollections.unmodifiableObservableList(trajectoryModifiable);

    private final DoubleProperty altitude = new SimpleDoubleProperty();
    private final DoubleProperty velocity = new SimpleDoubleProperty(Double.NaN);

    private final DoubleProperty trackOrHeading = new SimpleDoubleProperty();

    private long lastPositionTimeStampNS = 0;


    /**
     * Constructeur de la classe
     * @param icaoAddress l'adresse ICAO de l'avion
     * @param aircraftData les données de l'avion
     */
    public ObservableAircraftState(IcaoAddress icaoAddress, AircraftData aircraftData){
        this.icaoAddress = icaoAddress;
        this.aircraftData = aircraftData;
    }


    /**
     * Retourne l'adresse ICAO de l'avion.
     * @return l'adresse ICAO de l'avion
     */
    public IcaoAddress getIcaoAddress(){
        return icaoAddress;
    }


    /**
     * Retourne les données de l'avion.
     * @return les données de l'avion
     */
    public AircraftData getAircraftData(){
        return aircraftData;
    }


    /**
     * Retourne une propriété en lecture seule représentant le dernier horodatage de message.
     * @return la propriété en lecture seule représentant le dernier horodatage de message
     */
    public ReadOnlyLongProperty  lastMessageTimeStampNsProperty(){
        return lastMessageTimeStampNs;
    }


    /**
     * Retourne une propriété en lecture seule représentant la catégorie de l'avion.
     * @return la propriété en lecture seule représentant la catégorie de l'avion
     */
    public ReadOnlyIntegerProperty categoryProperty(){
        return category;
    }


    /**
     * Retourne une propriété en lecture seule représentant l'indicatif d'appel de l'avion.
     * @return la propriété en lecture seule représentant l'indicatif d'appel de l'avion
     */
    public ReadOnlyObjectProperty<CallSign> callSignProperty(){
        return callSign;
    }


    /**
     * Retourne une propriété en lecture seule représentant la position géographique de l'avion.
     * @return la propriété en lecture seule représentant la position géographique de l'avion
     */
    public ReadOnlyObjectProperty<GeoPos> positionProperty(){
        return position;
    }


    /**
     * Retourne une propriété représentant la trajectoire de l'avion.
     * @return la propriété représentant la trajectoire de l'avion
     */
    public ObservableList<AirbornePos> trajectoryProperty(){
        return trajectoryUnmodifiable;
    }


    /**
     * Retourne une propriété en lecture seule représentant l'altitude de l'avion.
     * @return la propriété en lecture seule représentant l'altitude de l'avion
     */
    public ReadOnlyDoubleProperty altitudeProperty(){
        return altitude;
    }


    /**
     * Retourne une propriété en lecture seule représentant la vitesse de l'avion.
     * @return la propriété en lecture seule représentant la vitesse de l'avion
     */
    public ReadOnlyDoubleProperty velocityProperty(){
        return velocity;
    }


    /**
     * Retourne une propriété en lecture seule représentant le cap ou l'orientation de l'avion.
     * @return la propriété en lecture seule représentant le cap ou l'orientation de l'avion
     */
    public ReadOnlyDoubleProperty trackOrHeadingProperty(){
        return trackOrHeading;
    }


    /**
     *
     * Returns the last message timestamp in nanoseconds.
     * @return The last message timestamp in nanoseconds.
     */
    public long getLastMessageTimeStampNs(){
        return lastMessageTimeStampNs.get();
    }


    /**
     *
     *Returns the category of the aircraft.
     *@return The category of the aircraft.
     */
    public int getCategory(){
        return category.get();
    }


    /**
     *
     * Returns the call sign of the aircraft.
     * @return The call sign of the aircraft.
     */
    public CallSign getCallSign() {
        return callSign.get();
    }


    /**
     *
     * Returns the position of the aircraft.
     * @return The position of the aircraft.
     */
    public GeoPos getPosition() {
        return position.get();
    }


    /**
     *
     * Returns the airborne position of the aircraft at the specified index.
     * @param i The index of the airborne position in the trajectory.
     * @return The airborne position of the aircraft at the specified index.
     */
    public AirbornePos getTrajectory(int i) {
        return trajectoryUnmodifiable.get(i);
    }


    /**
     *
     * Returns the altitude of the aircraft.
     * @return The altitude of the aircraft.
     */
    public double getAltitude(){
        return altitude.get();
    }


    /**
     *
     * Returns the velocity of the aircraft.
     * @return The velocity of the aircraft.
     */
    public double getVelocity(){
        return velocity.get();
    }


    /**
     *
     * Returns the track or heading of the aircraft.
     * @return The track or heading of the aircraft.
     */
    public double getTrackOrHeading(){
        return trackOrHeading.get();
    }


    /**
     *
     * Sets the last message timestamp in nanoseconds.
     * @param lastMessageTimeStampNs The last message timestamp in nanoseconds.
     */
    @Override
    public void setLastMessageTimeStampNs(long lastMessageTimeStampNs){
        this.lastMessageTimeStampNs.set(lastMessageTimeStampNs);
    }


    /**
     *
     * Sets the category of the aircraft.
     * @param category The category of the aircraft.
     */
    @Override
    public void setCategory(int category){
        this.category.set(category);
    }


    /**
     *
     * Sets the call sign of the aircraft.
     * @param callSign The call sign of the aircraft.
     */
    @Override
    public void setCallSign(CallSign callSign){
        this.callSign.set(callSign);
    }


    /**
     *
     * Sets the velocity of the aircraft.
     * @param velocity The velocity of the aircraft.
     */
    @Override
    public void setVelocity(double velocity){
        this.velocity.set(velocity);
    }


    /**
     *
     * Sets the track or heading of the aircraft.
     * @param trackOrHeading The track or heading of the aircraft.
     */
    @Override
    public void setTrackOrHeading(double trackOrHeading){
        this.trackOrHeading.set(trackOrHeading);
    }


    /**
     *
     * Sets the position of the aircraft,
     * if the position is different from the last position in the trajectory,
     * a new airborne position is added to the trajectory.
     * @param position The position of the aircraft.
     */
    @Override
    public void setPosition(GeoPos position) {
        if(trajectoryModifiable.isEmpty() ||
                position != trajectoryModifiable.get(trajectoryModifiable.size()-1).position){
            trajectoryModifiable.add(new AirbornePos(position, getAltitude()));
            lastPositionTimeStampNS = getLastMessageTimeStampNs();
        }
        this.position.set(position);
    }


    /**
     *
     * Sets the altitude of the aircraft,
     * if the last position timestamp is the same as the last message timestamp,
     * the altitude of the last airborne position in the trajectory is updated.
     * @param altitude The altitude of the aircraft.
     */
    @Override
    public void setAltitude(double altitude){
        if(lastPositionTimeStampNS == getLastMessageTimeStampNs()){
            trajectoryModifiable.set( trajectoryModifiable.size()-1, new AirbornePos(getPosition(), altitude));
        }
        this.altitude.set(altitude);
    }


    /**
     * enregistrement qui représente un élément de trajectoire constitué des deux paramètres suivants :
     *
     *@param position une position à la surface de la Terre (longitude et latitude)
     *@param altitude une altitude
     */
    public record AirbornePos(GeoPos position, double altitude) {}
}