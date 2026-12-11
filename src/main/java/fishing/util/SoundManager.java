package fishing.util;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.net.URL;
import java.util.HashMap;

/**
 * Plays the sound effects from the sounds folder in resources.
 * If a sound can't be played (missing file or no speakers) the game just keeps going.
 */
public class SoundManager {
    private HashMap<String, Clip> clips = new HashMap<>();

    /**
     * Creates a sound manager with no sounds loaded yet.
     */
    public SoundManager() {
    }

    /**
     * Plays a sound from the beginning.
     *
     * @param name the file name without ".wav", like "splash"
     */
    public void play(String name) {
        if (!clips.containsKey(name)) {
            clips.put(name, load(name));
        }
        Clip clip = clips.get(name);
        if (clip != null) {
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        }
    }

    /**
     * Closes all the sounds. Called when the game shuts down.
     */
    public void close() {
        for (Clip clip : clips.values()) {
            if (clip != null) {
                clip.close();
            }
        }
        clips.clear();
    }

    private Clip load(String name) {
        URL url = getClass().getResource("/sounds/" + name + ".wav");
        if (url == null) {
            System.out.println("Missing sound: " + name + ".wav");
            return null;
        }
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(url);
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            return clip;
        } catch (Exception e) {
            System.out.println("Could not play " + name + ".wav: " + e.getMessage());
            return null;
        }
    }
}
