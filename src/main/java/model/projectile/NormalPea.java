package model.projectile;

import model.zombie.Zombie;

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
