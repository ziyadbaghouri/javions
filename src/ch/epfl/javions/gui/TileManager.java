package ch.epfl.javions.gui;


import javafx.scene.image.Image;
import java.io.ByteArrayInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;


/**
 * @author Ziyad BAGHOURI (342896)
 * @author Nada EZZITI (355731)
 */


/**
 */
public final class TileManager {

    private static final int CAPACITY = 100;
    private static final float LOAD_FACTOR = 0.75F;

    private final Path diskCachePath;
    private final String serverName;
    private final Map<TileId , Image > memoryCache = new LinkedHashMap<>(CAPACITY,  LOAD_FACTOR , true);


    /**
     *
     * @param diskCachePath le chemin d'accès au dossier contenant le cache disque.
     * @param serverName le nom du serveur de tuile .
     */
    public TileManager(Path diskCachePath, String serverName){
        this.diskCachePath = diskCachePath;
        this.serverName = serverName;
    }


    /**
     *
     * @param tileId l'indentité de la tuile.
     * @return l'image de la tuile.
     * @throws IOException si il y'a une erreur entrée/sortie.
     */

    public Image imageForTileAt(TileId tileId) throws IOException {
        Image image = memoryCache.get(tileId);
        if(image != null) return image;

        //image cherchée dans le cache disque ...

        URL url = new URL("https://" + serverName + "/" + tileId.zoom() + "/" + tileId.x() + "/" + tileId.y ()+ ".png");
        URLConnection connection = url.openConnection();
        connection.setRequestProperty("User-Agent", "Javions");
        byte[] imageData;


        try(InputStream i = connection.getInputStream()) {
            imageData = i.readAllBytes();
            ByteArrayInputStream input = new ByteArrayInputStream(imageData);
            Image newImage = new Image(input);
            Path directoriesPath = diskCachePath.resolve(tileId.zoom() + "/" + tileId.x() );
            Path filePath  = directoriesPath.resolve( tileId.y() + ".png");

            if (!Files.exists(filePath)) {
                Files.createDirectories(directoriesPath);
                try (FileOutputStream output = new FileOutputStream(filePath.toFile())) {
                    output.write(imageData);
                }
            }

            memoryCache.put(tileId, newImage);
            removeLRU();
            return newImage;
        }
    }


    private void removeLRU(){
        if(memoryCache.size() >= CAPACITY){
            Iterator<TileId> iterator = memoryCache.keySet().iterator();
            iterator.next();
            iterator.remove();
        }
    }


    /**
     *
     * @param zoom niveau de zoom de la tuile.
     * @param x l'indice x de la tuile.
     * @param y l'indice y de la tuile.
     */
    public record TileId(int zoom, int x, int y){
        public static boolean isValid(int zoom, int x, int y ){
            return 0 <=x && x< Math.pow(2, zoom)  && 0 <=y && y<=Math.pow(2, zoom) && zoom >= 0;
        }
    }
}