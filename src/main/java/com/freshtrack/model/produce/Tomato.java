package com.freshtrack.model.produce;

public class Tomato extends Produce{
    private static final double IDEAL_MIN = 10.0;
    private static final double IDEAL_MAX = 15.0;
    private static final double BASE_RATE = 1.0;
    private static final double HEAT_SENSITIVITY = 0.15;

    public Tomato(){
        super("Tomato", IDEAL_MIN, IDEAL_MAX, BASE_RATE, HEAT_SENSITIVITY);
    }

    @Override
    public double getBaseRate(){
        return baseRate;
    }
}