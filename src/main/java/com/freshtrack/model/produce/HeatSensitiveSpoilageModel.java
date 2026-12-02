package com.freshtrack.model.produce;

/** Spoils faster than linear in heat. Optional: cut first if the team falls behind. */
public class HeatSensitiveSpoilageModel implements SpoilageModel {

    @Override
    public double calculateLoss(Produce p, double t) {
        throw new UnsupportedOperationException("TODO: HeatSensitiveSpoilageModel.calculateLoss");
    }
}
