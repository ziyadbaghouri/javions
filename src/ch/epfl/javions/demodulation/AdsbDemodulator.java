package ch.epfl.javions.demodulation;


import ch.epfl.javions.adsb.RawMessage;
import java.io.IOException;
import java.io.InputStream;


/**
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */


public final class AdsbDemodulator {
    private long rememredInf=0;
    private int d=0;
    private int z =0;
    byte sequence = 0;
    private byte[] bytes = new byte[RawMessage.LENGTH];
    private final PowerWindow powerWindow;


    /**
     * Constructeur de la classe AdsbDemodulator.
     *
     * @param samplesStream Flux d'entrée pour les échantillons bruts.
     * @throws IOException Si une erreur d'entrée/sortie se produit.
     */
    public AdsbDemodulator(InputStream samplesStream) throws IOException {
        powerWindow = new PowerWindow(samplesStream,1200);
    }


    /**
     * Cette méthode retourne le prochain message brut ADS-B démodulé.
     *
     * @return Le prochain message brut ADS-B ou null si aucun message n'est disponible.
     * @throws IOException Si une erreur d'entrée/sortie se produit.
     */
    public RawMessage nextMessage() throws IOException {
        long sigmaP = powerWindow.get(0) + powerWindow.get(10) + powerWindow.get(35) + powerWindow.get(45);
        long sigmaV = powerWindow.get(5) + powerWindow.get(15) + powerWindow.get(20) + powerWindow.get(25)+ powerWindow.get(30) + powerWindow.get(40);
        long sigmaInf = rememredInf;
        long sigmaSup = powerWindow.get(1) + powerWindow.get(11) + powerWindow.get(36) + powerWindow.get(46);
        while (powerWindow.isFull()) {
            if ((sigmaP >= 2 * sigmaV) && (sigmaInf < sigmaP) && (sigmaSup < sigmaP)){
                z = 0;
                sequence = 0;
                for (int i = 0; i < 112; i++) {
                    z++;
                    if (powerWindow.get( 80 + (10 * i)) < powerWindow.get( 85 + (10 * i))) {
                        sequence = (byte) Byte.toUnsignedInt((byte) (sequence << 1));
                    } else {
                        sequence = (byte) Byte.toUnsignedInt((byte) (sequence << 1));
                        sequence = (byte) (Byte.toUnsignedInt((byte) (sequence | 0x01)));
                    }
                    if (z%8 == 0) {
                        if (z == 8) {
                            if (!(RawMessage.size(sequence) == RawMessage.LENGTH)) {
                                d=1;
                                break;
                            }
                        }
                        bytes[z/8 - 1] = sequence;
                        sequence = 0;
                    }
                }
                if ( d!=1 && RawMessage.of(powerWindow.position()*100, bytes) != null) {
                    d=0;
                    powerWindow.advanceBy(1199);
                    rememredInf=powerWindow.get(0) + powerWindow.get(10) + powerWindow.get(35) + powerWindow.get(45);
                    powerWindow.advance();
                    return RawMessage.of((powerWindow.position()-1200)*100, bytes);
                } else {
                    d=0;
                    powerWindow.advance();
                    sigmaInf = sigmaP;
                    sigmaP = sigmaSup;
                    sigmaV=powerWindow.get(5) + powerWindow.get(15) + powerWindow.get(20) + powerWindow.get(25)+ powerWindow.get(30) + powerWindow.get(40);
                    sigmaSup = powerWindow.get(1) + powerWindow.get(11) + powerWindow.get(36) + powerWindow.get(46);
                }
            } else {
                powerWindow.advance();
                sigmaInf = sigmaP;
                sigmaP = sigmaSup;
                sigmaV=powerWindow.get(5) + powerWindow.get(15) + powerWindow.get(20) + powerWindow.get(25)+ powerWindow.get(30) + powerWindow.get(40);
                sigmaSup = powerWindow.get(1) + powerWindow.get(11) + powerWindow.get(36) + powerWindow.get(46);
            }
        }
        return null;
    }
}