package com.freshtrack.model.produce;

public class Yam extends Produce{
    private static final double IDEAL_MIN = 12.0;
    private static final double IDEAL_MAX = 16.0;
    private static final double BASE_RATE = 0.3;
    private static final double HEAT_SENSITIVITY = 0.05;
    private static final double CHILLING_SENSITIVITY = 0.8;

    public Yam(){
        super("Yam", IDEAL_MIN, IDEAL_MAX, BASE_RATE, HEAT_SENSITIVITY);
    }

    @Override
    public double getBaseRate(){
        return baseRate;
    }

    @Override
    public double tempFactor(double t){
        if(t<idealMin) return 1.0 + CHILLING_SENSITIVITY * (idealMin - t);
        return super.tempFactor(t);
    }

}