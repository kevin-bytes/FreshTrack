package freshtrack;

/**
 * One stage of a journey: a stage name, a number of hours and a temperature.
 * A leg is usually built from a Transport or a Storage with the static
 * factories, which copy the name and temperature from that object.
 * The original 3-argument constructor still works for quick tests.
 */
public class JourneyLeg {

    private final String stage;
    private final int hours;
    private final double temperature;
    private final Transport transport;   // null unless built with ofTransport
    private final Storage storage;       // null unless built with ofStorage

    public JourneyLeg(String stage, int hours, double temperature) {
        this(stage, hours, temperature, null, null);
    }

    private JourneyLeg(String stage, int hours, double temperature,
                       Transport transport, Storage storage) {
        if (stage == null || stage.isBlank()) {
            throw new InvalidJourneyException("A journey leg needs a stage name");
        }
        if (hours <= 0) {
            throw new InvalidJourneyException(
                    "A journey leg must last at least 1 hour, got " + hours);
        }
        this.stage = stage;
        this.hours = hours;
        this.temperature = temperature;
        this.transport = transport;
        this.storage = storage;
    }

    public static JourneyLeg ofTransport(Transport transport, int hours) {
        if (transport == null) {
            throw new InvalidJourneyException("Transport cannot be null");
        }
        return new JourneyLeg(transport.getName(), hours,
                transport.getTemperature(), transport, null);
    }

    public static JourneyLeg ofStorage(Storage storage, int hours) {
        if (storage == null) {
            throw new InvalidJourneyException("Storage cannot be null");
        }
        return new JourneyLeg(storage.getName(), hours,
                storage.getTemperature(), null, storage);
    }

    public String getStage() { return stage; }
    public int getHours() { return hours; }
    public double getTemperature() { return temperature; }
    public Transport getTransport() { return transport; }
    public Storage getStorage() { return storage; }

    @Override
    public String toString() {
        return stage + " (" + hours + " h at " + temperature + " C)";
    }
}
