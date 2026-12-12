package engine;

import model.SunToken;
import model.plant.PlantType;
import model.zombie.NormalZombie;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameEngineTest {
    @Test
    @DisplayName("Planting deducts sun, starts seed cooldown, and rejects occupied tiles")
    void plantingEconomyAndValidation() {
        GameEngine engine = new GameEngine(new LawnGrid(), new Random(1));
        int startSun = engine.getSun();

        assertTrue(engine.plantSeed(PlantType.SUNFLOWER, 1, 1));
        assertEquals(startSun - PlantType.SUNFLOWER.getSunCost(), engine.getSun());
        assertTrue(engine.getSeedCooldown(PlantType.SUNFLOWER) > 0.0);

        // Same tile rejected even with another plant
        assertFalse(engine.plantSeed(PlantType.PEASHOOTER, 1, 1));
    }

    @Test
    @DisplayName("Shovel removes an existing plant from the lawn")
    void shovelRemovesPlant() {
        GameEngine engine = new GameEngine(new LawnGrid(), new Random(1));
        assertTrue(engine.plantSeed(PlantType.WALL_NUT, 2, 3));
        assertTrue(engine.getPlantAt(2, 3).isPresent());

        assertTrue(engine.removePlant(2, 3));
        assertTrue(engine.getPlantAt(2, 3).isEmpty());
    }

    @Test
    @DisplayName("Clicking a SunToken adds +25 Sun to player resources")
    void collectingSunIncreasesBalance() {
        GameEngine engine = new GameEngine(new LawnGrid(), new Random(1));
        int before = engine.getSun();
        engine.addSunTokenForTest(new SunToken(200, 200, 200, 25));

        assertTrue(engine.collectSunAt(200, 200));
        assertEquals(before + 25, engine.getSun());
    }

    @Test
    @DisplayName("Zombie reaching the house boundary triggers GAME_OVER")
    void zombieBreachTriggersGameOver() {
        GameEngine engine = new GameEngine(new LawnGrid(), new Random(1));
        engine.addZombieForTest(new NormalZombie(0, 20.0, 42.0));

        engine.update(1.0);
        assertEquals(GameStatus.GAME_OVER, engine.getStatus());
    }

    @Test
    @DisplayName("Pause freezes simulation until resumed")
    void pauseAndResume() {
        GameEngine engine = new GameEngine(new LawnGrid(), new Random(1));
        NormalZombie z = new NormalZombie(0, 500.0, 42.0);
        engine.addZombieForTest(z);

        engine.togglePause();
        assertEquals(GameStatus.PAUSED, engine.getStatus());
        engine.update(1.0);
        assertEquals(500.0, z.getX(), 0.01);

        engine.togglePause();
        engine.update(1.0);
        assertTrue(z.getX() < 500.0);
    }
}
