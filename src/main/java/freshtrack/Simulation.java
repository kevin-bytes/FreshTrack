package freshtrack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Runs produce through a journey hour by hour and records a Condition
 * for the start and for every hour after it. Nothing is modified, so the
 * same produce and quantity can be run through several journeys and compared.
 */
public class Simulation {

    private static final double START_TEMPERATURE = 25;
    private static final double SPOILAGE_THRESHOLD = 50;   // freshness below this, produce is lost
    private static final double HOURLY_LOSS_FRACTION = 0.01; // of the starting quantity, per hour

    public ArrayList<Condition> run(Produce produce, double quantity, Journey journey) {
        if (produce == null) {
            throw new InvalidJourneyException("Produce cannot be null");
        }
        if (quantity <= 0) {
            throw new InvalidJourneyException("Quantity must be above 0 kg, got " + quantity);
        }
        if (journey == null) {
            throw new InvalidJourneyException("Journey cannot be null");
        }
        journey.validate();

        ArrayList<Condition> results = new ArrayList<>();
        double freshness = 100, remaining = quantity;
        int hour = 0;
        results.add(new Condition(hour, "Start", START_TEMPERATURE, freshness, remaining));

        for (JourneyLeg leg : journey.getLegs()) {
            for (int i = 0; i < leg.getHours(); i++) {
                hour++;
                double loss = produce.getBaseLoss()
                        * produce.temperatureFactor(leg.getTemperature());
                freshness = Math.max(0, freshness - loss);
                if (freshness < SPOILAGE_THRESHOLD) {
                    remaining = Math.max(0, remaining - quantity * HOURLY_LOSS_FRACTION);
                }
                results.add(new Condition(hour, leg.getStage(),
                        leg.getTemperature(), freshness, remaining));
            }
        }
        return results;
    }

    /** Original signature, kept so existing callers still compile. */
    public ArrayList<Condition> run(Produce produce, double quantity,
                                    ArrayList<JourneyLeg> legs) {
        Journey journey = new Journey();
        if (legs != null) {
            for (JourneyLeg leg : legs) {
                journey.addLeg(leg);
            }
        }
        return run(produce, quantity, journey);
    }

    /** Same produce through several named setups, e.g. "Open truck" vs "Refrigerated". */
    public Map<String, ArrayList<Condition>> runScenarios(Produce produce,
            double quantity, Map<String, Journey> scenarios) {
        Map<String, ArrayList<Condition>> results = new LinkedHashMap<>();
        for (Map.Entry<String, Journey> e : scenarios.entrySet()) {
            results.put(e.getKey(), run(produce, quantity, e.getValue()));
        }
        return results;
    }
}
