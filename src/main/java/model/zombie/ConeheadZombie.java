package model.zombie;
/**
 * Armored zombie wearing a traffic cone that absorbs initial damage before body health decreases.
 */

public class ConeheadZombie extends Zombie{
    private double coneArmor = 80.0;

    public ConeheadZombie(int row, double startX, double centerY) {
        super(row, startX, centerY, 110.0, 21.0, 20.0, 0.8, 160);
    }

    @Override
    public void takeDamage(double amount) {
        if (amount <= 0 || !isAlive()) {
            return;
        }
        if (coneArmor > 0.0) {
            double absorbed = Math.min(coneArmor, amount);
            coneArmor -= absorbed;
            double overflow = amount - absorbed;
            if (overflow > 0.0) {
                super.takeDamage(overflow);
            }
        } else {
            super.takeDamage(amount);
        }
    }

    public boolean hasCone() {
        return coneArmor > 0.0;
    }

    public double getConeArmor() {
        return coneArmor;
    }

    @Override
    public String getTypeName() {
        return "Conehead";
    }
}
