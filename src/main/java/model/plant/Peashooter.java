package model.plant;

import model.Attacker;

public class Peashooter extends Plant implements Attacker {
    private static final double DAMAGE = 22.0;
    private static final double INTERVAL = 1.4;

    private double cooldown = 0.0;

    public Peashooter(int row,int col,int centerX,int centerY){
        super(row,col,centerX,centerY,PlantType.PEASHOOTER,100);
    }

    @Override
    public double getAttackDamage() {
        return DAMAGE;
    }

    @Override
    public double getAttackInterval(){
        return INTERVAL;
    }
}
