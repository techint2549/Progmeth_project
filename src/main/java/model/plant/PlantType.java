package model.plant;
/**
 * Enumerates all playable plant seed packets along with their Sun costs and recharge cooldowns.
 */

public enum PlantType {
    SUNFLOWER("Sunflower",50,4.0,"Generates +25 Sun"),
    PEASHOOTER("Peashooter",100,3.0,"Shoots green peas"),
    SNOW_PEA("Snow Pea",175,4.5,"Shoots freezing peas"),
    WALL_NUT("Wall-nut",50,7.0,"High HP barrier"),
    CHERRY_BOMB("Cherry Bomb",150,10.0,"3x3 instant explosion");

    private final String displayName;
    private final int sunCost;
    private final double rechargeSeconds;
    private final String description;

    PlantType(String displayName,int sunCost,double rechargeSeconds,String description){
        this.displayName = displayName;
        this.sunCost = sunCost;
        this.rechargeSeconds = rechargeSeconds;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public int getSunCost() {
        return sunCost;
    }

    public double getRechargeSeconds() {
        return rechargeSeconds;
    }
}
