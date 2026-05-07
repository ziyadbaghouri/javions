package ch.epfl.javions.gui;


import ch.epfl.javions.Units;
import ch.epfl.javions.WebMercator;
import ch.epfl.javions.adsb.CallSign;
import ch.epfl.javions.aircraft.*;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.binding.DoubleBinding;
import javafx.beans.binding.StringBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.ObservableSet;
import javafx.collections.SetChangeListener;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;


public final class AircraftController {
    private final MapParameters mapParameters;
    private final ObservableSet<ObservableAircraftState> observableSet;
    private ObjectProperty<ObservableAircraftState> aircraftStateSelected;
    private final Pane pane;

    public AircraftController(MapParameters mapParameters
            ,ObservableSet<ObservableAircraftState> observableSet
            ,ObjectProperty<ObservableAircraftState> aircraftState) {
        this.mapParameters = mapParameters;
        this.observableSet = observableSet;
        this.aircraftStateSelected = aircraftState;
        pane = new Pane();
        pane.setPickOnBounds(false);
        pane.getStylesheets().add("aircraft.css");
        observableSet.addListener((SetChangeListener<ObservableAircraftState>) change ->{
            if(change.wasAdded()){
                //System.out.println("was added");
                ObservableAircraftState elementToAdd = change.getElementAdded();
                Group aircraftGroup = icon(elementToAdd);
                aircraftGroup.setId(elementToAdd.getIcaoAddress().string());
                pane.getChildren().add(aircraftGroup);
            }else if(change.wasRemoved()){
                //System.out.println("was removed");
                ObservableAircraftState elementToDelete = change.getElementRemoved();
                IcaoAddress oaciAddress = elementToDelete.getIcaoAddress();
                pane.getChildren().removeIf( node -> node.getId().equals(oaciAddress.string()));
            }
        });
    }
    public Pane pane(){
        return pane;
    }

    private Group icon(ObservableAircraftState observableAircraftState){
        AircraftData aircraftData = observableAircraftState.getAircraftData();
        AircraftIcon aircraftIcon ;
        if(aircraftData == null){
            aircraftIcon = AircraftIcon.iconFor(new AircraftTypeDesignator("")
                    , new AircraftDescription("")
                    , observableAircraftState.getCategory()
                    , WakeTurbulenceCategory.UNKNOWN);
        }else{
            aircraftIcon = AircraftIcon.iconFor(aircraftData.typeDesignator()
                    ,aircraftData.description()
                    ,observableAircraftState.getCategory()
                    ,aircraftData.wakeTurbulenceCategory());
        }
        SVGPath iconPath = new SVGPath();
        iconPath.getStyleClass().add("aircraft");
        iconPath.setContent(aircraftIcon.svgPath());
        if(aircraftIcon.canRotate()){
            iconPath.rotateProperty().bind(Bindings.createDoubleBinding(() ->
                            Units.convertTo(observableAircraftState.getTrackOrHeading(), Units.Angle.DEGREE),
                    observableAircraftState.trackOrHeadingProperty()));
        }
        ObjectProperty<Color> colorObjectProperty = new SimpleObjectProperty<>(ColorRamp.PLASMA.at(Math.pow(observableAircraftState.getAltitude()/12000,1d/3)));
        iconPath.fillProperty().bind(colorObjectProperty);
        observableAircraftState.altitudeProperty().addListener((observable, oldValue, newValue) -> {
            double altitude =  Math.pow(newValue.doubleValue()/12000,1d/3);
            Color color = ColorRamp.PLASMA.at(altitude);
            colorObjectProperty.set(color);
        });
        iconPath.setStroke(Color.BLACK);
        Text text = new Text();
        Rectangle rectangle = new Rectangle();
        rectangle.widthProperty().bind(text.layoutBoundsProperty().map(b -> b.getWidth() + 4));
        rectangle.heightProperty().bind(text.layoutBoundsProperty().map(b -> b.getHeight() + 4));
        StringBinding velocityText = Bindings.createStringBinding(() -> {
            double velocity = observableAircraftState.getVelocity();
            if (Double.isNaN(velocity)) {
                return "? km/h";
            } else {
                return (int) Units.convertTo(velocity, Units.Speed.KILOMETER_PER_HOUR) + " km/h";
            }
        }, observableAircraftState.velocityProperty());

        StringBinding altitudeText = Bindings.createStringBinding(() -> (int)observableAircraftState.getAltitude() + " m", observableAircraftState.altitudeProperty());


        CallSign callsign = observableAircraftState.getCallSign();
        String aircraftIdentifier = observableAircraftState.getIcaoAddress().string();
        if(aircraftData != null){
            aircraftIdentifier = aircraftData.registration().string();
        }else if(callsign!= null){
            aircraftIdentifier = callsign.string();
        }
        String finalAircraftIdentifier = aircraftIdentifier;
        text.textProperty().bind(Bindings.createStringBinding(
                () -> finalAircraftIdentifier + "\n" + velocityText.get() + "\u2002" + altitudeText.get(),
                velocityText, altitudeText));


        Group etiquette = new Group(rectangle,text);
        iconPath.setOnMouseClicked(event -> {
            aircraftStateSelected.set(observableAircraftState);
        });

        BooleanBinding visibleBindingEtiquette = Bindings.createBooleanBinding(
                () -> mapParameters.getZoom() >= 11 || aircraftStateSelected.isEqualTo(observableAircraftState).get(),
                mapParameters.zoomProperty(),
                aircraftStateSelected
        );

        etiquette.visibleProperty().bind(visibleBindingEtiquette);

        etiquette.getStyleClass().add("label");
        Group etiquetteAndIcon = new Group(etiquette,iconPath);
        DoubleBinding xBinding = Bindings.createDoubleBinding(() -> WebMercator.x(mapParameters.getZoom(), observableAircraftState.getPosition().longitude()), mapParameters.zoomProperty(), observableAircraftState.positionProperty());
        DoubleBinding yBinding = Bindings.createDoubleBinding(() -> WebMercator.y(mapParameters.getZoom(), observableAircraftState.getPosition().latitude()), mapParameters.zoomProperty(), observableAircraftState.positionProperty());
        etiquetteAndIcon.layoutXProperty().bind(mapParameters.minXProperty().subtract(xBinding).negate());
        etiquetteAndIcon.layoutYProperty().bind(mapParameters.minYProperty().subtract(yBinding).negate());




        Group trajectory = trajectory(observableAircraftState);
        trajectory.visibleProperty().bind(aircraftStateSelected.isEqualTo(observableAircraftState));
        trajectory.getStyleClass().add("trajectory");

        Group groupOaci = new Group(trajectory,etiquetteAndIcon);
        groupOaci.viewOrderProperty().bind(observableAircraftState.altitudeProperty().negate());

        return groupOaci;
    }

