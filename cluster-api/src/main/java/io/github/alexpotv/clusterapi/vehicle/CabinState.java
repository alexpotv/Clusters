package io.github.alexpotv.clusterapi.vehicle;

import android.os.Parcel;
import android.os.Parcelable;
import android.os.SystemClock;

/**
 * Cabin status.
 *
 * Part of the cluster-api data contract — additive-only across versions. Existing
 * fields never change type or meaning; new fields are only ever appended.
 *
 * Door and trunk status are not exposed: the underlying middleware never
 * forwards them, so they would always read as unset. They will be added once
 * a real signal exists.
 */
public final class CabinState implements Parcelable {

    /** True when the driver's seatbelt is latched. */
    public final boolean seatbeltDriver;
    /** {@link SystemClock#elapsedRealtime()} when this state was captured. */
    public final long timestampMillis;

    private CabinState(Builder b) {
        seatbeltDriver  = b.seatbeltDriver;
        timestampMillis = b.timestampMillis;
    }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        boolean seatbeltDriver  = false;
        long    timestampMillis = SystemClock.elapsedRealtime();

        public Builder seatbeltDriver(boolean v) { seatbeltDriver = v;  return this; }
        public Builder timestampMillis(long v)   { timestampMillis = v; return this; }
        public CabinState build()                { return new CabinState(this); }
    }

    // -------------------------------------------------------------------------
    // Parcelable
    // -------------------------------------------------------------------------

    private CabinState(Parcel in) {
        seatbeltDriver  = in.readByte() != 0;
        timestampMillis = in.readLong();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeByte((byte) (seatbeltDriver ? 1 : 0));
        dest.writeLong(timestampMillis);
    }

    @Override
    public int describeContents() { return 0; }

    public static final Creator<CabinState> CREATOR = new Creator<CabinState>() {
        @Override public CabinState createFromParcel(Parcel in) { return new CabinState(in); }
        @Override public CabinState[] newArray(int size)        { return new CabinState[size]; }
    };
}
