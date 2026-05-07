package ch.epfl.javions.gui;


import ch.epfl.javions.GeoPos;
import ch.epfl.javions.WebMercator;
import javafx.application.Platform;
import javafx.beans.property.LongProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import java.io.IOException;


/**
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */


/**
 * Cette classe gère l'affichage et l'interaction avec le fond de carte.
 */
public final class BaseMapController {

    private final static int TILE_SIZE = 256;

    private final TileManager tileManager;
    private final MapParameters mapParameters;

    private final Canvas canvas;
    private final Pane pane;

    private boolean redrawNeeded = true;


    /**
     *
     * @param tileManager le gestionnaire de tuiles à utiliser pour obtenir les tuiles de la carte.
     * @param mapParameters les paramètres de la portion visible de la carte.
     */

    public BaseMapController(TileManager tileManager, MapParameters mapParameters) {

        this.tileManager = tileManager;
        this.mapParameters = mapParameters;

        canvas = new Canvas();
        pane = new Pane(canvas);

        canvas.widthProperty().bind(pane.widthProperty());
        canvas.heightProperty().bind(pane.heightProperty());

        canvas.widthProperty().addListener(value -> redrawOnNextPulse());
        canvas.heightProperty().addListener(value -> redrawOnNextPulse());

        mapParameters.minXProperty().addListener(value -> redrawOnNextPulse());
        mapParameters.minYProperty().addListener(value -> redrawOnNextPulse());
        mapParameters.zoomProperty().addListener(value -> redrawOnNextPulse());


        canvas.sceneProperty().addListener((p, oldS, newS) -> {
            assert oldS == null;
            newS.addPreLayoutPulseListener(this::redrawIfNeeded);
        });

        LongProperty minScrollTime = new SimpleLongProperty();

        pane.setOnScroll(e -> {

            int zoomDelta = (int) Math.signum(e.getDeltaY());
            if (zoomDelta == 0) return;

            long currentTime = System.currentTimeMillis();
            if (currentTime < minScrollTime.get()) return;
            minScrollTime.set(currentTime + 20);

            double oldX = e.getX();
            double oldY = e.getY();

            mapParameters.scroll(oldX, oldY);
            mapParameters.changeZoomLevel(zoomDelta);
            mapParameters.scroll(-oldX, -oldY);
        });

        ObjectProperty<Point2D> point2DObjectProperty = new SimpleObjectProperty<>();
        pane.setOnMousePressed(event -> {
            point2DObjectProperty.set(new Point2D(event.getX(), event.getY()));
        });

        pane.setOnMouseDragged(e -> {
            Point2D point2D1 = point2DObjectProperty.get().subtract(e.getX(), e.getY());
            mapParameters.scroll(point2D1.getX(), point2D1.getY());
            point2DObjectProperty.set(new Point2D(e.getX(), e.getY()));
        });
    }


    /**
     *
     * @return  le panneau JavaFX affichant le fond de carte.
     */
    public Pane pane() {
        return pane;
    }


    /**
     * Déplace la portion visible de la carte afin qu'elle soit centrée en ce point donné.
     *
     * @param geoPos un point à la surface de la Terre, de type GeoPos.
     */
    public void centerOn(GeoPos geoPos) {
        double x = WebMercator.x(mapParameters.getZoom(), geoPos.longitude());
        double y = WebMercator.y(mapParameters.getZoom(), geoPos.latitude());
        double xVect = x -  mapParameters.getMinX() - canvas.getWidth() / 2;
        double yVect = y -  mapParameters.getMinY() - canvas.getHeight() / 2;
        mapParameters.scroll(xVect,yVect);
    }

    private void redrawIfNeeded() {
        if (!redrawNeeded) return;
        redrawNeeded = false;
        draw();
    }

    private void redrawOnNextPulse() {
        redrawNeeded = true;
        Platform.requestNextPulse();
    }

    private void draw() {
        int imageX = (int) Math.floor(mapParameters.getMinX() / TILE_SIZE);
        int imageY = (int) Math.floor(mapParameters.getMinY() / TILE_SIZE);
        int zoom = mapParameters.getZoom();
        GraphicsContext graphicsContext = canvas.getGraphicsContext2D();
        try {
            for (int i = 0; i <= (int) (pane.getWidth() / TILE_SIZE) +1; i++) {
                for (int j = 0; j <= (int) (pane.getHeight() / TILE_SIZE) +1 ; j++) {
                    if (TileManager.TileId.isValid(zoom, imageX + i, imageY + j)) {
                        Image image = tileManager.imageForTileAt(new TileManager.TileId(zoom, imageX + i, imageY + j));
                        graphicsContext.drawImage(image, imageX * TILE_SIZE +  i * TILE_SIZE - mapParameters.getMinX(),
                                imageY * TILE_SIZE + j *TILE_SIZE - mapParameters.getMinY());
                    }
                }
            }
        } catch (IOException e) {
        }
    }
}