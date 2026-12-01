package com.freshtrack.model.produce;

/**
 * A pretend produce used ONLY by the tests.
 *
 * <p>Why: the real {@link Produce#tempFactor(double)} is still a TODO (Crista's part), so
 * calling it on a Tomato would crash. This fake gives fixed, easy numbers so we can check
 * the spoilage models on their own:
 * <ul>
 *   <li>base rate = 0.5 points per hour</li>
 *   <li>ideal range = 10 to 15 deg C</li>
 *   <li>temperature factor = 1.0 at or below 15 deg C, then +0.1 for every degree above.
 *       So at 25 deg C the factor is 1.0 + 10 x 0.1 = 2.0.</li>
 * </ul>
 * Once Crista finishes tempFactor, we can add tests that use the real Tomato too.
 */
class FakeProduce extends Produce {

    FakeProduce() {
        super("Fake", 10.0, 15.0, 0.5);
    }

    @Override
    public double getBaseRate() {
        return baseRate;
    }

    @Override
    public double tempFactor(double t) {
        if (t <= idealMax) {
            return 1.0;
        }
        return 1.0 + (t - idealMax) * 0.1;
    }
}
