package freshtrack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Simulation {

    private final SpoilageModel model;
    private final HashMap<Batch, List<Condition>> conditions = new HashMap<>();

    public Simulation(SpoilageModel model) {
        if (model == null) {
            throw new InvalidJourneyException("SpoilageModel cannot be null");
        }
        this.model = model;
    }

    public List<Condition> run(Batch batch, Journey journey) {
        if (batch == null) {
            throw new InvalidJourneyException("Batch cannot be null");
        }
        if (journey == null) {
            throw new InvalidJourneyException("Journey cannot be null");
        }
        journey.validate();

        List<Condition> recorded = new ArrayList<>();
        List<JourneyLeg> legs = journey.getLegs();
        recorded.add(new Condition(0, legs.get(0).tempAt(0), batch.getFreshness()));

        int hour = 0;
        for (JourneyLeg leg : legs) {
            for (int i = 0; i < leg.getHours(); i++) {
                hour++;
                double temperature = leg.tempAt(i);
                batch.applyLoss(model.calculateLoss(batch.getProduce(), temperature));
                recorded.add(new Condition(hour, temperature, batch.getFreshness()));
            }
        }

        conditions.put(batch, List.copyOf(recorded));
        return recorded;
    }

    public List<Condition> getConditions(Batch batch) {
        return conditions.getOrDefault(batch, List.of());
    }

    public double lostKg(Batch batch) {
        if (batch == null) {
            throw new InvalidJourneyException("Batch cannot be null");
        }
        return batch.lostKg();
    }
}
