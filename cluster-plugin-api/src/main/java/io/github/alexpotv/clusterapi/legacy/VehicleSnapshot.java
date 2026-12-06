package io.github.alexpotv.clusterapi.legacy;

import io.github.alexpotv.clusterapi.legacy.vehicle.AdasState;
import io.github.alexpotv.clusterapi.legacy.vehicle.AudioState;
import io.github.alexpotv.clusterapi.legacy.vehicle.BrakeState;
import io.github.alexpotv.clusterapi.legacy.vehicle.CabinState;
import io.github.alexpotv.clusterapi.legacy.vehicle.DrivetrainState;
import io.github.alexpotv.clusterapi.legacy.vehicle.FuelState;
import io.github.alexpotv.clusterapi.legacy.vehicle.LightsState;
import io.github.alexpotv.clusterapi.legacy.vehicle.MaintenanceState;
import io.github.alexpotv.clusterapi.legacy.vehicle.MotionState;
import io.github.alexpotv.clusterapi.legacy.vehicle.SteeringState;

/**
 * Immutable snapshot of vehicle state delivered to plugins each poll tick.
 *
 * Data is grouped into logical sub-objects so screens only import what they need.
 * All sub-objects are non-null; individual signals use -1 or NaN for "not received."
 */
public class VehicleSnapshot {

    /** Speed, RPM, pedals, wheel speeds, and accelerations. */
    public final MotionState      motion;
    /** Gear selector, CVT position, and reverse light. */
    public final DrivetrainState  drivetrain;
    /** Brake pedal, parking brake, pressure, and stability-control flags. */
    public final BrakeState       brakes;
    /** Steering wheel angle and sensor health. */
    public final SteeringState    steering;
    /** Exterior lights, turn signals, wipers, and ADAS main switch. */
    public final LightsState      lights;
    /** Doors, trunk, and seatbelt. */
    public final CabinState       cabin;
    /** Fuel level and driving range. */
    public final FuelState        fuel;
    /** Audio source, volume, and mute. */
    public final AudioState       audio;
    /** LKAS, CMBS, RDM, and cruise control. */
    public final AdasState        adas;
    /** Oil life and service interval. */
    public final MaintenanceState maintenance;

    public VehicleSnapshot(
            MotionState      motion,
            DrivetrainState  drivetrain,
            BrakeState       brakes,
            SteeringState    steering,
            LightsState      lights,
            CabinState       cabin,
            FuelState        fuel,
            AudioState       audio,
            AdasState        adas,
            MaintenanceState maintenance) {
        this.motion      = motion;
        this.drivetrain  = drivetrain;
        this.brakes      = brakes;
        this.steering    = steering;
        this.lights      = lights;
        this.cabin       = cabin;
        this.fuel        = fuel;
        this.audio       = audio;
        this.adas        = adas;
        this.maintenance = maintenance;
    }
}
