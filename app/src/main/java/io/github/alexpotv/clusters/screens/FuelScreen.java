package io.github.alexpotv.clusters.screens;

import io.github.alexpotv.clusterapi.legacy.VehicleSnapshot;
import io.github.alexpotv.clusterapi.legacy.vehicle.FuelState;

public class FuelScreen extends SubstateScreen {

    @Override String title() { return "Fuel"; }

    @Override
    String[] labels() {
        return new String[]{"Range", "Unit", "Level"};
    }

    @Override
    String[] values(VehicleSnapshot s) {
        FuelState f = s.fuel;
        return new String[]{
            String.valueOf(f.range),
            f.rangeInMiles ? "miles" : "km",
            String.valueOf(f.level),
        };
    }
}
