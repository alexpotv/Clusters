package io.github.alexpotv.clusterapi;

import io.github.alexpotv.clusterapi.vehicle.CabinState;

/**
 * Receives push updates for the cabin data group (currently just driver
 * seatbelt status — doors and trunk are not yet forwarded by the underlying
 * middleware and will be added additively once available).
 *
 * Implemented by the plugin; registered with {@link IClusterDataService}.
 * Calls arrive on a binder thread, not the caller's main thread — hop to the
 * main thread before touching any UI.
 */
oneway interface ICabinStateListener {
    void onCabinStateChanged(in CabinState state);
}
