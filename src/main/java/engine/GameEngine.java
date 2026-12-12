package engine;

import model.SunProducer;
import model.SunToken;
import model.plant.*;
import model.projectile.FrozenPea;
import model.projectile.Pea;
import model.zombie.Zombie;

import java.util.*;
/**
 * Core pure-Java game engine managing the 5x9 lawn, sun economy, cooldowns,
 * entity updates, wave progression, and victory or game-over states.
 */

public class GameEngine {
    public static final int STARTING_SUN = 150;
    private static final double SKY_SUN_INTERVAL = 7.5;

    private final LawnGrid grid;
    private final WaveManager waveManager;
    private final Random random;

    private final List<Plant> plants = new ArrayList<>();
    private final List<Zombie> zombies = new ArrayList<>();
    private final List<Pea> peas = new ArrayList<>();
    private final List<SunToken> sunTokens = new ArrayList<>();
    private final Map<PlantType, Double> seedCooldowns = new EnumMap<>(PlantType.class);

    private int sun = STARTING_SUN;
    private int score = 0;
    private double skySunTimer = 4.0;
    private double waveAutoDelay = 5.0;
    private GameStatus status = GameStatus.PLAYING;
    private GameEventListener eventListener;

    public GameEngine() {
        this(new LawnGrid(), new Random());
    }

    public GameEngine(LawnGrid grid, Random random) {
        this.grid = grid;
        this.random = random;
        this.waveManager = new WaveManager(grid, random);
        for (PlantType type : PlantType.values()) {
            seedCooldowns.put(type, 0.0);
        }
    }

    public void setEventListener(GameEventListener listener) {
        this.eventListener = listener;
    }

    private void emitSound(String key) {
        if (eventListener != null) {
            eventListener.onSoundEffect(key);
        }
    }

    public boolean plantSeed(PlantType type, int row, int col) {
        if (status != GameStatus.PLAYING || type == null || !grid.isInBounds(row, col)) {
            return false;
        }
        if (getPlantAt(row, col).isPresent()) {
            return false;
        }
        if (sun < type.getSunCost() || getSeedCooldown(type) > 0.0) {
            return false;
        }

        double cx = grid.colToCenterX(col);
        double cy = grid.rowToCenterY(row);
        Plant plant = createPlant(type, row, col, cx, cy);
        plants.add(plant);
        sun -= type.getSunCost();
        seedCooldowns.put(type, type.getRechargeSeconds());
        emitSound("plant");
        return true;
    }

    private Plant createPlant(PlantType type, int row, int col, double cx, double cy) {
        return switch (type) {
            case SUNFLOWER -> new Sunflower(row, col, cx, cy);
            case PEASHOOTER -> new Peashooter(row, col, cx, cy);
            case SNOW_PEA -> new SnowPea(row, col, cx, cy);
            case WALL_NUT -> new WallNut(row, col, cx, cy);
            case CHERRY_BOMB -> new CherryBomb(row, col, cx, cy);
        };
    }

    public boolean removePlant(int row, int col) {
        Optional<Plant> existing = getPlantAt(row, col);
        if (existing.isPresent()) {
            plants.remove(existing.get());
            emitSound("plant");
            return true;
        }
        return false;
    }

    public boolean collectSunAt(double clickX, double clickY) {
        for (SunToken token : sunTokens) {
            if (!token.isCollected() && token.contains(clickX, clickY)) {
                token.collect();
                sun += token.getValue();
                emitSound("sun");
                return true;
            }
        }
        return false;
    }

    public boolean startNextWave() {
        if (status != GameStatus.PLAYING || waveManager.isSpawning() || !zombies.isEmpty()) {
            return false;
        }
        boolean started = waveManager.startNextWave();
        if (started) {
            emitSound("wave");
        }
        return started;
    }

