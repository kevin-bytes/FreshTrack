package freshtrack;

import java.util.ArrayList;
import java.util.List;

public class Journey {

    private final ArrayList<JourneyLeg> legs = new ArrayList<>();

    public void addLeg(JourneyLeg leg) {
        if (leg == null) {
            throw new InvalidJourneyException("Cannot add a null leg");
        }
        legs.add(leg);
    }

    public int totalHours() {
        int total = 0;
        for (JourneyLeg leg : legs) {
            total += leg.getHours();
        }
        return total;
    }

    public List<JourneyLeg> getLegs() {
        return List.copyOf(legs);
    }

    public void validate() {
        if (legs.isEmpty()) {
            throw new InvalidJourneyException("A journey needs at least one leg");
        }
    }
}
