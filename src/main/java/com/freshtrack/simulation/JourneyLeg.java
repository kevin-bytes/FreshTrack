package com.freshtrack.simulation;

import com.freshtrack.model.storage.Storage;
import com.freshtrack.model.transport.Transport;

/** One part of a journey: some hours either on a Transport or in a Storage (exactly one is set). */
public class JourneyLeg {

    private final int hours;
    private final Transport transport;
    private final Storage storage;

    public JourneyLeg(Transport transport, int hours) {
        this(hours, transport, null);
    }

    public JourneyLeg(Storage storage, int hours) {
        this(hours, null, storage);
    }

    private JourneyLeg(int hours, Transport transport, Storage storage) {
        if (transport == null && storage == null) {
            throw new InvalidJourneyException("A journey leg needs a transport or a storage");
        }
        if (hours <= 0) {
            throw new InvalidJourneyException(
                    "A journey leg must last at least 1 hour, got " + hours);
        }
        this.hours = hours;
        this.transport = transport;
        this.storage = storage;
    }

    /** Temperature in deg C during the given hour of this leg (0 = first hour), from its transport or storage. */
    public double tempAt(int hour) {
        if (hour < 0 || hour >= hours) {
            throw new InvalidJourneyException(
                    "Hour " + hour + " is outside this leg (0 to " + (hours - 1) + ")");
        }
        return transport != null ? transport.tempAt(hour) : storage.tempAt(hour);
    }

    public int getHours() {
        return hours;
    }

    public Transport getTransport() {
        return transport;
    }

    public Storage getStorage() {
        return storage;
    }

    /** Display name of the transport or storage, e.g. "Open truck". */
    public String getStageName() {
        return transport != null ? transport.getName() : storage.getName();
    }

    @Override
    public String toString() {
        return getStageName() + " (" + hours + " h)";
    }
}
