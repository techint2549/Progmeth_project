package model;

import model.projectile.FrozenPea;
import model.projectile.NormalPea;
import model.projectile.Pea;
import model.zombie.NormalZombie;
import model.zombie.Zombie;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class ProjectileTest {
    @Test
    @DisplayName("NormalPea damages zombie in the same row and deactivates")
    void normalPeaHitsZombie() {
        Zombie z = new NormalZombie(1, 200, 126);
        Pea pea = new NormalPea(1, 185, 120, 25.0);

        pea.update(0.05, List.of(z), 756);
        assertFalse(pea.isActive());
        assertEquals(z.getMaxHp() - 25.0, z.getHp(), 0.01);
    }

    @Test
    @DisplayName("FrozenPea damages and applies frost slow to struck zombie")
    void frozenPeaAppliesSlow() {
        Zombie z = new NormalZombie(2, 200, 210);
        double origSpeed = z.getCurrentSpeed();
        Pea icePea = new FrozenPea(2, 185, 204, 20.0, 0.5, 3.0);

        icePea.update(0.05, List.of(z), 756);
        assertFalse(icePea.isActive());
        assertEquals(z.getMaxHp() - 20.0, z.getHp(), 0.01);
        assertTrue(z.isSlowed());
        assertEquals(origSpeed * 0.5, z.getCurrentSpeed(), 0.01);
    }

    @Test
    @DisplayName("Pea deactivates after leaving the right edge of the lawn")
    void peaExpiresOffBoard() {
        Pea pea = new NormalPea(0, 740, 42, 20.0);
        pea.update(0.2, List.of(), 756);
        assertFalse(pea.isActive());
    }
}
