package io.github.alexpotv.clusterapi;

import io.github.alexpotv.clusterapi.vehicle.AudioState;

/**
 * Receives push updates for the audio data group (source, volume, and mute).
 *
 * Implemented by the plugin; registered with {@link IClusterDataService}.
 * Calls arrive on a binder thread, not the caller's main thread — hop to the
 * main thread before touching any UI.
 */
oneway interface IAudioStateListener {
    void onAudioStateChanged(in AudioState state);
}
