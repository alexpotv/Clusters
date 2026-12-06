package io.github.alexpotv.clusterapi.vehicle;

import android.os.Parcel;
import android.os.Parcelable;
import android.os.SystemClock;

/**
 * Speed, RPM, pedals, wheel speeds, and accelerations.
 *
 * Part of the cluster-api data contract — additive-only across versions. Existing
 * fields never change type or meaning; new fields are only ever appended.
 */
public final class MotionState implements Parcelable {

    /** Vehicle speed, km/h. -1 = not received. */
    public final int speedKmh;
    /** FCAN-reported speed, km/h. NaN = not received. */
    public final double fcanSpeedKph;
    /** Speed as shown on the cluster's own display, km/h. -1 = not received. */
    public final int displaySpeedKph;
    /** Engine speed, RPM. -1 = not received. */
    public final int rpm;
    /** Accelerator pedal position, raw 0-255. -1 = not received. */
    public final int pedalGas;
    /** True when the accelerator pedal is pressed. */
    public final boolean gasPressed;
    /** Front-left wheel speed, km/h. NaN = not received. */
    public final double wheelSpeedFl;
    /** Front-right wheel speed, km/h. NaN = not received. */
    public final double wheelSpeedFr;
    /** Rear-left wheel speed, km/h. NaN = not received. */
    public final double wheelSpeedRl;
    /** Rear-right wheel speed, km/h. NaN = not received. */
    public final double wheelSpeedRr;
    /** Lateral acceleration, m/s². NaN = not received. */
    public final double latAccelMs2;
    /** Longitudinal acceleration, m/s². NaN = not received. */
    public final double longAccelMs2;
    /** {@link SystemClock#elapsedRealtime()} when this state was captured. */
    public final long timestampMillis;

    private MotionState(Builder b) {
        speedKmh        = b.speedKmh;
        fcanSpeedKph    = b.fcanSpeedKph;
        displaySpeedKph = b.displaySpeedKph;
        rpm             = b.rpm;
        pedalGas        = b.pedalGas;
        gasPressed      = b.gasPressed;
        wheelSpeedFl    = b.wheelSpeedFl;
        wheelSpeedFr    = b.wheelSpeedFr;
        wheelSpeedRl    = b.wheelSpeedRl;
        wheelSpeedRr    = b.wheelSpeedRr;
        latAccelMs2     = b.latAccelMs2;
        longAccelMs2    = b.longAccelMs2;
        timestampMillis = b.timestampMillis;
    }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        int     speedKmh        = -1;
        double  fcanSpeedKph    = Double.NaN;
        int     displaySpeedKph = -1;
        int     rpm             = -1;
        int     pedalGas        = -1;
        boolean gasPressed      = false;
        double  wheelSpeedFl    = Double.NaN;
        double  wheelSpeedFr    = Double.NaN;
        double  wheelSpeedRl    = Double.NaN;
        double  wheelSpeedRr    = Double.NaN;
        double  latAccelMs2     = Double.NaN;
        double  longAccelMs2    = Double.NaN;
        long    timestampMillis = SystemClock.elapsedRealtime();

        public Builder speedKmh(int v)          { speedKmh = v;        return this; }
        public Builder fcanSpeedKph(double v)   { fcanSpeedKph = v;    return this; }
        public Builder displaySpeedKph(int v)   { displaySpeedKph = v; return this; }
        public Builder rpm(int v)               { rpm = v;             return this; }
        public Builder pedalGas(int v)          { pedalGas = v;        return this; }
        public Builder gasPressed(boolean v)    { gasPressed = v;      return this; }
        public Builder wheelSpeedFl(double v)   { wheelSpeedFl = v;    return this; }
        public Builder wheelSpeedFr(double v)   { wheelSpeedFr = v;    return this; }
        public Builder wheelSpeedRl(double v)   { wheelSpeedRl = v;    return this; }
        public Builder wheelSpeedRr(double v)   { wheelSpeedRr = v;    return this; }
        public Builder latAccelMs2(double v)    { latAccelMs2 = v;     return this; }
        public Builder longAccelMs2(double v)   { longAccelMs2 = v;    return this; }
        public Builder timestampMillis(long v)  { timestampMillis = v; return this; }
        public MotionState build()              { return new MotionState(this); }
    }

    // -------------------------------------------------------------------------
    // Parcelable
    // -------------------------------------------------------------------------

    private MotionState(Parcel in) {
        speedKmh        = in.readInt();
        fcanSpeedKph    = in.readDouble();
        displaySpeedKph = in.readInt();
        rpm             = in.readInt();
        pedalGas        = in.readInt();
        gasPressed      = in.readByte() != 0;
        wheelSpeedFl    = in.readDouble();
        wheelSpeedFr    = in.readDouble();
        wheelSpeedRl    = in.readDouble();
        wheelSpeedRr    = in.readDouble();
        latAccelMs2     = in.readDouble();
        longAccelMs2    = in.readDouble();
        timestampMillis = in.readLong();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(speedKmh);
        dest.writeDouble(fcanSpeedKph);
        dest.writeInt(displaySpeedKph);
        dest.writeInt(rpm);
        dest.writeInt(pedalGas);
        dest.writeByte((byte) (gasPressed ? 1 : 0));
        dest.writeDouble(wheelSpeedFl);
        dest.writeDouble(wheelSpeedFr);
        dest.writeDouble(wheelSpeedRl);
        dest.writeDouble(wheelSpeedRr);
        dest.writeDouble(latAccelMs2);
        dest.writeDouble(longAccelMs2);
        dest.writeLong(timestampMillis);
    }

    @Override
    public int describeContents() { return 0; }

    public static final Creator<MotionState> CREATOR = new Creator<MotionState>() {
        @Override public MotionState createFromParcel(Parcel in) { return new MotionState(in); }
        @Override public MotionState[] newArray(int size)        { return new MotionState[size]; }
    };
}
