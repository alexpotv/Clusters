package io.github.alexpotv.clusters.screens;

import io.github.alexpotv.clusterapi.legacy.VehicleSnapshot;
import io.github.alexpotv.clusterapi.legacy.vehicle.DrivetrainState;

public class DrivetrainScreen extends SubstateScreen {

    @Override String title() { return "Drivetrain"; }

    @Override
    String[] labels() {
        return new String[]{"Shift Position", "Gear", "Gear Shifter", "Reverse Light"};
    }

    @Override
    String[] values(VehicleSnapshot s) {
        DrivetrainState d = s.drivetrain;
        return new String[]{
            String.valueOf(d.shiftPosition),
            String.valueOf(d.gear),
            String.valueOf(d.gearShifter),
            on(d.reverseLight),
        };
    }
}
