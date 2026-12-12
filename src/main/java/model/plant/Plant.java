package model.plant;

import model.Damageable;
import model.projectile.Pea;
import model.zombie.Zombie;

import java.util.List;
import java.util.Optional;
/**
 * Abstract base class for all defensive plants placed on the 5x9 lawn grid.
 */

public abstract class Plant implements Damageable {
    private final int row;
    //row(0-4)
    private final int col;
    //col(0-8)
    private final double centerX;
    private final double centerY;
    private final PlantType type;

    protected double hp;
    protected final double maxHp;


    protected Plant(int row,int col,double centerX,double centerY,PlantType type,double maxHp){
        this.row = row;
        this.col = col;
        this.centerX = centerX;
        this.centerY = centerY;
        this.type = type;
        this.maxHp = maxHp;
        this.hp = maxHp;
    }

    public Optional<Pea> tryAttack(double deltaTime, List<Zombie> zombies) {
        return Optional.empty();
    }

    protected boolean hasZombieInLane(List<Zombie> zombies) {
        for (Zombie z : zombies) {
            if (z.isAlive() && z.getRow() == row && z.getX() >= centerX - 15.0) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void takeDamage(double amount){
        if (amount <= 0 || !isAlive()){
            return;
        }
        this.hp = Math.max(0.0,this.hp - amount);
    }

    @Override
    public boolean isAlive(){
        return this.hp > 0;
    }

    @Override
    public double getHp(){
        return this.hp;
    }

    @Override
    public double getMaxHp(){
        return this.maxHp;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public double getCenterX() {
        return centerX;
    }

    public double getCenterY() {
        return centerY;
    }

    public PlantType getType() {
        return type;
    }
}
