package model;
/**
 * Capability interface for entities that deal damage at a defined attack interval.
 */

public interface Attacker {
    double getAttackDamage();
    double getAttackInterval();
}
