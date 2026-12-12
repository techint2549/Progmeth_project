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
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Loads and plays bundled WAV sound effects with zero-latency pre-opened {@link Clip} pools.
 */
public class SoundManager {

    private static final int POOL_SIZE = 3;

    private final Map<String, Clip[]> clipPools = new HashMap<>();
    private final Map<String, AtomicInteger> poolIndices = new HashMap<>();
    private final ExecutorService audioExecutor = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "pvz-audio");
        t.setDaemon(true);
        return t;
    });
    private boolean muted = false;

    /**
     * Preloads and pre-opens all game sound effects from the classpath.
     */
    public SoundManager() {
        String[] keys = {"plant", "shoot", "freeze", "sun", "explode", "wave", "gameover", "victory"};
        for (String key : keys) {
            preload(key);
        }
    }

    private void preload(String key) {
        try (InputStream raw = getClass().getResourceAsStream("/sounds/" + key + ".wav")) {
            if (raw == null) {
                return;
            }
            byte[] data = raw.readAllBytes();
            Clip[] pool = new Clip[POOL_SIZE];
            for (int i = 0; i < POOL_SIZE; i++) {
                try (AudioInputStream stream = AudioSystem.getAudioInputStream(
                        new BufferedInputStream(new ByteArrayInputStream(data)))) {
                    Clip clip = AudioSystem.getClip();
                    clip.open(stream);
                    pool[i] = clip;
                }
            }
            clipPools.put(key, pool);
            poolIndices.put(key, new AtomicInteger(0));
        } catch (Exception ignored) {
        }
    }

    /**
     * Plays a pre-opened sound effect asynchronously without blocking the JavaFX 60 FPS thread.
     *
     * @param key sound identifier
     */
    public void play(String key) {
        if (muted || !clipPools.containsKey(key)) {
            return;
        }
        Clip[] pool = clipPools.get(key);
        int idx = Math.floorMod(poolIndices.get(key).getAndIncrement(), pool.length);
        Clip clip = pool[idx];
        if (clip == null) {
            return;
        }
        audioExecutor.submit(() -> {
            synchronized (clip) {
                if (clip.isRunning()) {
                    clip.stop();
                }
                clip.flush();
                clip.setFramePosition(0);
                clip.start();
            }
        });
    }

    /**
     * Returns whether audio playback is currently muted.
     *
     * @return {@code true} if muted
     */
    public boolean isMuted() {
        return muted;
    }

    /**
     * Toggles mute state for all sound effects.
     */
    public void toggleMute() {
        muted = !muted;
    }
}