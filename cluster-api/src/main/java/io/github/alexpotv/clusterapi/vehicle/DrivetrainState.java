package io.github.alexpotv.clusterapi.vehicle;

import android.os.Parcel;
import android.os.Parcelable;
import android.os.SystemClock;

/**
 * Gear selector, CVT position, and reverse light.
 *
 * Part of the cluster-api data contract — additive-only across versions. Existing
 * fields never change type or meaning; new fields are only ever appended.
 */
public final class DrivetrainState implements Parcelable {

    /** Coarse shift position: 0=P, 1=R, 2=N, 3=other. -1 = unknown. */
    public final int shiftPosition;
    /** Gear bitmask: 1=P, 2=R, 4=N, 8=D. -1 = unknown/fault. */
    public final int gear;
    /** Decoded gear-shifter position: 1=P, 2=R, 3=N, 4=D, 7=L, 10=S. -1 = not received. */
    public final int gearShifter;
    /** True when the reverse/back-up light is on. */
    public final boolean reverseLight;
    /** {@link SystemClock#elapsedRealtime()} when this state was captured. */
    public final long timestampMillis;

    private DrivetrainState(Builder b) {
        shiftPosition   = b.shiftPosition;
        gear            = b.gear;
        gearShifter     = b.gearShifter;
        reverseLight    = b.reverseLight;
        timestampMillis = b.timestampMillis;
    }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        int     shiftPosition   = -1;
        int     gear            = -1;
        int     gearShifter     = -1;
        boolean reverseLight    = false;
        long    timestampMillis = SystemClock.elapsedRealtime();

        public Builder shiftPosition(int v)    { shiftPosition = v;   return this; }
        public Builder gear(int v)             { gear = v;            return this; }
        public Builder gearShifter(int v)      { gearShifter = v;     return this; }
        public Builder reverseLight(boolean v) { reverseLight = v;    return this; }
        public Builder timestampMillis(long v) { timestampMillis = v; return this; }
        public DrivetrainState build()         { return new DrivetrainState(this); }
    }

    // -------------------------------------------------------------------------
    // Parcelable
    // -------------------------------------------------------------------------

    private DrivetrainState(Parcel in) {
        shiftPosition   = in.readInt();
        gear            = in.readInt();
        gearShifter     = in.readInt();
        reverseLight    = in.readByte() != 0;
        timestampMillis = in.readLong();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(shiftPosition);
        dest.writeInt(gear);
        dest.writeInt(gearShifter);
        dest.writeByte((byte) (reverseLight ? 1 : 0));
        dest.writeLong(timestampMillis);
    }

    @Override
    public int describeContents() { return 0; }

    public static final Creator<DrivetrainState> CREATOR = new Creator<DrivetrainState>() {
        @Override public DrivetrainState createFromParcel(Parcel in) { return new DrivetrainState(in); }
        @Override public DrivetrainState[] newArray(int size)        { return new DrivetrainState[size]; }
    };
}
