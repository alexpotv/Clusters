package io.github.alexpotv.clusterapi.vehicle;

import android.os.Parcel;
import android.os.Parcelable;
import android.os.SystemClock;

/**
 * Exterior lights, turn signals, wipers, and ADAS main switch.
 *
 * Part of the cluster-api data contract — additive-only across versions. Existing
 * fields never change type or meaning; new fields are only ever appended.
 *
 * High-beam status is not exposed: the underlying middleware never forwards it,
 * so it would always read as unset. It will be added once a real signal exists.
 */
public final class LightsState implements Parcelable {

    /** True when general illumination is on (VehicleInfoManager source). */
    public final boolean lightsOn;
    /** True when the left turn signal is engaged (VehicleInfoManager source). */
    public final boolean turnLeft;
    /** True when the right turn signal is engaged (VehicleInfoManager source). */
    public final boolean turnRight;
    /** True when the left blinker is flashing (FCAN/BCAN source). */
    public final boolean leftBlinker;
    /** True when the right blinker is flashing (FCAN/BCAN source). */
    public final boolean rightBlinker;
    /** True when the headlights are on (BCAN source). */
    public final boolean headlightsOn;
    /** Wiper status: 0=off, 2=low, 4=high. -1 = not received. */
    public final int wipers;
    /** True when the LKAS/ACC main switch is on. */
    public final boolean mainOn;
    /** {@link SystemClock#elapsedRealtime()} when this state was captured. */
    public final long timestampMillis;

    private LightsState(Builder b) {
        lightsOn        = b.lightsOn;
        turnLeft        = b.turnLeft;
        turnRight       = b.turnRight;
        leftBlinker     = b.leftBlinker;
        rightBlinker    = b.rightBlinker;
        headlightsOn    = b.headlightsOn;
        wipers          = b.wipers;
        mainOn          = b.mainOn;
        timestampMillis = b.timestampMillis;
    }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        boolean lightsOn        = false;
        boolean turnLeft        = false;
        boolean turnRight       = false;
        boolean leftBlinker     = false;
        boolean rightBlinker    = false;
        boolean headlightsOn    = false;
        int     wipers          = -1;
        boolean mainOn          = false;
        long    timestampMillis = SystemClock.elapsedRealtime();

        public Builder lightsOn(boolean v)     { lightsOn = v;        return this; }
        public Builder turnLeft(boolean v)     { turnLeft = v;        return this; }
        public Builder turnRight(boolean v)    { turnRight = v;       return this; }
        public Builder leftBlinker(boolean v)  { leftBlinker = v;     return this; }
        public Builder rightBlinker(boolean v) { rightBlinker = v;    return this; }
        public Builder headlightsOn(boolean v) { headlightsOn = v;    return this; }
        public Builder wipers(int v)           { wipers = v;          return this; }
        public Builder mainOn(boolean v)       { mainOn = v;          return this; }
        public Builder timestampMillis(long v) { timestampMillis = v; return this; }
        public LightsState build()             { return new LightsState(this); }
    }

    // -------------------------------------------------------------------------
    // Parcelable
    // -------------------------------------------------------------------------

    private LightsState(Parcel in) {
        lightsOn        = in.readByte() != 0;
        turnLeft        = in.readByte() != 0;
        turnRight       = in.readByte() != 0;
        leftBlinker     = in.readByte() != 0;
        rightBlinker    = in.readByte() != 0;
        headlightsOn    = in.readByte() != 0;
        wipers          = in.readInt();
        mainOn          = in.readByte() != 0;
        timestampMillis = in.readLong();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeByte((byte) (lightsOn ? 1 : 0));
        dest.writeByte((byte) (turnLeft ? 1 : 0));
        dest.writeByte((byte) (turnRight ? 1 : 0));
        dest.writeByte((byte) (leftBlinker ? 1 : 0));
        dest.writeByte((byte) (rightBlinker ? 1 : 0));
        dest.writeByte((byte) (headlightsOn ? 1 : 0));
        dest.writeInt(wipers);
        dest.writeByte((byte) (mainOn ? 1 : 0));
        dest.writeLong(timestampMillis);
    }

    @Override
    public int describeContents() { return 0; }

    public static final Creator<LightsState> CREATOR = new Creator<LightsState>() {
        @Override public LightsState createFromParcel(Parcel in) { return new LightsState(in); }
        @Override public LightsState[] newArray(int size)        { return new LightsState[size]; }
    };
}
