package io.github.alexpotv.clusters.screens;

import io.github.alexpotv.clusterapi.legacy.VehicleSnapshot;
import io.github.alexpotv.clusterapi.legacy.vehicle.CabinState;

public class CabinScreen extends SubstateScreen {

    @Override String title() { return "Cabin"; }

    @Override
    String[] labels() {
        return new String[]{
            "Door FL", "Door FR", "Door RL", "Door RR",
            "Trunk", "Seatbelt Driver",
        };
    }

    @Override
    String[] values(VehicleSnapshot s) {
        CabinState c = s.cabin;
        return new String[]{
            on(c.doorFl), on(c.doorFr), on(c.doorRl), on(c.doorRr),
            on(c.trunkOpen), on(c.seatbeltDriver),
        };
    }
}
