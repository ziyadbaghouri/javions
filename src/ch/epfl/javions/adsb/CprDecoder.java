package ch.epfl.javions.adsb;


import ch.epfl.javions.GeoPos;
import ch.epfl.javions.Preconditions;
import ch.epfl.javions.Units;


/**
 *@author Nada EZZITI (355731)
 *@author Ziyad BAGHOURI (342896)
 */


public class CprDecoder {


    /**
     * Décode la position géographique à partir de quatre coordonnées, x0, y0, x1 et y1, et de
     * l'indicateur mostRecent.
     * @param x0 la longitude du message pair.
     * @param y0 la latitude du message pair.
     * @param x1 la longitude du message impair.
     * @param y1 la latitude du message impair.
     * @param mostRecent un indicateur binaire indiquant le point le plus récent
     * @return un objet GeoPos représentant la position géographique décryptée
     * @throws IllegalArgumentException si most recent n'est pas egal à 1 ou bien 0.
     */
    public static GeoPos decodePosition(double x0, double y0, double x1,double y1, int mostRecent){
        Preconditions.checkArgument(mostRecent == 1 || mostRecent==0);
        final int Z_PHI_0 = 60;
        final int Z_PHI_1 = 59;
        double latitudeFinale ;
        double longitudeFinale ;
        double latitude_0 ;
        double latitude_1 ;
        double longitude_0 ;
        double longitude_1 ;
        double zLambda ;
        double zLambda0 ;
        double zLambda1 ;
        double zPhi = Math.rint(y0*Z_PHI_1 - y1*Z_PHI_0);
        double zphi0 = zPhi;
        double zphi1 = zPhi;
        if(zPhi<0){
            zphi0 += Z_PHI_0;
            zphi1 += Z_PHI_1;
        }
        latitude_0 = (1.0/Z_PHI_0) * (zphi0 + y0);
        latitude_1 = (1.0/Z_PHI_1) * (zphi1 + y1);
        if(mostRecent == 0){
            latitudeFinale = latitude_0;
        }else {
            latitudeFinale = latitude_1;
        }
        int Z_LAMBDA_0;
        int Z_LAMBDA_1;
        double D1 = 1 - Math.cos(2 * Math.PI * (1.0 / Z_PHI_0));
        double argumentArcos0 = 1 - (D1 / Math.pow(Math.cos(Units.convertFrom(latitude_0, Units.Angle.TURN)),2));
        double argumentArcos1 = 1 - (D1 / Math.pow(Math.cos(Units.convertFrom(latitude_1, Units.Angle.TURN)),2));
        if(Double.isNaN(Math.acos(argumentArcos0)) || Double.isNaN(Math.acos(argumentArcos1))){
            Z_LAMBDA_0 = 1;
            Z_LAMBDA_1 = 0;
        }else{
            double cos0 =  Math.floor(2*Math.PI/Math.acos(argumentArcos0));
            double cos1 =  Math.floor(2*Math.PI/Math.acos(argumentArcos1));
            if(cos0 != cos1){
                return null;
            }else{
                Z_LAMBDA_0 = (int) cos0;
                Z_LAMBDA_1 = Z_LAMBDA_0 -1;
            }
        }
        if(Z_LAMBDA_0 == 1){
            longitude_0 = x0;
            longitude_1 = x1;
        }else{
            zLambda= Math.rint(x0*Z_LAMBDA_1 - x1*Z_LAMBDA_0);
            zLambda0=zLambda;
            zLambda1=zLambda;
            if(zLambda<0){
                zLambda0 += Z_LAMBDA_0;
                zLambda1 += Z_LAMBDA_1;
            }
            longitude_0 = (1.0/Z_LAMBDA_0) * (zLambda0 + x0);
            longitude_1 = (1.0/Z_LAMBDA_1) * (zLambda1 + x1);
        }
        if(mostRecent == 0){
            longitudeFinale = longitude_0;
        }else {
            longitudeFinale = longitude_1;
        }
        if(latitudeFinale >= 0.5 ){
            latitudeFinale = latitudeFinale -1;
        }
        if(longitudeFinale >= 0.5 ){
            longitudeFinale = longitudeFinale - 1;
        }
        if(GeoPos.isValidLatitudeT32((int) Math.rint(Units.convert(latitudeFinale, Units.Angle.TURN,Units.Angle.T32)))){
            GeoPos g = new GeoPos((int) Math.rint(Units.convert(longitudeFinale, Units.Angle.TURN,Units.Angle.T32)),
                    (int) Math.rint(Units.convert(latitudeFinale, Units.Angle.TURN,Units.Angle.T32)));
            return g;
        }else{
            return null;
        }
    }
}