package model.zombie;
/**
 * Fast-moving sprinter zombie that pressures lightly defended lanes.
 */

public class RunnerZombie extends Zombie{
    public RunnerZombie(int row, double startX, double centerY) {
        super(row, startX, centerY, 75.0, 42.0, 15.0, 0.6, 140);
    }

    @Override
    public String getTypeName() {
        return "Runner";
    }
}
