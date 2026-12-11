package model.projectile;

public abstract class Pea {
    private final int row;
    private double x;
    private final double y;
    protected final double speed;
    protected final double damage;
    private boolean active = true;

    protected Pea(int row, double startX, double y, double speed, double damage){
        this.row = row;
        this.x = startX;
        this.y = y;
        this.speed = speed;
        this.damage = damage;
    }

}
