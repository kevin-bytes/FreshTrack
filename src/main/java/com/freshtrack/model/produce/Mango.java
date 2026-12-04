package com.freshtrack.model.produce;

public class Mango extends Produce{
    private static final double IDEAL_MIN = 10.0;
    private static final double IDEAL_MAX = 13.0;
    private static final double BASE_RATE = 0.8;
    private static final double HEAT_SENSITIVITY = 0.20;

    public Mango(){
        super("Mango", IDEAL_MIN, IDEAL_MAX, BASE_RATE, HEAT_SENSITIVITY);
    }

    @Override
    public double getBaseRate(){
        return baseRate;
    }
}