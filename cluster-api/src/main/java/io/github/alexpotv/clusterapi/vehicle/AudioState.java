package io.github.alexpotv.clusterapi.vehicle;

import android.os.Parcel;
import android.os.Parcelable;
import android.os.SystemClock;

/**
 * Audio source, volume, and mute.
 *
 * Part of the cluster-api data contract — additive-only across versions. Existing
 * fields never change type or meaning; new fields are only ever appended.
 */
public final class AudioState implements Parcelable {

    /** Current audio source id. -1 = not received. */
    public final int source;
    /** Current volume level. */
    public final int volume;
    /** Maximum volume level. */
    public final int volumeMax;
    /** True when audio is muted. */
    public final boolean mute;
    /** True when music/media is actively playing. */
    public final boolean musicPlaying;
    /** {@link SystemClock#elapsedRealtime()} when this state was captured. */
    public final long timestampMillis;

    private AudioState(Builder b) {
        source          = b.source;
        volume          = b.volume;
        volumeMax       = b.volumeMax;
        mute            = b.mute;
        musicPlaying    = b.musicPlaying;
        timestampMillis = b.timestampMillis;
    }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        int     source          = -1;
        int     volume          = -1;
        int     volumeMax       = -1;
        boolean mute            = false;
        boolean musicPlaying    = false;
        long    timestampMillis = SystemClock.elapsedRealtime();

        public Builder source(int v)           { source = v;          return this; }
        public Builder volume(int v)           { volume = v;          return this; }
        public Builder volumeMax(int v)        { volumeMax = v;       return this; }
        public Builder mute(boolean v)         { mute = v;            return this; }
        public Builder musicPlaying(boolean v) { musicPlaying = v;    return this; }
        public Builder timestampMillis(long v) { timestampMillis = v; return this; }
        public AudioState build()              { return new AudioState(this); }
    }

    // -------------------------------------------------------------------------
    // Parcelable
    // -------------------------------------------------------------------------

    private AudioState(Parcel in) {
        source          = in.readInt();
        volume          = in.readInt();
        volumeMax       = in.readInt();
        mute            = in.readByte() != 0;
        musicPlaying    = in.readByte() != 0;
        timestampMillis = in.readLong();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(source);
        dest.writeInt(volume);
        dest.writeInt(volumeMax);
        dest.writeByte((byte) (mute ? 1 : 0));
        dest.writeByte((byte) (musicPlaying ? 1 : 0));
        dest.writeLong(timestampMillis);
    }

    @Override
    public int describeContents() { return 0; }

    public static final Creator<AudioState> CREATOR = new Creator<AudioState>() {
        @Override public AudioState createFromParcel(Parcel in) { return new AudioState(in); }
        @Override public AudioState[] newArray(int size)        { return new AudioState[size]; }
    };
}
