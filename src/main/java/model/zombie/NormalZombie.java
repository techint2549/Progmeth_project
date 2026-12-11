package model.zombie;

public class NormalZombie extends Zombie {
    public NormalZombie(int row, double startX, double centerY) {
        super(row, startX, centerY, 100.0, 22.0, 18.0, 0.8, 100);
    }
    @Override
    public String getTypeName() {
        return "Normal";
    }
}
