package io.github.alexpotv.clusterapi;

import io.github.alexpotv.clusterapi.vehicle.FuelState;

/**
 * Receives push updates for the fuel/range data group.
 *
 * Implemented by the plugin; registered with {@link IClusterDataService}.
 * Calls arrive on a binder thread, not the caller's main thread — hop to the
 * main thread before touching any UI.
 */
oneway interface IFuelStateListener {
    void onFuelStateChanged(in FuelState state);
}
