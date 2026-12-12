package engine;

import model.zombie.Zombie;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WaveManagerTest {
    @Test
    @DisplayName("Wave 1 spawns all 4 zombies sequentially")
    void waveOneSpawnsFourZombies() {
        WaveManager wm = new WaveManager(new LawnGrid(), new Random(42));
        assertTrue(wm.startNextWave());
        assertEquals(1, wm.getCurrentWave());
        assertFalse(wm.startNextWave()); // cannot start while spawning

        int spawned = 0;
        for (int i = 0; i < 20; i++) {
            Optional<Zombie> z = wm.update(1.0);
            if (z.isPresent()) {
                spawned++;
            }
        }
        assertEquals(4, spawned);
        assertFalse(wm.isSpawning());
    }

    @Test
    @DisplayName("Respects TOTAL_WAVES maximum limit")
    void enforcesMaxWaveCount() {
        WaveManager wm = new WaveManager(new LawnGrid(), new Random(42));
        for (int w = 1; w <= WaveManager.TOTAL_WAVES; w++) {
            assertTrue(wm.startNextWave());
            while (wm.isSpawning()) {
                wm.update(2.0);
            }
        }
        assertFalse(wm.hasMoreWaves());
        assertFalse(wm.startNextWave());
    }
}
