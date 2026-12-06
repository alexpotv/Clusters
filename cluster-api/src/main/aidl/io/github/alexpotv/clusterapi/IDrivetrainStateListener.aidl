package io.github.alexpotv.clusterapi;

import io.github.alexpotv.clusterapi.vehicle.DrivetrainState;

/**
 * Receives push updates for the drivetrain data group (gear selector, CVT
 * position, reverse light).
 *
 * Implemented by the plugin; registered with {@link IClusterDataService}.
 * Calls arrive on a binder thread, not the caller's main thread — hop to the
 * main thread before touching any UI.
 */
oneway interface IDrivetrainStateListener {
    void onDrivetrainStateChanged(in DrivetrainState state);
}
