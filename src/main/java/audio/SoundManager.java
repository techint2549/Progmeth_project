package audio;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Loads and plays bundled WAV sound effects asynchronously from the classpath.
 */
public class SoundManager {

    private final Map<String, byte[]> soundCache = new HashMap<>();
    private final ExecutorService audioExecutor = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "pvz-audio");
        t.setDaemon(true);
        return t;
    });
    private boolean muted = false;

    public SoundManager() {
        String[] keys = {"plant", "shoot", "freeze", "sun", "explode", "wave", "gameover", "victory"};
        for (String key : keys) {
            preload(key);
        }
    }

    private void preload(String key) {
        try (InputStream raw = getClass().getResourceAsStream("/resources/sounds/" + key + ".wav")) {
            if (raw != null) {
                soundCache.put(key, raw.readAllBytes());
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * Plays a preloaded sound effect on a background thread so rendering stays at 60 FPS.
     *
     * @param key sound identifier
     */
    public void play(String key) {
        if (muted || !soundCache.containsKey(key)) {
            return;
        }
        byte[] data = soundCache.get(key);
        audioExecutor.submit(() -> {
            try (AudioInputStream stream = AudioSystem.getAudioInputStream(
                    new BufferedInputStream(new ByteArrayInputStream(data)))) {
                Clip clip = AudioSystem.getClip();
                clip.open(stream);
                clip.addLineListener(event -> {
                    if (event.getType() == javax.sound.sampled.LineEvent.Type.STOP) {
                        clip.close();
                    }
                });
                clip.start();
            } catch (Exception ignored) {
            }
        });
    }

    public boolean isMuted() {
        return muted;
    }

    public void toggleMute() {
        muted = !muted;
    }
}