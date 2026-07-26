package io.github.alexpotv.clusters;

import io.github.alexpotv.clusterapi.legacy.VehicleSnapshot;

/**
 * Host-internal alias for {@link VehicleSnapshot}.
 * All screens and services should reference VehicleSnapshot directly.
 */
public final class VehicleState extends VehicleSnapshot {

    public VehicleState(
            io.github.alexpotv.clusterapi.legacy.vehicle.MotionState      motion,
            io.github.alexpotv.clusterapi.legacy.vehicle.DrivetrainState  drivetrain,
            io.github.alexpotv.clusterapi.legacy.vehicle.BrakeState       brakes,
            io.github.alexpotv.clusterapi.legacy.vehicle.SteeringState    steering,
            io.github.alexpotv.clusterapi.legacy.vehicle.LightsState      lights,
            io.github.alexpotv.clusterapi.legacy.vehicle.CabinState       cabin,
            io.github.alexpotv.clusterapi.legacy.vehicle.FuelState        fuel,
            io.github.alexpotv.clusterapi.legacy.vehicle.AudioState       audio,
            io.github.alexpotv.clusterapi.legacy.vehicle.AdasState        adas,
            io.github.alexpotv.clusterapi.legacy.vehicle.MaintenanceState maintenance) {
        super(motion, drivetrain, brakes, steering, lights, cabin, fuel, audio, adas, maintenance);
    }
}
