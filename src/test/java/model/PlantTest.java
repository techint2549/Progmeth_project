package model;

import model.plant.*;
import model.projectile.FrozenPea;
import model.projectile.NormalPea;
import model.projectile.Pea;
import model.zombie.NormalZombie;
import model.zombie.Zombie;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PlantTest {
    @Test
    @DisplayName("Sunflower periodically produces +25 Sun")
    void sunflowerProducesSun() {
        Sunflower sf = new Sunflower(1, 1, 126, 126);
        assertFalse(sf.updateSunProduction(1.0));
        assertTrue(sf.updateSunProduction(2.5)); // total 3.5s >= initial 3.0s
        assertEquals(25, sf.getSunValue());
    }

    @Test
    @DisplayName("Peashooter fires NormalPea only when a zombie is in the same lane")
    void peashooterFiresInSameLaneOnly() {
        Peashooter ps = new Peashooter(2, 1, 126, 210);
        Zombie otherLane = new NormalZombie(0, 500, 42);
        assertTrue(ps.tryAttack(0.1, List.of(otherLane)).isEmpty());

        Zombie sameLane = new NormalZombie(2, 500, 210);
        Optional<Pea> pea = ps.tryAttack(0.1, List.of(sameLane));
        assertTrue(pea.isPresent());
        assertInstanceOf(NormalPea.class, pea.get());
    }

    @Test
    @DisplayName("SnowPea polymorphically fires FrozenPea")
    void snowPeaFiresFrozenPea() {
        SnowPea sp = new SnowPea(1, 2, 210, 126);
        Zombie z = new NormalZombie(1, 450, 126);

        Optional<Pea> pea = sp.tryAttack(0.1, List.of(z));
        assertTrue(pea.isPresent());
        assertInstanceOf(FrozenPea.class, pea.get());
    }

    @Test
    @DisplayName("WallNut absorbs heavy damage before dying")
    void wallNutHighHp() {
        WallNut nut = new WallNut(0, 3, 294, 42);
        nut.takeDamage(200.0);
        assertTrue(nut.isAlive());
        assertEquals(160.0, nut.getHp(), 0.01);
    }

    @Test
    @DisplayName("CherryBomb detonates across 3x3 lanes and consumes itself")
    void cherryBombExplodesIn3x3Area() {
        CherryBomb bomb = new CherryBomb(2, 4, 378, 210);
        Zombie inRange = new NormalZombie(1, 420, 126); // adjacent row, within X radius
        Zombie outOfRange = new NormalZombie(4, 420, 378); // 2 rows away

        assertTrue(bomb.updateFuseAndExplode(1.0, List.of(inRange, outOfRange)));
        assertTrue(bomb.hasDetonated());
        assertFalse(bomb.isAlive());
        assertFalse(inRange.isAlive());
        assertTrue(outOfRange.isAlive());
    }

    @Test
    @DisplayName("SunToken detects clicks within its radius and marks collected")
    void sunTokenClickCollection() {
        SunToken token = new SunToken(200, 100, 150, 25);
        assertTrue(token.contains(205, 105));
        assertFalse(token.contains(350, 350));

        token.collect();
        assertTrue(token.isCollected());
        assertTrue(token.isExpired());
    }
}
