package com.freshtrack.model.produce;

public abstract class Produce {

    public static final double DEFAULT_SELLABLE_LIMIT = 60.0;

    protected final String name;
    protected final double idealMin;
    protected final double idealMax;
    protected final double baseRate;
    private final double heatSensitivity;

    /** Same as the 5-value constructor, with no extra heat sensitivity (keeps the shared base's 4-value constructor working). */
    protected Produce(String name, double idealMin, double idealMax, double baseRate) {
        this(name, idealMin, idealMax, baseRate, 0.0);
    }

    protected Produce(String name, double idealMin, double idealMax, double baseRate, double heatSensitivity){
        if(name == null || name.isBlank()) throw new IllegalArgumentException("Name required");
        if(idealMin > idealMax) throw new IllegalArgumentException("idealMin must be <= idealMax");
        this.name = name;
        this.idealMin = idealMin;
        this.idealMax = idealMax;
        this.baseRate = baseRate;
        this.heatSensitivity = heatSensitivity;
    }


    public abstract double getBaseRate();

    public double tempFactor(double t){
        if(t <= idealMax) return 1.0;
        return 1.0 + heatSensitivity*(t - idealMax);
    }

    public double getSellableLimit(){
        return DEFAULT_SELLABLE_LIMIT;
    }

    public String getName(){
        return name;
    }

    public double getIdealMin(){
        return idealMin;
    }

    public double getIdealMax(){
        return idealMax;
    } 

    @Override
    public String toString(){
        return name;
    }
}