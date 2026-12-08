package fishing.util;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads pictures from resources/images and keeps them so each file is read only once.
 * A missing picture returns null, and the screens draw a placeholder shape instead.
 */
public class ImageLoader {

    private static final String IMAGE_FOLDER = "/images/";

    private final Map<String, BufferedImage> cache = new HashMap<>();

    /**
     * @param path the file's path inside resources/images, such as "fish/carp.png"
     * @return the picture, or null if the file is missing
     */
    public BufferedImage get(String path) {
        if (!cache.containsKey(path)) {
            cache.put(path, load(path));
        }
        return cache.get(path);
    }

    private BufferedImage load(String path) {
        URL url = ImageLoader.class.getResource(IMAGE_FOLDER + path);
        if (url == null) {
            return null;
        }
        try {
            return ImageIO.read(url);
        } catch (IOException e) {
            System.err.println("Could not read image " + path + ": " + e.getMessage());
            return null;
        }
    }
}
