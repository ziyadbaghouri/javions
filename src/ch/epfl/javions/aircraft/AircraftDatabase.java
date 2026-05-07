package ch.epfl.javions.aircraft;


import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.zip.ZipFile;


/**
 * classe qui représente la base de données mictronics des aéronefs
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */

public final class AircraftDatabase {
    private String fileName;

    /**
     * constructeur qui retourne un objet représentant la base de données mictronics,
     * stockée dans le fichier de nom donné ou lève NullPointerException si celui-ci est nul.
     *
     * @param fileName : le nom contenant la base de donnée mictronics.
     * @throws NullPointerException si le nom est nul.
     */
    public AircraftDatabase(String fileName) {
        Objects.requireNonNull(fileName);
        this.fileName = fileName;

    }

    /**
     * @param address : IcaoAddress donnée.
     * @return les données de l'aéronef dont l'adresse OACI est celle donnée
     * ou null si aucune entrée n'existe dans la base pour cette adresse.
     * @throws IOException en cas d'erreur d'entrée/sortie.
     */
    public AircraftData get(IcaoAddress address) throws IOException {

        String icao = address.string().substring(4);

        try (
                ZipFile zip = new ZipFile(fileName);
                InputStream stream = zip.getInputStream(zip.getEntry(icao + ".csv"));
                Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8);
                BufferedReader bufferedReader = new BufferedReader(reader);

        ) {
            String line;

            while ((line = bufferedReader.readLine()) != null) {
                String[] colonnes = line.split(",", -1);

                if (colonnes[0].equals(address.string())) {

                    return new AircraftData(
                            new AircraftRegistration(colonnes[1]),
                            new AircraftTypeDesignator(colonnes[2]),
                            colonnes[3],
                            new AircraftDescription(colonnes[4]),
                            WakeTurbulenceCategory.of(colonnes[5]));
                }

            }
        }
        return null;
    }

}
