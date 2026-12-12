package model.projectile;

import model.zombie.Zombie;
/**
 * Standard green pea projectile that deals direct damage upon hitting a zombie.
 */

public class NormalPea extends Pea{
    public NormalPea(int row, double startX, double y, double damage) {
        super(row, startX, y, 320.0, damage);
    }
    @Override
    protected void onHit(Zombie zombie) {
        zombie.takeDamage(damage);
    }

    @Override
    public String getTypeName() {
        return "NormalPea";
    }
}