    public void update(double deltaTime) {
        if (status != GameStatus.PLAYING || deltaTime <= 0.0) {
            return;
        }

        // 1. Update seed packet cooldowns
        for (PlantType type : PlantType.values()) {
            double cd = seedCooldowns.get(type);
            if (cd > 0.0) {
                seedCooldowns.put(type, Math.max(0.0, cd - deltaTime));
            }
        }

        boolean waveActive = waveManager.isSpawning() || !zombies.isEmpty();

        // 2. Spawn periodic sky suns (only while a wave is active)
        if (waveActive) {
            skySunTimer -= deltaTime;
            if (skySunTimer <= 0.0) {
                skySunTimer = SKY_SUN_INTERVAL;
                double sx = 70.0 + random.nextDouble() * (grid.getWidthPixels() - 140.0);
                double targetY = 70.0 + random.nextDouble() * (grid.getHeightPixels() - 120.0);
                sunTokens.add(new SunToken(sx, 20.0, targetY, 25));
            }
        }

        // 3. Auto-start wave 1 after brief prep time, or spawn scheduled zombies
        if (waveManager.getCurrentWave() == 0) {
            waveAutoDelay -= deltaTime;
            if (waveAutoDelay <= 0.0) {
                startNextWave();
            }
        } else {
            waveManager.update(deltaTime).ifPresent(zombies::add);
        }

        // 4. Update plants polymorphically
        Iterator<Plant> plantIt = plants.iterator();
        while (plantIt.hasNext()) {
            Plant plant = plantIt.next();
            if (!plant.isAlive()) {
                plantIt.remove();
                continue;
            }
            if (waveActive && plant instanceof SunProducer producer && producer.updateSunProduction(deltaTime)) {
                sunTokens.add(new SunToken(
                        plant.getCenterX() + 10.0,
                        plant.getCenterY() - 15.0,
                        plant.getCenterY() + 12.0,
                        producer.getSunValue()
                ));
            }
            if (plant instanceof CherryBomb bomb && bomb.updateFuseAndExplode(deltaTime, zombies)) {
                emitSound("explode");
                plantIt.remove();
                continue;
            }
            Optional<Pea> fired = plant.tryAttack(deltaTime, zombies);
            if (fired.isPresent()) {
                Pea pea = fired.get();
                peas.add(pea);
                emitSound(pea instanceof FrozenPea ? "freeze" : "shoot");
            }
        }

        // 5. Update projectiles polymorphically
        Iterator<Pea> peaIt = peas.iterator();
        while (peaIt.hasNext()) {
            Pea pea = peaIt.next();
            pea.update(deltaTime, zombies, grid.getWidthPixels());
            if (!pea.isActive()) {
                peaIt.remove();
            }
        }

        // 6. Update zombies & check plant eating or house breach
        Iterator<Zombie> zombieIt = zombies.iterator();
        while (zombieIt.hasNext()) {
            Zombie zombie = zombieIt.next();
            if (!zombie.isAlive()) {
                score += zombie.getScoreValue();
                zombieIt.remove();
                continue;
            }
            Plant blocker = findBlockingPlant(zombie);
            zombie.update(deltaTime, blocker);

            if (zombie.getX() <= 12.0) {
                status = GameStatus.GAME_OVER;
                emitSound("gameover");
                return;
            }
        }

        // 7. Update collectible sun tokens
        Iterator<SunToken> sunIt = sunTokens.iterator();
        while (sunIt.hasNext()) {
            SunToken token = sunIt.next();
            token.update(deltaTime);
            if (token.isExpired()) {
                sunIt.remove();
            }
        }

        // 8. Check Victory condition
        if (waveManager.getCurrentWave() > 0
                && !waveManager.hasMoreWaves()
                && !waveManager.isSpawning()
                && zombies.isEmpty()) {
            status = GameStatus.VICTORY;
            emitSound("victory");
        }
    }

    private Plant findBlockingPlant(Zombie zombie) {
        for (Plant plant : plants) {
            if (plant.isAlive() && plant.getRow() == zombie.getRow()) {
                double dist = zombie.getX() - plant.getCenterX();
                if (dist >= -10.0 && dist <= 34.0) {
                    return plant;
                }
            }
        }
        return null;
    }

    public Optional<Plant> getPlantAt(int row, int col) {
        return plants.stream()
                .filter(p -> p.getRow() == row && p.getCol() == col)
                .findFirst();
    }

    public void togglePause() {
        if (status == GameStatus.PLAYING) {
            status = GameStatus.PAUSED;
        } else if (status == GameStatus.PAUSED) {
            status = GameStatus.PLAYING;
        }
    }

    void addZombieForTest(Zombie zombie) {
        zombies.add(zombie);
    }

    void addSunTokenForTest(SunToken token) {
        sunTokens.add(token);
    }

    public LawnGrid getGrid() {
        return grid;
    }

    public WaveManager getWaveManager() {
        return waveManager;
    }

    public List<Plant> getPlants() {
        return Collections.unmodifiableList(plants);
    }

    public List<Zombie> getZombies() {
        return Collections.unmodifiableList(zombies);
    }

    public List<Pea> getPeas() {
        return Collections.unmodifiableList(peas);
    }

    public List<SunToken> getSunTokens() {
        return Collections.unmodifiableList(sunTokens);
    }

    public double getSeedCooldown(PlantType type) {
        return seedCooldowns.getOrDefault(type, 0.0);
    }

    public int getSun() {
        return sun;
    }

    public int getScore() {
        return score;
    }

    public GameStatus getStatus() {
        return status;
    }

    public boolean canStartNextWave() {
        return status == GameStatus.PLAYING && zombies.isEmpty() && !waveManager.isSpawning() && waveManager.hasMoreWaves();
    }
}
