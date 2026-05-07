package ch.epfl.javions.gui;

import javafx.beans.binding.Bindings;
import javafx.beans.property.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.text.Text;

/**
 * classe qui gère la ligne d'état
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */


public final class StatusLineController {

    private final BorderPane borderPane;
    private final IntegerProperty aircraftCount = new SimpleIntegerProperty();
    private final LongProperty messageCount = new SimpleLongProperty();


    /**
     * constructeur par défaut qui construit le graphe de scène
     */
    public StatusLineController(){

        borderPane = new BorderPane();
        borderPane.getStylesheets().add("status.css");

        Text aircraftCountText = new Text();
        Text messageCountText = new Text();


        aircraftCountText.textProperty().bind(Bindings.createStringBinding(()->
                "Aéronefs visibles : " + getAircraftCount(), aircraftCountProperty()));

        messageCountText.textProperty().bind(Bindings.createStringBinding(()->
                "Messages reçus : " + getMessageCount(), messageCountProperty()));

        borderPane.setLeft(aircraftCountText);
        borderPane.setRight(messageCountText);

    }

    /**
     * @return le panneau conteant la ligne d'état
     */
    public BorderPane pane(){return borderPane;}

    /**
     * @return la propriété contenant le nombre d'aéronefs actuellement visibles
     */
    public IntegerProperty aircraftCountProperty(){return aircraftCount;}

    /**
     * @return la propriété contenant le nombre de messages reçus depuis le début de l'exécution du programme
     */
    public LongProperty messageCountProperty(){return messageCount;}

    /**
     * @return le contenu de la propriété contenant le nombre d'aéronefs actuellement visibles
     */
    public int getAircraftCount(){return aircraftCount.get();}

    /**
     * @return le contenu de la propriété contenant le nombre de messages reçus
     * depuis le début de l'exécution du programme
     */
    public long getMessageCount(){return messageCount.get();}

    /**
     * méthode qui modifie la valeur de la propriété contenant le nombre d'aéronefs actuellement visibles
     * @param value valeur à donner à la propriété
     */
    public void setAircraftCount(int value){aircraftCount.set(value);}

    /**
     * méthode qui modifie la valeur de la propriété contenant le nombre de messages reçus depuis
     * le début de l'exécution du programme
     * @param value valeur à donner à la propriété
     */
    public void setMessageCount(long value){messageCount.set(value);}

}
