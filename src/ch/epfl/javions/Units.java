package ch.epfl.javions;

import static ch.epfl.javions.Units.Length.KILOMETER;
import static ch.epfl.javions.Units.Length.NAUTICAL_MILE;
import static ch.epfl.javions.Units.Time.HOUR;

/**
 * classe regroupant l'ensemble des unités de mesure nécessaires au projet.
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */

public final class Units {

    private Units() {
    }

    public static final double CENTI = 1e-2;
    public static final double KILO = 1e3;


    /**
     * classe imbriquée contenant la définition de différentes unités
     * de mesure d'angles par rapport à une unité de base : le radian.
     */
    public static class Angle {
        private Angle() {
        }

        public static final double RADIAN = 1;
        public static final double TURN = 2 * Math.PI * RADIAN;
        public static final double DEGREE = TURN / 360;
        public static final double T32 = TURN / Math.scalb(1, 32);
    }


    /**
     * classe imbriquée contenant la définition de différentes unités
     * de longueur par rapport à une unité de base : le mètre.
     */
    public static class Length {
        private Length() {
        }

        public static final double METER = 1;
        public static final double CENTIMETER = CENTI * METER;
        public static final double KILOMETER = KILO * METER;
        public static final double INCH = 2.54 * CENTIMETER;
        public static final double FOOT = 12 * INCH;
        public static final double NAUTICAL_MILE = 1852 * METER;
    }


    /**
     * classe imbriquée contenant la définition de différentes unités
     * de temps par rapport à une unité de base : les secondes.
     */
    public static class Time {
        private Time() {
        }

        public static final double SECOND = 1;
        public static final double MINUTE = 60 * SECOND;
        public static final double HOUR = 60 * MINUTE;
    }


    /**
     * classe imbriquée contenant la définition de différentes unités
     * de vitesse par rapport à une unité de base : le mètre/seconde.
     */
    public static class Speed {
        private Speed() {
        }

        public static final double METER_PER_SECOND = 1;
        public static final double KNOT = NAUTICAL_MILE / HOUR;
        public static final double KILOMETER_PER_HOUR = KILOMETER / HOUR;

    }


    /**
     * Convertit une valeur donnée d'une unité de mesure en autre.
     *
     * @param value    : la valeur à convertir.
     * @param fromUnit : l'unité de la valeur donnée.
     * @param toUnit   : l'unité souhaitée pour la valeur donnée.
     * @return la valeur donnée convertie en l'unité souhaitée.
     */
    public static double convert(double value, double fromUnit, double toUnit) {
        return value * (fromUnit / toUnit);
    }


    /**
     * Convertit une valeur donnée d'une unité de mesure en l'unité de base.
     *
     * @param value    : la valeur à convertir.
     * @param fromUnit : l'unité de la valeur donnée.
     * @return la valeur donnée convertie en l'unité de base.
     */
    public static double convertFrom(double value, double fromUnit) {
        return convert(value, fromUnit, 1);
    }

    /**
     * Convertit une valeur donnée en unité de base en une autre unité.
     *
     * @param value  : la valeur à convertir.
     * @param toUnit : l'unité souhaitée pour la valeur donnée.
     * @return la valeur donnée convertie en l'unité souhaitée.
     */
    public static double convertTo(double value, double toUnit) {
        return convert(value, 1, toUnit);
    }
}

