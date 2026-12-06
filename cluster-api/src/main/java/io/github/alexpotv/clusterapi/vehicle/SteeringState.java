package io.github.alexpotv.clusterapi.vehicle;

import android.os.Parcel;
import android.os.Parcelable;
import android.os.SystemClock;

/**
 * Steering wheel angle and sensor health.
 *
 * Part of the cluster-api data contract — additive-only across versions. Existing
 * fields never change type or meaning; new fields are only ever appended.
 */
public final class SteeringState implements Parcelable {

    /** Steering wheel angle, degrees (positive = right). NaN = not received. */
    public final double angleDeg;
    /** True when the steering angle sensor reports healthy. */
    public final boolean sensorOk;
    /** {@link SystemClock#elapsedRealtime()} when this state was captured. */
    public final long timestampMillis;

    private SteeringState(Builder b) {
        angleDeg        = b.angleDeg;
        sensorOk        = b.sensorOk;
        timestampMillis = b.timestampMillis;
    }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        double  angleDeg        = Double.NaN;
        boolean sensorOk        = false;
        long    timestampMillis = SystemClock.elapsedRealtime();

        public Builder angleDeg(double v)      { angleDeg = v;        return this; }
        public Builder sensorOk(boolean v)     { sensorOk = v;        return this; }
        public Builder timestampMillis(long v) { timestampMillis = v; return this; }
        public SteeringState build()           { return new SteeringState(this); }
    }

    // -------------------------------------------------------------------------
    // Parcelable
    // -------------------------------------------------------------------------

    private SteeringState(Parcel in) {
        angleDeg        = in.readDouble();
        sensorOk        = in.readByte() != 0;
        timestampMillis = in.readLong();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeDouble(angleDeg);
        dest.writeByte((byte) (sensorOk ? 1 : 0));
        dest.writeLong(timestampMillis);
    }

    @Override
    public int describeContents() { return 0; }

    public static final Creator<SteeringState> CREATOR = new Creator<SteeringState>() {
        @Override public SteeringState createFromParcel(Parcel in) { return new SteeringState(in); }
        @Override public SteeringState[] newArray(int size)        { return new SteeringState[size]; }
    };
}
