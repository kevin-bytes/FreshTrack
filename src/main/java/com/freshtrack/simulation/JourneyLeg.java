package com.freshtrack.simulation;

import com.freshtrack.model.storage.Storage;
import com.freshtrack.model.transport.Transport;

/** One part of a journey: some hours either on a Transport or in a Storage (exactly one is set). */
public class JourneyLeg {

    private final int hours;
    private final Transport transport; // null when this is a storage leg
    private final Storage storage;     // null when this is a transport leg

    public JourneyLeg(Transport transport, int hours) {
        this(hours, transport, null);
    }

    public JourneyLeg(Storage storage, int hours) {
        this(hours, null, storage);
    }

    private JourneyLeg(int hours, Transport transport, Storage storage) {
        this.hours = hours;
        this.transport = transport;
        this.storage = storage;
    }

    /** Temperature in deg C during the given hour of this leg, from its transport or storage. */
    public double tempAt(int hour) {
        throw new UnsupportedOperationException("TODO: JourneyLeg.tempAt");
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
}
