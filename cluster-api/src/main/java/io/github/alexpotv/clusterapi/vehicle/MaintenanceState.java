package io.github.alexpotv.clusterapi.vehicle;

import android.os.Parcel;
import android.os.Parcelable;
import android.os.SystemClock;

/**
 * Oil life and service interval.
 *
 * Part of the cluster-api data contract — additive-only across versions. Existing
 * fields never change type or meaning; new fields are only ever appended.
 */
public final class MaintenanceState implements Parcelable {

    /** Remaining oil life, scale 0-15 (15=new, 0=change required). -1 = not received. */
    public final int oilLife;
    /** Distance to next service, in units given by {@link #maintUnit}. -1 = not received. */
    public final int maintData;
    /** Unit for {@link #maintData}: 0=km, 1=miles. -1 = not received. */
    public final int maintUnit;
    /** {@link SystemClock#elapsedRealtime()} when this state was captured. */
    public final long timestampMillis;

    private MaintenanceState(Builder b) {
        oilLife         = b.oilLife;
        maintData       = b.maintData;
        maintUnit       = b.maintUnit;
        timestampMillis = b.timestampMillis;
    }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        int  oilLife         = -1;
        int  maintData       = -1;
        int  maintUnit       = -1;
        long timestampMillis = SystemClock.elapsedRealtime();

        public Builder oilLife(int v)          { oilLife = v;         return this; }
        public Builder maintData(int v)        { maintData = v;       return this; }
        public Builder maintUnit(int v)        { maintUnit = v;       return this; }
        public Builder timestampMillis(long v) { timestampMillis = v; return this; }
        public MaintenanceState build()        { return new MaintenanceState(this); }
    }

    // -------------------------------------------------------------------------
    // Parcelable
    // -------------------------------------------------------------------------

    private MaintenanceState(Parcel in) {
        oilLife         = in.readInt();
        maintData       = in.readInt();
        maintUnit       = in.readInt();
        timestampMillis = in.readLong();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(oilLife);
        dest.writeInt(maintData);
        dest.writeInt(maintUnit);
        dest.writeLong(timestampMillis);
    }

    @Override
    public int describeContents() { return 0; }

    public static final Creator<MaintenanceState> CREATOR = new Creator<MaintenanceState>() {
        @Override public MaintenanceState createFromParcel(Parcel in) { return new MaintenanceState(in); }
        @Override public MaintenanceState[] newArray(int size)        { return new MaintenanceState[size]; }
    };
}
