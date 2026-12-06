package io.github.alexpotv.clusterapi.vehicle;

import android.os.Parcel;
import android.os.Parcelable;
import android.os.SystemClock;

/**
 * Fuel level and driving range.
 *
 * Part of the cluster-api data contract — additive-only across versions. Existing
 * fields never change type or meaning; new fields are only ever appended.
 */
public final class FuelState implements Parcelable {

    /** Driving range remaining, in {@link #rangeInMiles ? miles : kilometers}. -1 = not received. */
    public final int range;
    /** True when {@link #range} is in miles, false for kilometers. */
    public final boolean rangeInMiles;
    /** Fuel level, raw 0-255. -1 = not received. */
    public final int level;
    /** {@link SystemClock#elapsedRealtime()} when this state was captured. Use to detect staleness. */
    public final long timestampMillis;

    private FuelState(Builder b) {
        range           = b.range;
        rangeInMiles    = b.rangeInMiles;
        level           = b.level;
        timestampMillis = b.timestampMillis;
    }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        int     range           = -1;
        boolean rangeInMiles    = false;
        int     level           = -1;
        long    timestampMillis = SystemClock.elapsedRealtime();

        public Builder range(int v)           { range = v;           return this; }
        public Builder rangeInMiles(boolean v){ rangeInMiles = v;    return this; }
        public Builder level(int v)           { level = v;           return this; }
        public Builder timestampMillis(long v){ timestampMillis = v; return this; }
        public FuelState build()              { return new FuelState(this); }
    }

    // -------------------------------------------------------------------------
    // Parcelable
    // -------------------------------------------------------------------------

    private FuelState(Parcel in) {
        range           = in.readInt();
        rangeInMiles    = in.readByte() != 0;
        level           = in.readInt();
        timestampMillis = in.readLong();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(range);
        dest.writeByte((byte) (rangeInMiles ? 1 : 0));
        dest.writeInt(level);
        dest.writeLong(timestampMillis);
    }

    @Override
    public int describeContents() { return 0; }

    public static final Creator<FuelState> CREATOR = new Creator<FuelState>() {
        @Override public FuelState createFromParcel(Parcel in) { return new FuelState(in); }
        @Override public FuelState[] newArray(int size)        { return new FuelState[size]; }
    };
}
