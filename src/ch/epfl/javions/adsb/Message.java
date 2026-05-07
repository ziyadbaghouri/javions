package ch.epfl.javions.adsb;

import ch.epfl.javions.aircraft.IcaoAddress;

/**
 *@author Ziyad BAGHOURI (342896)
 *@author Nada EZZITI (355731)
 */


public interface Message {
    /**
     * Méthode qui retourne l'horodatage du message en nanosecondes.
     */
    long timeStampNs();



    /**
     * Méthode qui retourne l'adresse ICAO du message.
     */
    IcaoAddress icaoAddress();

}

