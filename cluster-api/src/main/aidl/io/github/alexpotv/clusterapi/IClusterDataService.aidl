package io.github.alexpotv.clusterapi;

import io.github.alexpotv.clusterapi.IAdasStateListener;
import io.github.alexpotv.clusterapi.IAudioStateListener;
import io.github.alexpotv.clusterapi.IBrakeStateListener;
import io.github.alexpotv.clusterapi.ICabinStateListener;
import io.github.alexpotv.clusterapi.IDrivetrainStateListener;
import io.github.alexpotv.clusterapi.IFuelStateListener;
import io.github.alexpotv.clusterapi.ILightsStateListener;
import io.github.alexpotv.clusterapi.IMaintenanceStateListener;
import io.github.alexpotv.clusterapi.IMotionStateListener;
import io.github.alexpotv.clusterapi.ISteeringStateListener;

/**
 * Entry point for real-time vehicle data. Bind to this service (see
 * {@link io.github.alexpotv.clusterapi.ClusterApiContract} for the bind action,
 * required permission, and host package) to register per-group listeners.
 *
 * One register/unregister method pair per logical data group — new groups are
 * added here as new method pairs, never by changing an existing group's shape.
 * Registering replays the current value immediately, then pushes on every change.
 */
interface IClusterDataService {
    /** Start receiving MotionState updates. Replays the current value immediately. */
    void registerMotionStateListener(IMotionStateListener listener);
    /** Stop receiving MotionState updates. No-op if not registered. */
    void unregisterMotionStateListener(IMotionStateListener listener);

    /** Start receiving DrivetrainState updates. Replays the current value immediately. */
    void registerDrivetrainStateListener(IDrivetrainStateListener listener);
    /** Stop receiving DrivetrainState updates. No-op if not registered. */
    void unregisterDrivetrainStateListener(IDrivetrainStateListener listener);

    /** Start receiving BrakeState updates. Replays the current value immediately. */
    void registerBrakeStateListener(IBrakeStateListener listener);
    /** Stop receiving BrakeState updates. No-op if not registered. */
    void unregisterBrakeStateListener(IBrakeStateListener listener);

    /** Start receiving SteeringState updates. Replays the current value immediately. */
    void registerSteeringStateListener(ISteeringStateListener listener);
    /** Stop receiving SteeringState updates. No-op if not registered. */
    void unregisterSteeringStateListener(ISteeringStateListener listener);

    /** Start receiving LightsState updates. Replays the current value immediately. */
    void registerLightsStateListener(ILightsStateListener listener);
    /** Stop receiving LightsState updates. No-op if not registered. */
    void unregisterLightsStateListener(ILightsStateListener listener);

    /** Start receiving CabinState updates. Replays the current value immediately. */
    void registerCabinStateListener(ICabinStateListener listener);
    /** Stop receiving CabinState updates. No-op if not registered. */
    void unregisterCabinStateListener(ICabinStateListener listener);

    /** Start receiving FuelState updates. Replays the current value immediately. */
    void registerFuelStateListener(IFuelStateListener listener);
    /** Stop receiving FuelState updates. No-op if not registered. */
    void unregisterFuelStateListener(IFuelStateListener listener);

    /** Start receiving AudioState updates. Replays the current value immediately. */
    void registerAudioStateListener(IAudioStateListener listener);
    /** Stop receiving AudioState updates. No-op if not registered. */
    void unregisterAudioStateListener(IAudioStateListener listener);

    /** Start receiving AdasState updates. Replays the current value immediately. */
    void registerAdasStateListener(IAdasStateListener listener);
    /** Stop receiving AdasState updates. No-op if not registered. */
    void unregisterAdasStateListener(IAdasStateListener listener);

    /** Start receiving MaintenanceState updates. Replays the current value immediately. */
    void registerMaintenanceStateListener(IMaintenanceStateListener listener);
    /** Stop receiving MaintenanceState updates. No-op if not registered. */
    void unregisterMaintenanceStateListener(IMaintenanceStateListener listener);
}