    private Group trajectory(ObservableAircraftState observableAircraftState){

        Group trajectory = new Group();

        ObservableList<ObservableAircraftState.AirbornePos> trajectoryList = observableAircraftState.trajectoryProperty();
        trajectoryList.addListener((ListChangeListener < ? super ObservableAircraftState.AirbornePos>) change -> drawLines(trajectory,trajectoryList));

        mapParameters.zoomProperty().addListener(change -> drawLines(trajectory,trajectoryList));
        mapParameters.minXProperty().addListener(change -> drawLines(trajectory,trajectoryList));
        mapParameters.minYProperty().addListener(change -> drawLines(trajectory,trajectoryList));

        return trajectory;
    }

    private void drawLines(Group trajectory, ObservableList<ObservableAircraftState.AirbornePos> trajectoryList){
        trajectory.getChildren().clear();
        if(trajectoryList.size()>1){

            double startingX = WebMercator.x(mapParameters.getZoom(), trajectoryList.get(0).position().longitude()) - mapParameters.getMinX();
            double startingY = WebMercator.y(mapParameters.getZoom(), trajectoryList.get(0).position().latitude())  - mapParameters.getMinY();

            double altitudeDebut = trajectoryList.get(0).altitude();

            for(int i = 1; i< trajectoryList.size(); i++){

                Line line = new Line();
                double altitudeFin = trajectoryList.get(i).altitude();

                Color colorBegin = ColorRamp.PLASMA.at(Math.pow((altitudeDebut/12000),1d/3));
                Color colorEnd = ColorRamp.PLASMA.at(Math.pow((altitudeFin/12000),1d/3));

                if(altitudeDebut == altitudeFin){
                    line.setStroke(colorBegin);
                }else {
                    Stop s1 = new Stop(0,colorBegin);
                    Stop s2 = new Stop(1,colorEnd);
                    line.setStroke(new LinearGradient(0,0,1,0,true, CycleMethod.NO_CYCLE,s1,s2));
                }


                line.setStartX(startingX);
                line.setStartY(startingY);

                double endingX = WebMercator.x(mapParameters.getZoom(), trajectoryList.get(i).position().longitude()) - mapParameters.getMinX();
                double endingY = WebMercator.y(mapParameters.getZoom(), trajectoryList.get(i).position().latitude())- mapParameters.getMinY();

                line.setEndX(endingX);
                line.setEndY(endingY);

                trajectory.getChildren().add(line);

                altitudeDebut = altitudeFin;

                startingX = endingX;
                startingY = endingY;
            }
        }
    }
}