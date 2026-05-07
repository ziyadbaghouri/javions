package ch.epfl.javions.gui;


import ch.epfl.javions.Preconditions;
import javafx.scene.paint.Color;
import java.util.List;


/**
 * Une classe représentant un dégradé de couleurs, spécifié par une séquence de couleurs JavaFX.
 *
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */
public final class ColorRamp {


    /**
     * Un dégradé de couleurs prédéfini, nommé PLASMA ,ce dégradé contient 32 couleurs allant du bleu foncé au jaune clair.
     */
    public static final ColorRamp PLASMA = new ColorRamp(
            Color.valueOf("0x0d0887ff"), Color.valueOf("0x220690ff"),
            Color.valueOf("0x320597ff"), Color.valueOf("0x40049dff"),
            Color.valueOf("0x4e02a2ff"), Color.valueOf("0x5b01a5ff"),
            Color.valueOf("0x6800a8ff"), Color.valueOf("0x7501a8ff"),
            Color.valueOf("0x8104a7ff"), Color.valueOf("0x8d0ba5ff"),
            Color.valueOf("0x9814a0ff"), Color.valueOf("0xa31d9aff"),
            Color.valueOf("0xad2693ff"), Color.valueOf("0xb6308bff"),
            Color.valueOf("0xbf3984ff"), Color.valueOf("0xc7427cff"),
            Color.valueOf("0xcf4c74ff"), Color.valueOf("0xd6556dff"),
            Color.valueOf("0xdd5e66ff"), Color.valueOf("0xe3685fff"),
            Color.valueOf("0xe97258ff"), Color.valueOf("0xee7c51ff"),
            Color.valueOf("0xf3874aff"), Color.valueOf("0xf79243ff"),
            Color.valueOf("0xfa9d3bff"), Color.valueOf("0xfca935ff"),
            Color.valueOf("0xfdb52eff"), Color.valueOf("0xfdc229ff"),
            Color.valueOf("0xfccf25ff"), Color.valueOf("0xf9dd24ff"),
            Color.valueOf("0xf5eb27ff"), Color.valueOf("0xf0f921ff"));

    private final List<Color> colors;


    /**
     * Crée un  dégradé de couleurs avec les couleurs spécifiées en arguments.
     *
     * @param colors une séquence variable de couleurs JavaFX.
     * @throws IllegalArgumentException si la séquence ne contient pas au moins deux couleurs.
     */
    public ColorRamp (Color ... colors ){
        this(List.of(colors));
    }


    /**
     * Crée un  dégradé de couleurs avec les couleurs spécifiées en arguments.
     *
     *  @param colors une liste de couleurs JavaFX.
     * @throws IllegalArgumentException si la séquence ne contient pas au moins deux couleurs.
     */
    public ColorRamp (List<Color> colors){
        Preconditions.checkArgument(colors.size() > 1);
        this.colors = colors;
    }


    /**
     *
     * @param value value correspandant à une seule couleur ou bien un mélange entre deux.
     * @return la couleur correpandante ou bien le melange correspandant.
     */
    public Color at(double value) {
        if (value <= 0) {
            return colors.get(0);
        } else if (value >= 1) {
            return colors.get(colors.size() - 1);
        } else {
            int i = (int) (value * (colors.size() - 1));
            double ratio = (value - (double) i / (colors.size() - 1)) * (colors.size() - 1);
            return colors.get(i).interpolate(colors.get(i + 1), ratio);
        }
    }
}