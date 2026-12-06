package io.github.alexpotv.clusterapi;

import io.github.alexpotv.clusterapi.vehicle.SteeringState;

/**
 * Receives push updates for the steering data group (wheel angle and sensor
 * health).
 *
 * Implemented by the plugin; registered with {@link IClusterDataService}.
 * Calls arrive on a binder thread, not the caller's main thread — hop to the
 * main thread before touching any UI.
 */
oneway interface ISteeringStateListener {
    void onSteeringStateChanged(in SteeringState state);
}
