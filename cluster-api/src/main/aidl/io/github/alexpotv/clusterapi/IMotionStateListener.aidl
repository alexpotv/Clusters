package io.github.alexpotv.clusterapi;

import io.github.alexpotv.clusterapi.vehicle.MotionState;

/**
 * Receives push updates for the motion data group (speed, RPM, pedals, wheel
 * speeds, accelerations).
 *
 * Implemented by the plugin; registered with {@link IClusterDataService}.
 * Calls arrive on a binder thread, not the caller's main thread — hop to the
 * main thread before touching any UI.
 */
oneway interface IMotionStateListener {
    void onMotionStateChanged(in MotionState state);
}
