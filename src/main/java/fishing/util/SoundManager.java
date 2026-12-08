package fishing.util;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Plays the game's sound effects from resources/sounds. A sound called "splash" is read from
 * resources/sounds/splash.wav. A missing file or a computer with no sound device is not an error:
 * the sound is just skipped.
 */
public class SoundManager {

    private static final String SOUND_FOLDER = "/sounds/";

    private final Map<String, Clip> clips = new HashMap<>();
    private boolean muted;

    /**
     * Plays a sound from the start.
     *
     * @param name the file name without ".wav", such as "splash"
     */
    public void play(String name) {
        if (muted) {
            return;
        }
        Clip clip = getClip(name);
        if (clip == null) {
            return;
        }
        clip.stop();
        clip.setFramePosition(0);
        clip.start();
    }

    /** @param muted true to turn all sounds off */
    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    /** @return true if sounds are off */
    public boolean isMuted() {
        return muted;
    }

    private Clip getClip(String name) {
        if (!clips.containsKey(name)) {
            clips.put(name, load(name));
        }
        return clips.get(name);
    }

    private Clip load(String name) {
        URL url = SoundManager.class.getResource(SOUND_FOLDER + name + ".wav");
        if (url == null) {
            System.err.println("Sound not found: " + name + ".wav");
            return null;
        }
        try (AudioInputStream input = AudioSystem.getAudioInputStream(url)) {
            Clip clip = AudioSystem.getClip();
            clip.open(input);
            return clip;
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException
                 | IllegalArgumentException e) {
            System.err.println("Could not play " + name + ".wav: " + e.getMessage());
            return null;
        }
    }
}
