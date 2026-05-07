package ch.epfl.javions.aircraft;

import java.util.Objects;

/**
 * enregistrement qui collecte ces données fixes d'un aéronef:
 * l'immatriculation, l'indication du type, le model, la description et la catégorie de turbulence.
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */

public record AircraftData(AircraftRegistration registration,
                           AircraftTypeDesignator typeDesignator,
                           String model,
                           AircraftDescription description,
                           WakeTurbulenceCategory wakeTurbulenceCategory) {


    /**
     * @throws IllegalArgumentException si l'un des paramètres cités ci-dessus est null.
     */
    public AircraftData {
        Objects.requireNonNull(registration);
        Objects.requireNonNull(typeDesignator);
        Objects.requireNonNull(model);
        Objects.requireNonNull(description);
        Objects.requireNonNull(wakeTurbulenceCategory);

    }

}
