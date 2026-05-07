package ch.epfl.javions.gui;

import ch.epfl.javions.ByteString;
import ch.epfl.javions.adsb.Message;
import ch.epfl.javions.adsb.MessageParser;
import ch.epfl.javions.adsb.RawMessage;
import ch.epfl.javions.aircraft.AircraftData;
import ch.epfl.javions.aircraft.AircraftDatabase;
import com.sun.tools.javac.Main;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.net.URLDecoder;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;

class AircraftStateManagerTest {
    public static void main(String[] args) throws IOException {
        AircraftStateManager aircraftStateManager = new AircraftStateManager(null);
        try (DataInputStream s = new DataInputStream(
                new BufferedInputStream(new FileInputStream("resources/messages_20230318_0915.bin")))) {
            byte[] bytes = new byte[RawMessage.LENGTH];
            var aircraftResourceUrl = AircraftStateManagerTest.class.getResource("/aircraft.zip");
            AircraftDatabase aircraftDatabase = new AircraftDatabase(URLDecoder.decode(aircraftResourceUrl.getFile(), UTF_8));
            aircraftStateManager = new AircraftStateManager(aircraftDatabase);
            while (true) {
                long timeStampNs = s.readLong();
                int bytesRead = s.readNBytes(bytes, 0, bytes.length);
                assert bytesRead == RawMessage.LENGTH;
                ByteString message = new ByteString(bytes);
                Message m = MessageParser.parse(new RawMessage(timeStampNs, message));
                aircraftStateManager.updateWithMessage(m);
            }
        } catch (EOFException e) {
            aircraftStateManager.purge();
            System.out.println(aircraftStateManager.states().size());
            for (ObservableAircraftState o : aircraftStateManager.states()) {
                System.out.print(o.getIcaoAddress());
                //System.out.print("    type ="+o.getAircraftData().typeDesignator().string());
                //System.out.print("    reg ="+o.getAircraftData().registration().string());
                //System.out.print("    mod ="+o.getAircraftData().model());
                System.out.print("    " + o.getPosition().toString());
                System.out.print("    alt =" + o.getAltitude());
                System.out.print("    vit =" + o.getVelocity());
                System.out.println();
            }
        }

    }

}
