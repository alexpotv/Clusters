package io.github.alexpotv.clusters.screens;

import io.github.alexpotv.clusterapi.legacy.VehicleSnapshot;
import io.github.alexpotv.clusterapi.legacy.vehicle.MaintenanceState;

public class MaintenanceScreen extends SubstateScreen {

    @Override String title() { return "Maintenance"; }

    @Override
    String[] labels() {
        return new String[]{"Oil Life", "Maint Data", "Maint Unit"};
    }

    @Override
    String[] values(VehicleSnapshot s) {
        MaintenanceState m = s.maintenance;
        return new String[]{
            m.oilLife + "%",
            String.valueOf(m.maintData),
            String.valueOf(m.maintUnit),
        };
    }
}
