package model;

import model.plant.WallNut;
import model.zombie.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ZombieTest {
    @Test
    @DisplayName("RunnerZombie moves faster than NormalZombie")
    void runnerMovesFasterThanNormal() {
        Zombie normal = new NormalZombie(0, 600, 42);
        Zombie runner = new RunnerZombie(0, 600, 42);

        normal.update(1.0, null);
        runner.update(1.0, null);

        assertTrue(runner.getX() < normal.getX());
    }

    @Test
    @DisplayName("Zombie stops walking to eat a blocking plant")
    void zombieStopsAndEatsPlant() {
        Zombie z = new NormalZombie(1, 300, 126);
        WallNut nut = new WallNut(1, 3, 294, 126);
        double xBefore = z.getX();
        double nutHpBefore = nut.getHp();

        z.update(1.0, nut);
        assertTrue(z.isEating());
        assertEquals(xBefore, z.getX(), 0.01);
        assertTrue(nut.getHp() < nutHpBefore);
    }

    @Test
    @DisplayName("ConeheadZombie absorbs initial damage with its traffic cone before losing HP")
    void coneheadArmorAbsorption() {
        ConeheadZombie cone = new ConeheadZombie(0, 500, 42);
        double bodyHp = cone.getHp();

        cone.takeDamage(50.0);
        assertTrue(cone.hasCone());
        assertEquals(bodyHp, cone.getHp(), 0.01);

        cone.takeDamage(50.0); // 30 finishes cone, 20 overflows into body HP
        assertFalse(cone.hasCone());
        assertEquals(bodyHp - 20.0, cone.getHp(), 0.01);
    }

    @Test
    @DisplayName("BucketheadZombie resists 50% of slow intensity and duration")
    void bucketheadSlowResistance() {
        BucketheadZombie bucket = new BucketheadZombie(2, 500, 210);
        double baseSpeed = bucket.getCurrentSpeed();

        bucket.applySlow(0.5, 4.0);
        assertTrue(bucket.isSlowed());
        assertEquals(baseSpeed * 0.75, bucket.getCurrentSpeed(), 0.01);

        bucket.updateEffects(2.1);
        assertFalse(bucket.isSlowed());
    }
}
