package io.github.alexpotv.clusters.screens;

import io.github.alexpotv.clusterapi.legacy.VehicleSnapshot;
import io.github.alexpotv.clusterapi.legacy.vehicle.SteeringState;

public class SteeringScreen extends SubstateScreen {

    @Override String title() { return "Steering"; }

    @Override
    String[] labels() {
        return new String[]{"Angle", "Sensor OK"};
    }

    @Override
    String[] values(VehicleSnapshot s) {
        SteeringState st = s.steering;
        return new String[]{f1(st.angleDeg) + "°", on(st.sensorOk)};
    }
}
