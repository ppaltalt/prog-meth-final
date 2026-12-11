package fishing.util;

import javafx.scene.image.Image;

import java.net.URL;
import java.util.HashMap;

/**
 * Loads pictures from the images folder in resources. Each picture is only loaded
 * once and then kept in a HashMap.
 */
public class ImageLoader {
    private HashMap<String, Image> images = new HashMap<>();

    /**
     * Creates an image loader with no pictures loaded yet.
     */
    public ImageLoader() {
    }

    /**
     * Gets a picture.
     *
     * @param path the path inside the images folder, like "Fish/00.png"
     * @return the picture, or null if it couldn't be loaded
     */
    public Image get(String path) {
        if (!images.containsKey(path)) {
            images.put(path, load(path));
        }
        return images.get(path);
    }

    private Image load(String path) {
        URL url = getClass().getResource("/images/" + path);
        if (url == null) {
            System.out.println("Missing image: " + path);
            return null;
        }
        Image image = new Image(url.toExternalForm());
        if (image.isError()) {
            System.out.println("Could not load image " + path);
            return null;
        }
        return image;
    }
}
