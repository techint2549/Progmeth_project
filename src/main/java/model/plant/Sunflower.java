package model.plant;

import model.SunProducer;
/**
 * Economy plant that implements {@link model.SunProducer} to generate +25 Sun periodically.
 */

public class Sunflower extends Plant implements SunProducer {
    private static final double PRODUCTION_INTERVAL = 6.5;
    private static final int SUN_VALUE = 25;

    private double timer = 3.0;

    public Sunflower(int row,int col,double centerX,double centerY){
        super(row,col,centerX,centerY,PlantType.SUNFLOWER,80.0);
    }

    @Override
    public boolean updateSunProduction(double deltaTime){
        if(!isAlive()){
            return false;
        }
        timer -= deltaTime;
        if (timer <= 0){
            timer = PRODUCTION_INTERVAL;
            return true;
        }
        return false;
    }

    @Override
    public int getSunValue(){
        return SUN_VALUE;
    }
}
