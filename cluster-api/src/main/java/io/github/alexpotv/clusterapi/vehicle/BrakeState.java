package io.github.alexpotv.clusterapi.vehicle;

import android.os.Parcel;
import android.os.Parcelable;
import android.os.SystemClock;

/**
 * Brake pedal, parking brake, pressure, and stability-control flags.
 *
 * Part of the cluster-api data contract — additive-only across versions. Existing
 * fields never change type or meaning; new fields are only ever appended.
 */
public final class BrakeState implements Parcelable {

    /** True when the brake pedal is pressed (VehicleInfoManager source). */
    public final boolean pedalPressed;
    /** True when the brake pedal is pressed (FCAN source). */
    public final boolean fcanBrakePressed;
    /** True when the parking brake is engaged (VehicleInfoManager source). */
    public final boolean parkingBrake;
    /** True when the parking brake is engaged (FCAN/BCAN source). */
    public final boolean parkingBrakeOn;
    /** Brake master-cylinder pressure, bar. NaN = not received. */
    public final double userBrakeBar;
    /** True when ABS/TCS is actively braking on its own. */
    public final boolean computerBraking;
    /** True when VSA (stability control) is disabled. */
    public final boolean espDisabled;
    /** True when the brake fluid warning is active. */
    public final boolean brakeFluidWarning;
    /** True when the ABS warning is active. */
    public final boolean absWarning;
    /** True when the general brake warning is active. */
    public final boolean brakeWarning;
    /** True when the tire-puncture warning is active. */
    public final boolean punctureWarning;
    /** {@link SystemClock#elapsedRealtime()} when this state was captured. */
    public final long timestampMillis;

    private BrakeState(Builder b) {
        pedalPressed      = b.pedalPressed;
        fcanBrakePressed  = b.fcanBrakePressed;
        parkingBrake      = b.parkingBrake;
        parkingBrakeOn    = b.parkingBrakeOn;
        userBrakeBar      = b.userBrakeBar;
        computerBraking   = b.computerBraking;
        espDisabled       = b.espDisabled;
        brakeFluidWarning = b.brakeFluidWarning;
        absWarning        = b.absWarning;
        brakeWarning      = b.brakeWarning;
        punctureWarning   = b.punctureWarning;
        timestampMillis   = b.timestampMillis;
    }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        boolean pedalPressed      = false;
        boolean fcanBrakePressed  = false;
        boolean parkingBrake      = false;
        boolean parkingBrakeOn    = false;
        double  userBrakeBar      = Double.NaN;
        boolean computerBraking   = false;
        boolean espDisabled       = false;
        boolean brakeFluidWarning = false;
        boolean absWarning        = false;
        boolean brakeWarning      = false;
        boolean punctureWarning   = false;
        long    timestampMillis   = SystemClock.elapsedRealtime();

        public Builder pedalPressed(boolean v)      { pedalPressed = v;      return this; }
        public Builder fcanBrakePressed(boolean v)  { fcanBrakePressed = v;  return this; }
        public Builder parkingBrake(boolean v)      { parkingBrake = v;      return this; }
        public Builder parkingBrakeOn(boolean v)    { parkingBrakeOn = v;    return this; }
        public Builder userBrakeBar(double v)       { userBrakeBar = v;      return this; }
        public Builder computerBraking(boolean v)   { computerBraking = v;   return this; }
        public Builder espDisabled(boolean v)       { espDisabled = v;       return this; }
        public Builder brakeFluidWarning(boolean v) { brakeFluidWarning = v; return this; }
        public Builder absWarning(boolean v)        { absWarning = v;        return this; }
        public Builder brakeWarning(boolean v)      { brakeWarning = v;      return this; }
        public Builder punctureWarning(boolean v)   { punctureWarning = v;   return this; }
        public Builder timestampMillis(long v)      { timestampMillis = v;   return this; }
        public BrakeState build()                   { return new BrakeState(this); }
    }

    // -------------------------------------------------------------------------
    // Parcelable
    // -------------------------------------------------------------------------

    private BrakeState(Parcel in) {
        pedalPressed      = in.readByte() != 0;
        fcanBrakePressed  = in.readByte() != 0;
        parkingBrake      = in.readByte() != 0;
        parkingBrakeOn    = in.readByte() != 0;
        userBrakeBar      = in.readDouble();
        computerBraking   = in.readByte() != 0;
        espDisabled       = in.readByte() != 0;
        brakeFluidWarning = in.readByte() != 0;
        absWarning        = in.readByte() != 0;
        brakeWarning      = in.readByte() != 0;
        punctureWarning   = in.readByte() != 0;
        timestampMillis   = in.readLong();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeByte((byte) (pedalPressed ? 1 : 0));
        dest.writeByte((byte) (fcanBrakePressed ? 1 : 0));
        dest.writeByte((byte) (parkingBrake ? 1 : 0));
        dest.writeByte((byte) (parkingBrakeOn ? 1 : 0));
        dest.writeDouble(userBrakeBar);
        dest.writeByte((byte) (computerBraking ? 1 : 0));
        dest.writeByte((byte) (espDisabled ? 1 : 0));
        dest.writeByte((byte) (brakeFluidWarning ? 1 : 0));
        dest.writeByte((byte) (absWarning ? 1 : 0));
        dest.writeByte((byte) (brakeWarning ? 1 : 0));
        dest.writeByte((byte) (punctureWarning ? 1 : 0));
        dest.writeLong(timestampMillis);
    }

    @Override
    public int describeContents() { return 0; }

    public static final Creator<BrakeState> CREATOR = new Creator<BrakeState>() {
        @Override public BrakeState createFromParcel(Parcel in) { return new BrakeState(in); }
        @Override public BrakeState[] newArray(int size)        { return new BrakeState[size]; }
    };
}
