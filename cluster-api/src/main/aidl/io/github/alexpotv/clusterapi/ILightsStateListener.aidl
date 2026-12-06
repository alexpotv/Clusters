package io.github.alexpotv.clusterapi;

import io.github.alexpotv.clusterapi.vehicle.LightsState;

/**
 * Receives push updates for the lights data group (exterior lights, turn
 * signals, wipers, and ADAS main switch).
 *
 * Implemented by the plugin; registered with {@link IClusterDataService}.
 * Calls arrive on a binder thread, not the caller's main thread — hop to the
 * main thread before touching any UI.
 */
oneway interface ILightsStateListener {
    void onLightsStateChanged(in LightsState state);
}
