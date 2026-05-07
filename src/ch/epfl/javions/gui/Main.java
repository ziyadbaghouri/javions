package ch.epfl.javions.gui;

import ch.epfl.javions.ByteString;
import ch.epfl.javions.adsb.Message;
import ch.epfl.javions.adsb.MessageParser;
import ch.epfl.javions.adsb.RawMessage;
import ch.epfl.javions.aircraft.AircraftDatabase;
import ch.epfl.javions.demodulation.AdsbDemodulator;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.*;
import java.net.URL;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;

/**
 * classe permettant d'afficher la table des aéronefs, qui présente différentes informations à leur sujet.
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */


public final class Main extends Application {

    private final ConcurrentLinkedQueue<Message> messageQueue = new ConcurrentLinkedQueue<>();
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {

        //Obtention de la base de données
        URL u = getClass().getResource("/aircraft.zip");
        assert u != null;
        Path p = Path.of(u.toURI());
        AircraftDatabase database = new AircraftDatabase(p.toString());

        //Construction du graphe de scène
        Path tileCache = Path.of("tile-cache");
        TileManager tileManager = new TileManager(tileCache, "tile.openstreetmap.org");
        MapParameters mapParameters = new MapParameters(8, 33_530, 23_070);
        BaseMapController baseMapController = new BaseMapController(tileManager, mapParameters);

        AircraftStateManager aircraftStateManager = new AircraftStateManager(database);
        ObjectProperty<ObservableAircraftState> sap = new SimpleObjectProperty<>();
        AircraftController aircraftController = new AircraftController(mapParameters, aircraftStateManager.states(), sap);
        StatusLineController statusLineController = new StatusLineController();
        AircraftTableController aircraftTableController = new AircraftTableController(aircraftStateManager.states(), sap);

        statusLineController.aircraftCountProperty().bind(Bindings.size(aircraftStateManager.states()));




        StackPane stackPane = new StackPane(baseMapController.pane(), aircraftController.pane());
        BorderPane borderPane = new BorderPane(aircraftTableController.pane(), statusLineController.pane(), null, null, null);
        SplitPane splitPane = new SplitPane(stackPane,borderPane);
        splitPane.setOrientation(Orientation.VERTICAL);

        primaryStage.setTitle("Javions");
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);


        primaryStage.setScene(new Scene(splitPane));
        primaryStage.show();




        Parameters parameters = getParameters();
        List<String> arguments = parameters.getRaw();
        boolean readFromStandardInput = arguments.isEmpty();

        Thread messageThread = new Thread(() -> {
            try {
                InputStream reader;
                if (readFromStandardInput) {
                    reader = System.in;
                    AdsbDemodulator demodulator = new AdsbDemodulator(reader);
                    RawMessage m;
                    Message message;
                    while ((m = demodulator.nextMessage()) != null){
                        if((message=MessageParser.parse(m))!= null){
                            messageQueue.add(message);
                        }
                    }
                } else {
                    String fileName = arguments.get(0);
                    reader = new DataInputStream(new BufferedInputStream(new FileInputStream(fileName)));
                    long startTime = System.currentTimeMillis();
                    byte[] bytes = new byte[RawMessage.LENGTH];
                    while (true) {
                        long timeStampNs = ((DataInputStream) reader).readLong();
                        int bytesRead = reader.readNBytes(bytes, 0, bytes.length);
                        assert bytesRead == RawMessage.LENGTH;
                        ByteString message = new ByteString(bytes);
                        RawMessage m = new RawMessage(timeStampNs, message);
                        long sleepDuration = timeStampNs/1_000_000 - System.currentTimeMillis() + startTime;
                        if (sleepDuration > 0) {
                            try {
                                Thread.sleep(sleepDuration);
                            } catch (InterruptedException e) {
                                throw new Error();
                            }
                        }
                        Message message1 = MessageParser.parse(m);
                        if(message1!=null){
                            messageQueue.add(message1);
                        }
                    }
                }
            } catch (IOException e) {}
        });
        messageThread.setDaemon(true);
        messageThread.start();


        AnimationTimer animationTimer = new AnimationTimer() {
            private long lastPurgeTime = 0;
            @Override
            public void handle(long now) {

                if(sap.get() != null) {
                    Consumer<ObservableAircraftState> consumer = (event) -> {
                        baseMapController.centerOn(sap.get().getPosition());
                    };

                    aircraftTableController.setOnDoubleClick(consumer);
                }

                Message message;
                try {
                    while (!(messageQueue.isEmpty())) {
                        message = messageQueue.poll();
                        aircraftStateManager.updateWithMessage(message);
                        statusLineController.messageCountProperty().set(statusLineController.getMessageCount()+1);
                        if (now - lastPurgeTime >= 1_000_000_000L) {
                            aircraftStateManager.purge();
                            lastPurgeTime = now;
                        }
                    }
                }catch (IOException e){}
            }
        };
        animationTimer.start();
    }
}