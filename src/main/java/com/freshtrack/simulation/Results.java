package com.freshtrack.simulation;

import java.util.List;

/** Everything the UI needs to show about one finished run. */
public record Results(
        Scenario scenario,
        List<Condition> conditions,
        double finalFreshness,
        double lostKg) {
}
