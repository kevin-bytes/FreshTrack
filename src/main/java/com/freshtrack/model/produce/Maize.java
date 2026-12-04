package com.freshtrack.model.produce;

public class Maize extends Produce{
    private static final double IDEAL_MIN = 0.0;
    private static final double IDEAL_MAX = 4.0;
    private static final double BASE_RATE = 0.5;
    private static final double HEAT_SENSITIVITY = 0.12;

    public Maize(){
        super("Maize", IDEAL_MIN, IDEAL_MAX, BASE_RATE, HEAT_SENSITIVITY);
    }

    @Override
    public double getBaseRate(){
        return baseRate;
    }
}