package io.github.alexpotv.clusterapi.vehicle;

import android.os.Parcel;
import android.os.Parcelable;
import android.os.SystemClock;

/**
 * LKAS, CMBS, and road departure mitigation.
 *
 * Part of the cluster-api data contract — additive-only across versions. Existing
 * fields never change type or meaning; new fields are only ever appended.
 *
 * Cruise-control set speed is not exposed yet: it is not currently populated by
 * the host app. It will be added once implemented.
 */
public final class AdasState implements Parcelable {

    /** True when Lane Keeping Assist is actively steering. */
    public final boolean lkasActive;
    /** True when Lane Keeping Assist has failed. */
    public final boolean lkasFailed;
    /** True when Lane Keeping Assist is in adjustment mode. */
    public final boolean lkasAdjMode;
    /** Collision Mitigation Braking System following distance setting. -1 = not received. */
    public final int cmbsDistance;
    /** Lane-departure buzzer status. -1 = not received. */
    public final int lkasBuzzerStatus;
    /** Road Departure Mitigation status. -1 = not received. */
    public final int rdmStatus;
    /** {@link SystemClock#elapsedRealtime()} when this state was captured. */
    public final long timestampMillis;

    private AdasState(Builder b) {
        lkasActive       = b.lkasActive;
        lkasFailed       = b.lkasFailed;
        lkasAdjMode      = b.lkasAdjMode;
        cmbsDistance     = b.cmbsDistance;
        lkasBuzzerStatus = b.lkasBuzzerStatus;
        rdmStatus        = b.rdmStatus;
        timestampMillis  = b.timestampMillis;
    }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        boolean lkasActive       = false;
        boolean lkasFailed       = false;
        boolean lkasAdjMode      = false;
        int     cmbsDistance     = -1;
        int     lkasBuzzerStatus = -1;
        int     rdmStatus        = -1;
        long    timestampMillis  = SystemClock.elapsedRealtime();

        public Builder lkasActive(boolean v)       { lkasActive = v;       return this; }
        public Builder lkasFailed(boolean v)       { lkasFailed = v;       return this; }
        public Builder lkasAdjMode(boolean v)      { lkasAdjMode = v;      return this; }
        public Builder cmbsDistance(int v)         { cmbsDistance = v;     return this; }
        public Builder lkasBuzzerStatus(int v)     { lkasBuzzerStatus = v; return this; }
        public Builder rdmStatus(int v)            { rdmStatus = v;        return this; }
        public Builder timestampMillis(long v)     { timestampMillis = v;  return this; }
        public AdasState build()                   { return new AdasState(this); }
    }

    // -------------------------------------------------------------------------
    // Parcelable
    // -------------------------------------------------------------------------

    private AdasState(Parcel in) {
        lkasActive       = in.readByte() != 0;
        lkasFailed       = in.readByte() != 0;
        lkasAdjMode      = in.readByte() != 0;
        cmbsDistance     = in.readInt();
        lkasBuzzerStatus = in.readInt();
        rdmStatus        = in.readInt();
        timestampMillis  = in.readLong();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeByte((byte) (lkasActive ? 1 : 0));
        dest.writeByte((byte) (lkasFailed ? 1 : 0));
        dest.writeByte((byte) (lkasAdjMode ? 1 : 0));
        dest.writeInt(cmbsDistance);
        dest.writeInt(lkasBuzzerStatus);
        dest.writeInt(rdmStatus);
        dest.writeLong(timestampMillis);
    }

    @Override
    public int describeContents() { return 0; }

    public static final Creator<AdasState> CREATOR = new Creator<AdasState>() {
        @Override public AdasState createFromParcel(Parcel in) { return new AdasState(in); }
        @Override public AdasState[] newArray(int size)        { return new AdasState[size]; }
    };
}
