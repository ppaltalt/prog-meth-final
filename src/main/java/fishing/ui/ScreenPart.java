package fishing.ui;

import fishing.logic.FishingSession;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

/**
 * One part of the lake screen, like the bait panel or the fishing bar.
 * FishingScreen keeps a list of parts and calls draw() on each one, so every
 * part only has to know how to draw itself on the canvas.
 */
public abstract class ScreenPart {
    /** The game window, used to get pictures and the game state. */
    protected GameWindow window;
    /** The fishing session that this part shows. */
    protected FishingSession session;

    /**
     * Creates a screen part.
     *
     * @param window the game window
     * @param session the fishing session
     */
    public ScreenPart(GameWindow window, FishingSession session) {
        this.window = window;
        this.session = session;
    }

    /**
     * Draws this part.
     *
     * @param gc the canvas's graphics context to draw on
     * @param animTime seconds since the screen started, used for small animations
     */
    public abstract void draw(GraphicsContext gc, double animTime);

    /**
     * Draws a picture, or a grey box if the picture is missing.
     *
     * @param gc the graphics context
     * @param path the picture's path inside the images folder
     * @param x left side
     * @param y top side
     * @param width the width
     * @param height the height
     */
    protected void drawPicture(GraphicsContext gc, String path, double x, double y, double width, double height) {
        Image image = window.getImages().get(path);
        if (image != null) {
            gc.drawImage(image, x, y, width, height);
        } else {
            gc.setFill(Color.GRAY);
            gc.fillRect(x, y, width, height);
        }
    }

    /**
     * Draws a white box with a thick dark border.
     *
     * @param gc the graphics context
     * @param x left side
     * @param y top side
     * @param width the width
     * @param height the height
     */
    protected void drawBox(GraphicsContext gc, double x, double y, double width, double height) {
        gc.setFill(Palette.PAPER);
        gc.fillRect(x, y, width, height);
        gc.setStroke(Palette.INK);
        gc.setLineWidth(3);
        gc.strokeRect(x + 1.5, y + 1.5, width - 3, height - 3);
    }

    /**
     * Draws text so that its middle is at centerX.
     *
     * @param gc the graphics context
     * @param text the text
     * @param centerX the x coordinate of the middle of the text
     * @param y the y coordinate of the text's baseline
     */
    protected void drawCenteredText(GraphicsContext gc, String text, double centerX, double y) {
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(text, centerX, y);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    /**
     * Works out how wide some text will be in the font the graphics context is using.
     *
     * @param gc the graphics context
     * @param text the text
     * @return the width in pixels
     */
    protected double getTextWidth(GraphicsContext gc, String text) {
        Text measure = new Text(text);
        measure.setFont(gc.getFont());
        return measure.getLayoutBounds().getWidth();
    }
}
