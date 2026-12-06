package io.github.alexpotv.clusterapi;

import io.github.alexpotv.clusterapi.vehicle.MaintenanceState;

/**
 * Receives push updates for the maintenance data group (oil life and service
 * interval).
 *
 * Implemented by the plugin; registered with {@link IClusterDataService}.
 * Calls arrive on a binder thread, not the caller's main thread — hop to the
 * main thread before touching any UI.
 */
oneway interface IMaintenanceStateListener {
    void onMaintenanceStateChanged(in MaintenanceState state);
}
