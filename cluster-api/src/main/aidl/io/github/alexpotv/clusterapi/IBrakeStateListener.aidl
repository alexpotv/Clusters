package io.github.alexpotv.clusterapi;

import io.github.alexpotv.clusterapi.vehicle.BrakeState;

/**
 * Receives push updates for the brake data group (pedal, parking brake,
 * pressure, and stability-control warning flags).
 *
 * Implemented by the plugin; registered with {@link IClusterDataService}.
 * Calls arrive on a binder thread, not the caller's main thread — hop to the
 * main thread before touching any UI.
 */
oneway interface IBrakeStateListener {
    void onBrakeStateChanged(in BrakeState state);
}
