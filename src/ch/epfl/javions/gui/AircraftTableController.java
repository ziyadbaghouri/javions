package ch.epfl.javions.gui;


import ch.epfl.javions.Units;
import ch.epfl.javions.adsb.CallSign;
import ch.epfl.javions.aircraft.AircraftDescription;
import ch.epfl.javions.aircraft.AircraftRegistration;
import ch.epfl.javions.aircraft.AircraftTypeDesignator;
import ch.epfl.javions.aircraft.IcaoAddress;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.value.ObservableValue;
import javafx.collections.ObservableSet;
import javafx.collections.SetChangeListener;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseButton;
import javafx.util.Callback;


import java.text.NumberFormat;
import java.text.ParseException;
import java.util.function.Consumer;

import static javafx.scene.control.TableView.CONSTRAINED_RESIZE_POLICY_SUBSEQUENT_COLUMNS;

/**
 * classe permettant d'afficher la table des aéronefs, qui présente différentes informations à leur sujet
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */


public final class AircraftTableController {

    private final ObservableSet<ObservableAircraftState> observableSet;
    private final ObjectProperty<ObservableAircraftState> aircraftState;
    private final NumberFormat nf;
    private final TableView<ObservableAircraftState> table;

    private final static double WIDTH_NUMERIC_COLUMNS = 85;
    private final static int NO_FRACTION_DIGIT = 0;
    private final static int FOUR_FRACTION_DIGIT = 4;
    private final static int DOUBLE_CLICK_VALUE = 2;
    private boolean isDoubleClicked = false;

    /**
     * constructeur de la table des aéronefs
     *
     * @param observableSet l'ensemble (observable mais non modifiable) des états des aéronefs
     *                      qui doivent apparaître sur la vue
     * @param aircraftState propriété JavaFX contenant l'état de l'aéronef sélectionné
     */
    public AircraftTableController(ObservableSet<ObservableAircraftState> observableSet,
                                   ObjectProperty<ObservableAircraftState> aircraftState) {
        this.observableSet = observableSet;
        this.aircraftState = aircraftState;
        nf = NumberFormat.getInstance();
        table = new TableView<>();
        table.getStyleClass().add("aircraft.css");
        table.setColumnResizePolicy(CONSTRAINED_RESIZE_POLICY_SUBSEQUENT_COLUMNS);
        table.setTableMenuButtonVisible(true);

        table.getColumns().add(createTextColumn("OACI", 60, f -> new ReadOnlyObjectWrapper<>(f.getValue().getIcaoAddress()).map(IcaoAddress::string)));

        table.getColumns().add(createTextColumn("Indicatif", 70, f -> f.getValue().callSignProperty().map(CallSign::string)));

        table.getColumns().add(createTextColumn("Immatriculation", 90, f -> {
                    if (f.getValue().getAircraftData() == null) {
                        return null;
                    } else {
                        return new ReadOnlyObjectWrapper<>(f.getValue().getAircraftData().registration()).map(AircraftRegistration::string);
                    }
                }
        ));

        table.getColumns().add(createTextColumn("Modèle", 230, f -> {
                    if (f.getValue().getAircraftData() == null) {
                        return null;
                    } else {
                        return new ReadOnlyObjectWrapper<>(f.getValue().getAircraftData().model());
                    }
                }
        ));
        table.getColumns().add(createTextColumn("Type", 50, f -> {
                    if (f.getValue().getAircraftData() == null) {
                        return null;
                    } else {
                        return new ReadOnlyObjectWrapper<>(f.getValue().getAircraftData().typeDesignator()).map(AircraftTypeDesignator::string);
                    }
                }
        ));
        table.getColumns().add(createTextColumn("Description", 70, f -> {
                    if (f.getValue().getAircraftData() == null) {
                        return null;
                    } else {
                        return new ReadOnlyObjectWrapper<>(f.getValue().getAircraftData().description()).map(AircraftDescription::string);
                    }
                }
        ));

        table.getColumns().add(createNumericColumn("Longitude(°)", f -> {
            nf.setMinimumFractionDigits(NO_FRACTION_DIGIT);
            nf.setMaximumFractionDigits(FOUR_FRACTION_DIGIT);
            return Bindings.createStringBinding(() -> nf.format(Units.convertTo(f.getValue().getPosition().longitude(), Units.Angle.DEGREE)), f.getValue().positionProperty());
        }));

        table.getColumns().add(createNumericColumn("Latitude(°)", f -> {
            nf.setMinimumFractionDigits(NO_FRACTION_DIGIT);
            nf.setMaximumFractionDigits(FOUR_FRACTION_DIGIT);
            return Bindings.createStringBinding(() -> nf.format(Units.convertTo(f.getValue().getPosition().latitude(), Units.Angle.DEGREE)), f.getValue().positionProperty());
        }));

        table.getColumns().add(createNumericColumn("Altitude(m)", f -> {
            nf.setMaximumFractionDigits(NO_FRACTION_DIGIT);
            return Bindings.createStringBinding(() -> nf.format(f.getValue().altitudeProperty().getValue()), f.getValue().altitudeProperty());
        }));

        table.getColumns().add(createNumericColumn("Vitesse(km/h)", f -> {
            nf.setMaximumFractionDigits(NO_FRACTION_DIGIT);
            return Bindings.createStringBinding(() -> nf.format(Units.convertTo(f.getValue().getVelocity(), Units.Speed.KILOMETER_PER_HOUR)), f.getValue().velocityProperty());
        }));


        this.observableSet.addListener((SetChangeListener<ObservableAircraftState>) change -> {
            if (change.wasAdded()) {
                table.getItems().add(change.getElementAdded());
                table.sort();
            } else if (change.wasRemoved()) {
                table.getItems().remove(change.getElementRemoved());
            }
        });

        this.aircraftStateProperty().addListener(change2 -> {
            table.getSelectionModel().select(getAircraftState());
            if(table.getSelectionModel().selectedItemProperty()  != aircraftStateProperty()){
                table.scrollTo(getAircraftState());
            }

        });

        table.getSelectionModel().selectedItemProperty().addListener(change3 -> {
            setAircraftState(table.getSelectionModel().getSelectedItem());
        });


        table.setOnMouseClicked(e -> {
            if (e.getClickCount() == DOUBLE_CLICK_VALUE && e.getButton() == MouseButton.PRIMARY) {
                isDoubleClicked = true;
            }
        });
    }


