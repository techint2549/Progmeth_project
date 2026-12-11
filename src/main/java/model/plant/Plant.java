package model.plant;

import model.Damageable;

import java.util.Optional;

public abstract class Plant implements Damageable {
    private final int row;
    //row(0-4)
    private final int col;
    //col(0-8)
    private final int centerX;
    private final int centerY;
    private final PlantType type;

    protected double hp;
    protected final double maxHp;


    protected Plant(int row,int col,int centerX,int centerY,PlantType type,double maxHp){
        this.row = row;
        this.col = col;
        this.centerX = centerX;
        this.centerY = centerY;
        this.type = type;
        this.maxHp = maxHp;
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

    public int getCenterX() {
        return centerX;
    }

    public int getCenterY() {
        return centerY;
    }

    public PlantType getType() {
        return type;
    }
}
