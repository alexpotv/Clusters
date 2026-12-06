package io.github.alexpotv.clusterapi;

import io.github.alexpotv.clusterapi.vehicle.AdasState;

/**
 * Receives push updates for the ADAS data group (LKAS, CMBS, and road
 * departure mitigation).
 *
 * Implemented by the plugin; registered with {@link IClusterDataService}.
 * Calls arrive on a binder thread, not the caller's main thread — hop to the
 * main thread before touching any UI.
 */
oneway interface IAdasStateListener {
    void onAdasStateChanged(in AdasState state);
}