    /**
     * @return le tableau JavaFX affichant des informations sur les aéronefs
     */
    public TableView<ObservableAircraftState> pane() {
        return table;
    }

    /**
     * méthode qui retourne une ReadOnlyObjectProperty représentant la propriété de l'état observable
     * de l'aéronef sélectionné dans le tableau
     *
     * @return la propriété de zoom de type ReadOnlyIntegerProperty
     */
    public ReadOnlyObjectProperty aircraftStateProperty() {
        return aircraftState;
    }

    /**
     * méthode qui retourne la valeur de la propriété de l'état observable de l'aéronef sélectionné dans le tableau
     *
     * @return la propriété de zoom de type ReadOnlyIntegerProperty
     */
    public ObservableAircraftState getAircraftState() {
        return aircraftState.get();
    }

    /**
     * méthode qui modifie la valeur de la propriété de l'état observable de l'aéronef sélectionné dans le tableau
     * avec celle passée en argument
     *
     * @param value valeur à donner à la propriété
     */
    public void setAircraftState(ObservableAircraftState value) {
        aircraftState.set(value);
    }


    /**
     * méthode qui appelle la méthode accept du consumer en paramètre lorsqu'un clic double est effectué sur la table
     * et qu'un aéronef est actuellement sélectionné, en lui passant en argument l'état de cet aéronef
     *
     * @param consumer
     */
    public void setOnDoubleClick(Consumer<ObservableAircraftState> consumer) {
        if (isDoubleClicked && aircraftStateProperty() != null ) {
            consumer.accept(getAircraftState());
            isDoubleClicked = false;
        }

    }

    private TableColumn<ObservableAircraftState, String> createTextColumn(String string,
                                                                          double width,
                                                                          Callback<TableColumn.CellDataFeatures<ObservableAircraftState, String>, ObservableValue<String>> value) {
        TableColumn<ObservableAircraftState, String> column = new TableColumn<>(string);
        column.setPrefWidth(width);
        column.setCellValueFactory(value);

        return column;
    }

    private TableColumn<ObservableAircraftState, String> createNumericColumn(String string,
                                                                             Callback<TableColumn.CellDataFeatures<ObservableAircraftState, String>, ObservableValue<String>> value) {
        TableColumn<ObservableAircraftState, String> column = new TableColumn<>(string);
        column.setPrefWidth(WIDTH_NUMERIC_COLUMNS);
        column.getStyleClass().add("numeric");
        column.setComparator((s1, s2) -> {

            if (s1.isEmpty() || s2.isEmpty()) {
                return s1.compareTo(s2);
            } else {
                try {
                    long d1 = (long) nf.parse(s1);
                    long d2 = (long) nf.parse(s2);

                    return Long.compare(d1, d2);
                } catch (ParseException e) {
                    throw new Error(e);
                }
            }
        });

        column.setCellValueFactory(value);
        return column;
    }

}
