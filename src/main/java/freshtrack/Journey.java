package freshtrack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** An ordered list of legs, e.g. farm storage -> truck -> market storage. */
public class Journey {

    private final ArrayList<JourneyLeg> legs = new ArrayList<>();

    public void addLeg(JourneyLeg leg) {
        if (leg == null) {
            throw new InvalidJourneyException("Cannot add a null leg");
        }
        legs.add(leg);
    }

    public void addTransport(Transport transport, int hours) {
        addLeg(JourneyLeg.ofTransport(transport, hours));
    }

    public void addStorage(Storage storage, int hours) {
        addLeg(JourneyLeg.ofStorage(storage, hours));
    }

    public List<JourneyLeg> getLegs() {
        return Collections.unmodifiableList(legs);
    }

    public int getTotalHours() {
        int total = 0;
        for (JourneyLeg leg : legs) {
            total += leg.getHours();
        }
        return total;
    }

    /** Called by Simulation before it runs. */
    public void validate() {
        if (legs.isEmpty()) {
            throw new InvalidJourneyException("A journey needs at least one leg");
        }
    }
}
