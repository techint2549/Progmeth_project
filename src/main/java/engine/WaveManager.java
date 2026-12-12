package engine;

import model.zombie.*;

import java.util.ArrayDeque;
import java.util.Optional;
import java.util.Queue;
import java.util.Random;
/**
 * Manages the 5 escalating zombie waves and timed lane spawning.
 */

public class WaveManager {
    public static final int TOTAL_WAVES = 5;
    private static final double SPAWN_INTERVAL_SECONDS = 3.2;

    private final LawnGrid grid;
    private final Random random;
    private final Queue<Zombie> spawnQueue = new ArrayDeque<>();

    private int currentWave = 0;
    private double spawnTimer = 0.0;
    private boolean spawning = false;

    public WaveManager(LawnGrid grid) {
        this(grid, new Random());
    }

    public WaveManager(LawnGrid grid, Random random) {
        this.grid = grid;
        this.random = random;
    }

    public boolean startNextWave() {
        if (spawning || currentWave >= TOTAL_WAVES) {
            return false;
        }
        currentWave++;
        buildWaveQueue(currentWave);
        spawning = true;
        spawnTimer = 0.5;
        return true;
    }

    private void buildWaveQueue(int wave) {
        spawnQueue.clear();
        double startX = grid.getWidthPixels() + 18.0;
        switch (wave) {
            case 1 -> {
                for (int i = 0; i < 4; i++) {
                    int row = random.nextInt(LawnGrid.ROWS);
                    spawnQueue.add(new NormalZombie(row, startX, grid.rowToCenterY(row)));
                }
            }
            case 2 -> {
                for (int i = 0; i < 4; i++) {
                    int row = random.nextInt(LawnGrid.ROWS);
                    spawnQueue.add(new NormalZombie(row, startX, grid.rowToCenterY(row)));
                }
                for (int i = 0; i < 2; i++) {
                    int row = random.nextInt(LawnGrid.ROWS);
                    spawnQueue.add(new ConeheadZombie(row, startX, grid.rowToCenterY(row)));
                }
            }
            case 3 -> {
                for (int i = 0; i < 3; i++) {
                    int row = random.nextInt(LawnGrid.ROWS);
                    spawnQueue.add(new RunnerZombie(row, startX, grid.rowToCenterY(row)));
                }
                for (int i = 0; i < 3; i++) {
                    int row = random.nextInt(LawnGrid.ROWS);
                    spawnQueue.add(new ConeheadZombie(row, startX, grid.rowToCenterY(row)));
                }
            }
            case 4 -> {
                for (int i = 0; i < 3; i++) {
                    int row = random.nextInt(LawnGrid.ROWS);
                    spawnQueue.add(new ConeheadZombie(row, startX, grid.rowToCenterY(row)));
                    int row2 = random.nextInt(LawnGrid.ROWS);
                    spawnQueue.add(new RunnerZombie(row2, startX, grid.rowToCenterY(row2)));
                }
                int bRow = random.nextInt(LawnGrid.ROWS);
                spawnQueue.add(new BucketheadZombie(bRow, startX, grid.rowToCenterY(bRow)));
            }
            default -> {
                for (int i = 0; i < 3; i++) {
                    int r1 = random.nextInt(LawnGrid.ROWS);
                    spawnQueue.add(new RunnerZombie(r1, startX, grid.rowToCenterY(r1)));
                    int r2 = random.nextInt(LawnGrid.ROWS);
                    spawnQueue.add(new ConeheadZombie(r2, startX, grid.rowToCenterY(r2)));
                }
                for (int i = 0; i < 3; i++) {
                    int r3 = random.nextInt(LawnGrid.ROWS);
                    spawnQueue.add(new BucketheadZombie(r3, startX, grid.rowToCenterY(r3)));
                }
            }
        }
    }

    public Optional<Zombie> update(double deltaTime) {
        if (!spawning) {
            return Optional.empty();
        }
        if (spawnQueue.isEmpty()) {
            spawning = false;
            return Optional.empty();
        }
        spawnTimer -= deltaTime;
        if (spawnTimer <= 0.0) {
            spawnTimer = Math.max(1.4, SPAWN_INTERVAL_SECONDS - (currentWave - 1) * 0.35);
            Zombie next = spawnQueue.poll();
            if (spawnQueue.isEmpty()) {
                spawning = false;
            }
            return Optional.ofNullable(next);
        }
        return Optional.empty();
    }

    public int getCurrentWave() {
        return currentWave;
    }

    public int getTotalWaves() {
        return TOTAL_WAVES;
    }

    public boolean isSpawning() {
        return spawning;
    }

    public boolean hasMoreWaves() {
        return currentWave < TOTAL_WAVES;
    }
}
