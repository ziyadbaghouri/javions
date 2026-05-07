package ch.epfl.javions.adsb;

import ch.epfl.javions.GeoPos;

/**
 *@author Ziyad BAGHOURI (342896)
 *@author Nada EZZITI (355731)
 */


public interface AircraftStateSetter {

    /**
     * change l'horodatage du dernier message reçu pour l'aéronef à la valeur donnée.
     *
     *@param timeStampNs L'horodatage du dernier message en nanosecondes.
     */
    void setLastMessageTimeStampNs(long timeStampNs);


    /**
     * Change la catégorie de l'aéronef à la valeur donnée.
     *
     *@param category La catégorie de l'aéronef.
     */
    void setCategory(int category);


    /**
     * Change l'indicatif l'aéronef à la valeur donnée.
     *
     *@param callSign L'indicatif d'appel de l'aéronef.
     */
    void setCallSign(CallSign callSign);


    /**
     * Change la position géographique de l'aéronef à la position donnée.
     *
     *@param position La position géographique de l'aéronef.
     */
    void setPosition(GeoPos position);


    /**
     * Change l'altitude de l'aéronef à la valeur donnée.
     *
     *@param altitude L'altitude de l'aéronef.
     */
    void setAltitude(double altitude);


    /**
     * Change la vitesse de l'aéronef à la valeur donnée.
     *
     *@param velocity La vitesse de l'aéronef .
     */
    void setVelocity(double velocity);


    /**
     * Change la direction de l'aéronef à la valeur donnée.
     *
     *@param trackOrHeading la direction de l'aéronef.
     */
    void setTrackOrHeading(double trackOrHeading);

}

