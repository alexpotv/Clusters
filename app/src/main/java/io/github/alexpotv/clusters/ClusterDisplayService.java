package io.github.alexpotv.clusters;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.hardware.display.DisplayManager;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.view.Display;
import android.view.Gravity;
import android.view.Surface;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import io.github.alexpotv.clusters.screens.AdasScreen;
import io.github.alexpotv.clusters.screens.AudioScreen;
import io.github.alexpotv.clusters.screens.BrakeScreen;
import io.github.alexpotv.clusters.screens.CabinScreen;
import io.github.alexpotv.clusters.screens.CanDataScreen;
import io.github.alexpotv.clusters.screens.ClimateScreen;
import io.github.alexpotv.clusters.screens.DashboardScreen;
import io.github.alexpotv.clusters.screens.DrivetrainScreen;
import io.github.alexpotv.clusters.screens.ExternalRenderScreen;
import io.github.alexpotv.clusters.screens.FuelScreen;
import io.github.alexpotv.clusters.screens.LaneWatchScreen;
import io.github.alexpotv.clusters.screens.LightsScreen;
import io.github.alexpotv.clusters.screens.MaintenanceScreen;
import io.github.alexpotv.clusters.screens.MotionScreen;
import io.github.alexpotv.clusters.screens.PlaceholderScreen;
import io.github.alexpotv.clusters.screens.SteeringScreen;
import io.github.alexpotv.clusterapi.legacy.ClusterPlugin;
import io.github.alexpotv.clusterapi.legacy.PluginContext;
import io.github.alexpotv.clusterapi.legacy.VehicleSnapshot;
import io.github.alexpotv.clusterapi.ClusterApiContract;
import io.github.alexpotv.clusterapi.IAdasStateListener;
import io.github.alexpotv.clusterapi.IAudioStateListener;
import io.github.alexpotv.clusterapi.IBrakeStateListener;
import io.github.alexpotv.clusterapi.ICabinStateListener;
import io.github.alexpotv.clusterapi.IClusterDataService;
import io.github.alexpotv.clusterapi.IDrivetrainStateListener;
import io.github.alexpotv.clusterapi.IFuelStateListener;
import io.github.alexpotv.clusterapi.ILightsStateListener;
import io.github.alexpotv.clusterapi.IMaintenanceStateListener;
import io.github.alexpotv.clusterapi.IMotionStateListener;
import io.github.alexpotv.clusterapi.ISteeringStateListener;
import io.github.alexpotv.clusterapi.render.IClusterRenderer;
import io.github.alexpotv.clusterapi.render.IClusterRenderService;
import io.github.alexpotv.clusterapi.vehicle.AdasState;
import io.github.alexpotv.clusterapi.vehicle.AudioState;
import io.github.alexpotv.clusterapi.vehicle.BrakeState;
import io.github.alexpotv.clusterapi.vehicle.CabinState;
import io.github.alexpotv.clusterapi.vehicle.DrivetrainState;
import io.github.alexpotv.clusterapi.vehicle.FuelState;
import io.github.alexpotv.clusterapi.vehicle.LightsState;
import io.github.alexpotv.clusterapi.vehicle.MaintenanceState;
import io.github.alexpotv.clusterapi.vehicle.MotionState;
import io.github.alexpotv.clusterapi.vehicle.SteeringState;

public class ClusterDisplayService extends Service {

    static volatile String sStatus    = "not started";
    static volatile String sMuxStatus = "not attempted";

    /** APK path of the currently-active screen (always the host APK now that plugins are gone). */
    static volatile String sActiveApkPath = null;
    /** Settings namespace for the currently-active screen ("builtin.N"). */
    static volatile String sActiveNamespace = null;

    // Pixel offsets within the 800×480 HDMI output that map to the visible cluster area.
    static final int CANVAS_X1 = 50;
    static final int CANVAS_Y1 = 25;
    static final int CANVAS_X2 = 535;
    static final int CANVAS_Y2 = 215;

    private static final String EXT_PKG        = "com.mitsubishielectric.ada.appservice.externaldisplay";
    private static final String EXT_CLS        = EXT_PKG + ".ExternalDisplayApService";
    private static final String EXT_DESCRIPTOR = EXT_PKG + ".IExternalDisplayApService";
    private static final int    TX_LVDS        = 9;
    private static final int    CONTENT_AUDIO  = 64;

    private static final String VID_DESCRIPTOR = "com.mitsubishielectric.ada.appservice.videomanager.IVideoManagerApService";
    private static final int    TX_SHOW_AUTO   = 1;
    private static final int    TX_HIDE_AUTO   = 2;
    private static final int    TX_OPEN_PATH   = 6;
    private static final int    TX_CLOSE_PATH  = 7;
    private static final int    VIDEO_TYPE_LWC = 1;

    static ClusterDisplayService sInstance;

    private TextView mDebugOverlay;

    private FrameLayout      mOverlay;
    private FrameLayout      mContentContainer;
    private Context          mClusterContext;
    private WindowManager    mWindowManager;
    private IBinder          mExtBinder;
    private IBinder          mVidBinder;
    private ClusterPlugin    mActiveScreen;
    private VehicleDataSource mDataSource;
    private ClimateDataSource mClimateSource;
    private EcoTripDataSource mEcoTripSource;
    private int              mCanvasW;
    private int              mCanvasH;

    // Lane Watch override state
    private boolean mLaneWatchActive  = false;
    private int     mPreLaneWatchMode = 1;

    // -------------------------------------------------------------------------
    // cluster-api: real-time data exposed to third-party plugins
    //
    // One RemoteCallbackList + "last value" field + publish method per logical
    // group, all wired the same way. Add a new group by following this exact
    // shape, not by changing an existing one.
    // -------------------------------------------------------------------------
    private final RemoteCallbackList<IMotionStateListener>      mMotionListeners      = new RemoteCallbackList<>();
    private final RemoteCallbackList<IDrivetrainStateListener>  mDrivetrainListeners  = new RemoteCallbackList<>();
    private final RemoteCallbackList<IBrakeStateListener>       mBrakeListeners       = new RemoteCallbackList<>();
    private final RemoteCallbackList<ISteeringStateListener>    mSteeringListeners    = new RemoteCallbackList<>();
    private final RemoteCallbackList<ILightsStateListener>      mLightsListeners      = new RemoteCallbackList<>();
    private final RemoteCallbackList<ICabinStateListener>       mCabinListeners       = new RemoteCallbackList<>();
    private final RemoteCallbackList<IFuelStateListener>        mFuelListeners        = new RemoteCallbackList<>();
    private final RemoteCallbackList<IAudioStateListener>       mAudioListeners       = new RemoteCallbackList<>();
    private final RemoteCallbackList<IAdasStateListener>        mAdasListeners        = new RemoteCallbackList<>();
    private final RemoteCallbackList<IMaintenanceStateListener> mMaintenanceListeners = new RemoteCallbackList<>();

    private volatile MotionState      mLastMotionState;
    private volatile DrivetrainState  mLastDrivetrainState;
    private volatile BrakeState       mLastBrakeState;
    private volatile SteeringState    mLastSteeringState;
    private volatile LightsState      mLastLightsState;
    private volatile CabinState       mLastCabinState;
    private volatile FuelState        mLastFuelState;
    private volatile AudioState       mLastAudioState;
    private volatile AdasState        mLastAdasState;
    private volatile MaintenanceState mLastMaintenanceState;

    private final IClusterDataService.Stub mDataServiceBinder = new IClusterDataService.Stub() {
        @Override public void registerMotionStateListener(IMotionStateListener listener) {
            if (listener == null) return;
            mMotionListeners.register(listener);
            MotionState current = mLastMotionState;
            if (current != null) {
                try { listener.onMotionStateChanged(current); } catch (RemoteException ignored) {}
            }
        }
        @Override public void unregisterMotionStateListener(IMotionStateListener listener) {
            if (listener != null) mMotionListeners.unregister(listener);
        }

        @Override public void registerDrivetrainStateListener(IDrivetrainStateListener listener) {
            if (listener == null) return;
            mDrivetrainListeners.register(listener);
            DrivetrainState current = mLastDrivetrainState;
            if (current != null) {
                try { listener.onDrivetrainStateChanged(current); } catch (RemoteException ignored) {}
            }
        }
        @Override public void unregisterDrivetrainStateListener(IDrivetrainStateListener listener) {
            if (listener != null) mDrivetrainListeners.unregister(listener);
        }

        @Override public void registerBrakeStateListener(IBrakeStateListener listener) {
            if (listener == null) return;
            mBrakeListeners.register(listener);
            BrakeState current = mLastBrakeState;
            if (current != null) {
                try { listener.onBrakeStateChanged(current); } catch (RemoteException ignored) {}
            }
        }
        @Override public void unregisterBrakeStateListener(IBrakeStateListener listener) {
            if (listener != null) mBrakeListeners.unregister(listener);
        }

        @Override public void registerSteeringStateListener(ISteeringStateListener listener) {
            if (listener == null) return;
            mSteeringListeners.register(listener);
            SteeringState current = mLastSteeringState;
            if (current != null) {
                try { listener.onSteeringStateChanged(current); } catch (RemoteException ignored) {}
            }
        }
        @Override public void unregisterSteeringStateListener(ISteeringStateListener listener) {
            if (listener != null) mSteeringListeners.unregister(listener);
        }

        @Override public void registerLightsStateListener(ILightsStateListener listener) {
            if (listener == null) return;
            mLightsListeners.register(listener);
            LightsState current = mLastLightsState;
            if (current != null) {
                try { listener.onLightsStateChanged(current); } catch (RemoteException ignored) {}
            }
        }
        @Override public void unregisterLightsStateListener(ILightsStateListener listener) {
            if (listener != null) mLightsListeners.unregister(listener);
        }

        @Override public void registerCabinStateListener(ICabinStateListener listener) {
            if (listener == null) return;
            mCabinListeners.register(listener);
            CabinState current = mLastCabinState;
            if (current != null) {
                try { listener.onCabinStateChanged(current); } catch (RemoteException ignored) {}
            }
        }
        @Override public void unregisterCabinStateListener(ICabinStateListener listener) {
            if (listener != null) mCabinListeners.unregister(listener);
        }

        @Override
        public void registerFuelStateListener(IFuelStateListener listener) {
            if (listener == null) return;
            mFuelListeners.register(listener);
            FuelState current = mLastFuelState;
            if (current != null) {
                try { listener.onFuelStateChanged(current); } catch (RemoteException ignored) {}
            }
        }
        @Override
        public void unregisterFuelStateListener(IFuelStateListener listener) {
            if (listener != null) mFuelListeners.unregister(listener);
        }

        @Override public void registerAudioStateListener(IAudioStateListener listener) {
            if (listener == null) return;
            mAudioListeners.register(listener);
            AudioState current = mLastAudioState;
            if (current != null) {
                try { listener.onAudioStateChanged(current); } catch (RemoteException ignored) {}
            }
        }
        @Override public void unregisterAudioStateListener(IAudioStateListener listener) {
            if (listener != null) mAudioListeners.unregister(listener);
        }

        @Override public void registerAdasStateListener(IAdasStateListener listener) {
            if (listener == null) return;
            mAdasListeners.register(listener);
            AdasState current = mLastAdasState;
            if (current != null) {
                try { listener.onAdasStateChanged(current); } catch (RemoteException ignored) {}
            }
        }
        @Override public void unregisterAdasStateListener(IAdasStateListener listener) {
            if (listener != null) mAdasListeners.unregister(listener);
        }

        @Override public void registerMaintenanceStateListener(IMaintenanceStateListener listener) {
            if (listener == null) return;
            mMaintenanceListeners.register(listener);
            MaintenanceState current = mLastMaintenanceState;
            if (current != null) {
                try { listener.onMaintenanceStateChanged(current); } catch (RemoteException ignored) {}
            }
        }
        @Override public void unregisterMaintenanceStateListener(IMaintenanceStateListener listener) {
            if (listener != null) mMaintenanceListeners.unregister(listener);
        }
    };

    // -------------------------------------------------------------------------
    // cluster-api: external rendering on the cluster canvas
    //
    // Only one renderer is ever attached. mExternalRenderer is the third party
    // currently registered (if any); mAttachedRenderSurface is set only while
    // ExternalRenderScreen (see buildScreen(), mode 15) is the active screen and
    // its SurfaceView has a live Surface. A renderer only receives onSurfaceReady/
    // onActivated once both are true.
    // -------------------------------------------------------------------------
    private final Object mRenderLock = new Object();
    private IClusterRenderer mExternalRenderer;
    private IBinder          mExternalRendererBinder;
    private Surface          mAttachedRenderSurface;
    private int              mAttachedRenderWidth;
    private int              mAttachedRenderHeight;

    private final IBinder.DeathRecipient mRendererDeathRecipient = () -> {
        synchronized (mRenderLock) {
            mExternalRenderer       = null;
            mExternalRendererBinder = null;
        }
    };

    private final IClusterRenderService.Stub mRenderServiceBinder = new IClusterRenderService.Stub() {
        @Override
        public void registerRenderer(IClusterRenderer renderer) {
            if (renderer == null) return;
            ClusterDisplayService.this.enforceCallingPermission(
                    ClusterApiContract.PERMISSION_RENDER_CLUSTER_DISPLAY,
                    "registerRenderer requires RENDER_CLUSTER_DISPLAY");
            setExternalRenderer(renderer);
        }

        @Override
        public void unregisterRenderer(IClusterRenderer renderer) {
            if (renderer == null) return;
            clearExternalRendererIfCurrent(renderer);
        }
    };

    private void setExternalRenderer(IClusterRenderer renderer) {
        IBinder newBinder = renderer.asBinder();
        IBinder previousBinder;
        IClusterRenderer previousRenderer;
        Surface surfaceToHandOff = null;
        int w = 0, h = 0;
        synchronized (mRenderLock) {
            previousRenderer = mExternalRenderer;
            previousBinder   = mExternalRendererBinder;
            mExternalRenderer       = renderer;
            mExternalRendererBinder = newBinder;
            try { newBinder.linkToDeath(mRendererDeathRecipient, 0); } catch (RemoteException ignored) {}
            if (mAttachedRenderSurface != null) {
                surfaceToHandOff = mAttachedRenderSurface;
                w = mAttachedRenderWidth;
                h = mAttachedRenderHeight;
            }
        }
        if (previousBinder != null && previousBinder != newBinder) {
            try { previousBinder.unlinkToDeath(mRendererDeathRecipient, 0); } catch (Exception ignored) {}
            deactivateRenderer(previousRenderer);
        }
        if (surfaceToHandOff != null) {
            try {
                renderer.onSurfaceReady(surfaceToHandOff, w, h);
                renderer.onActivated();
            } catch (RemoteException ignored) {}
        }
    }

    private void clearExternalRendererIfCurrent(IClusterRenderer renderer) {
        IClusterRenderer toDeactivate = null;
        synchronized (mRenderLock) {
            if (mExternalRenderer != null && mExternalRenderer.asBinder() == renderer.asBinder()) {
                toDeactivate = mExternalRenderer;
                if (mExternalRendererBinder != null) {
                    try { mExternalRendererBinder.unlinkToDeath(mRendererDeathRecipient, 0); } catch (Exception ignored) {}
                }
                mExternalRenderer       = null;
                mExternalRendererBinder = null;
            }
        }
        if (toDeactivate != null) deactivateRenderer(toDeactivate);
    }

    private void deactivateRenderer(IClusterRenderer renderer) {
        if (renderer == null) return;
        try {
            renderer.onDeactivated();
            renderer.onSurfaceDestroyed();
        } catch (RemoteException ignored) {}
    }

    /** Called by {@link ExternalRenderScreen} once its SurfaceView has a live Surface + size. */
    public void attachRenderSurface(Surface surface, int width, int height) {
        IClusterRenderer current;
        synchronized (mRenderLock) {
            mAttachedRenderSurface = surface;
            mAttachedRenderWidth   = width;
            mAttachedRenderHeight  = height;
            current = mExternalRenderer;
        }
        if (current != null) {
            try {
                current.onSurfaceReady(surface, width, height);
                current.onActivated();
            } catch (RemoteException ignored) {}
        }
    }

    /** Called by {@link ExternalRenderScreen} when its SurfaceView is torn down. */
    public void detachRenderSurface() {
        IClusterRenderer current;
        synchronized (mRenderLock) {
            mAttachedRenderSurface = null;
            current = mExternalRenderer;
        }
        if (current != null) {
            try {
                current.onDeactivated();
                current.onSurfaceDestroyed();
            } catch (RemoteException ignored) {}
        }
    }

    private void publishMotionState(VehicleSnapshot snapshot) {
        MotionState state = MotionState.builder()
                .speedKmh(snapshot.motion.speedKmh)
                .fcanSpeedKph(snapshot.motion.fcanSpeedKph)
                .displaySpeedKph(snapshot.motion.displaySpeedKph)
                .rpm(snapshot.motion.rpm)
                .pedalGas(snapshot.motion.pedalGas)
                .gasPressed(snapshot.motion.gasPressed)
                .wheelSpeedFl(snapshot.motion.wheelSpeedFl)
                .wheelSpeedFr(snapshot.motion.wheelSpeedFr)
                .wheelSpeedRl(snapshot.motion.wheelSpeedRl)
                .wheelSpeedRr(snapshot.motion.wheelSpeedRr)
                .latAccelMs2(snapshot.motion.latAccelMs2)
                .longAccelMs2(snapshot.motion.longAccelMs2)
                .build();
        mLastMotionState = state;
        int n = mMotionListeners.beginBroadcast();
        for (int i = 0; i < n; i++) {
            try { mMotionListeners.getBroadcastItem(i).onMotionStateChanged(state); }
            catch (RemoteException ignored) {}
        }
        mMotionListeners.finishBroadcast();
    }

    private void publishDrivetrainState(VehicleSnapshot snapshot) {
        DrivetrainState state = DrivetrainState.builder()
                .shiftPosition(snapshot.drivetrain.shiftPosition)
                .gear(snapshot.drivetrain.gear)
                .gearShifter(snapshot.drivetrain.gearShifter)
                .reverseLight(snapshot.drivetrain.reverseLight)
                .build();
        mLastDrivetrainState = state;
        int n = mDrivetrainListeners.beginBroadcast();
        for (int i = 0; i < n; i++) {
            try { mDrivetrainListeners.getBroadcastItem(i).onDrivetrainStateChanged(state); }
            catch (RemoteException ignored) {}
        }
        mDrivetrainListeners.finishBroadcast();
    }

    private void publishBrakeState(VehicleSnapshot snapshot) {
        BrakeState state = BrakeState.builder()
                .pedalPressed(snapshot.brakes.pedalPressed)
                .fcanBrakePressed(snapshot.brakes.fcanBrakePressed)
                .parkingBrake(snapshot.brakes.parkingBrake)
                .parkingBrakeOn(snapshot.brakes.parkingBrakeOn)
                .userBrakeBar(snapshot.brakes.userBrakeBar)
                .computerBraking(snapshot.brakes.computerBraking)
                .espDisabled(snapshot.brakes.espDisabled)
                .brakeFluidWarning(snapshot.brakes.brakeFluidWarning)
                .absWarning(snapshot.brakes.absWarning)
                .brakeWarning(snapshot.brakes.brakeWarning)
                .punctureWarning(snapshot.brakes.punctureWarning)
                .build();
        mLastBrakeState = state;
        int n = mBrakeListeners.beginBroadcast();
        for (int i = 0; i < n; i++) {
            try { mBrakeListeners.getBroadcastItem(i).onBrakeStateChanged(state); }
            catch (RemoteException ignored) {}
        }
        mBrakeListeners.finishBroadcast();
    }

    private void publishSteeringState(VehicleSnapshot snapshot) {
        SteeringState state = SteeringState.builder()
                .angleDeg(snapshot.steering.angleDeg)
                .sensorOk(snapshot.steering.sensorOk)
                .build();
        mLastSteeringState = state;
        int n = mSteeringListeners.beginBroadcast();
        for (int i = 0; i < n; i++) {
            try { mSteeringListeners.getBroadcastItem(i).onSteeringStateChanged(state); }
            catch (RemoteException ignored) {}
        }
        mSteeringListeners.finishBroadcast();
    }

    private void publishLightsState(VehicleSnapshot snapshot) {
        LightsState state = LightsState.builder()
                .lightsOn(snapshot.lights.lightsOn)
                .turnLeft(snapshot.lights.turnLeft)
                .turnRight(snapshot.lights.turnRight)
                .leftBlinker(snapshot.lights.leftBlinker)
                .rightBlinker(snapshot.lights.rightBlinker)
                .headlightsOn(snapshot.lights.headlightsOn)
                .wipers(snapshot.lights.wipers)
                .mainOn(snapshot.lights.mainOn)
                .build();
        mLastLightsState = state;
        int n = mLightsListeners.beginBroadcast();
        for (int i = 0; i < n; i++) {
            try { mLightsListeners.getBroadcastItem(i).onLightsStateChanged(state); }
            catch (RemoteException ignored) {}
        }
        mLightsListeners.finishBroadcast();
    }

    private void publishCabinState(VehicleSnapshot snapshot) {
        CabinState state = CabinState.builder()
                .seatbeltDriver(snapshot.cabin.seatbeltDriver)
                .build();
        mLastCabinState = state;
        int n = mCabinListeners.beginBroadcast();
        for (int i = 0; i < n; i++) {
            try { mCabinListeners.getBroadcastItem(i).onCabinStateChanged(state); }
            catch (RemoteException ignored) {}
        }
        mCabinListeners.finishBroadcast();
    }

    private void publishFuelState(VehicleSnapshot snapshot) {
        FuelState state = FuelState.builder()
                .range(snapshot.fuel.range)
                .rangeInMiles(snapshot.fuel.rangeInMiles)
                .level(snapshot.fuel.level)
                .build();
        mLastFuelState = state;

        int n = mFuelListeners.beginBroadcast();
        for (int i = 0; i < n; i++) {
            try {
                mFuelListeners.getBroadcastItem(i).onFuelStateChanged(state);
            } catch (RemoteException ignored) {
                // RemoteCallbackList prunes dead listeners on its own.
            }
        }
        mFuelListeners.finishBroadcast();
    }

    private void publishAudioState(VehicleSnapshot snapshot) {
        AudioState state = AudioState.builder()
                .source(snapshot.audio.source)
                .volume(snapshot.audio.volume)
                .volumeMax(snapshot.audio.volumeMax)
                .mute(snapshot.audio.mute)
                .musicPlaying(snapshot.audio.musicPlaying)
                .build();
        mLastAudioState = state;
        int n = mAudioListeners.beginBroadcast();
        for (int i = 0; i < n; i++) {
            try { mAudioListeners.getBroadcastItem(i).onAudioStateChanged(state); }
            catch (RemoteException ignored) {}
        }
        mAudioListeners.finishBroadcast();
    }

    private void publishAdasState(VehicleSnapshot snapshot) {
        AdasState state = AdasState.builder()
                .lkasActive(snapshot.adas.lkasActive)
                .lkasFailed(snapshot.adas.lkasFailed)
                .lkasAdjMode(snapshot.adas.lkasAdjMode)
                .cmbsDistance(snapshot.adas.cmbsDistance)
                .lkasBuzzerStatus(snapshot.adas.lkasBuzzerStatus)
                .rdmStatus(snapshot.adas.rdmStatus)
                .build();
        mLastAdasState = state;
        int n = mAdasListeners.beginBroadcast();
        for (int i = 0; i < n; i++) {
            try { mAdasListeners.getBroadcastItem(i).onAdasStateChanged(state); }
            catch (RemoteException ignored) {}
        }
        mAdasListeners.finishBroadcast();
    }

    private void publishMaintenanceState(VehicleSnapshot snapshot) {
        MaintenanceState state = MaintenanceState.builder()
                .oilLife(snapshot.maintenance.oilLife)
                .maintData(snapshot.maintenance.maintData)
                .maintUnit(snapshot.maintenance.maintUnit)
                .build();
        mLastMaintenanceState = state;
        int n = mMaintenanceListeners.beginBroadcast();
        for (int i = 0; i < n; i++) {
            try { mMaintenanceListeners.getBroadcastItem(i).onMaintenanceStateChanged(state); }
            catch (RemoteException ignored) {}
        }
        mMaintenanceListeners.finishBroadcast();
    }

    private void publishClusterApiData(VehicleSnapshot snapshot) {
        publishMotionState(snapshot);
        publishDrivetrainState(snapshot);
        publishBrakeState(snapshot);
        publishSteeringState(snapshot);
        publishLightsState(snapshot);
        publishCabinState(snapshot);
        publishFuelState(snapshot);
        publishAudioState(snapshot);
        publishAdasState(snapshot);
        publishMaintenanceState(snapshot);
    }

    private final VehicleDataSource.Listener mDataListener = new VehicleDataSource.Listener() {
        @Override public void onVehicleSnapshotChanged(VehicleSnapshot snapshot) {
            handleLaneWatchOverride(snapshot);
            updateDebugOverlay(snapshot);
            publishClusterApiData(snapshot);
            if (mActiveScreen != null) mActiveScreen.onVehicleSnapshotChanged(snapshot);
        }
    };

    private final ServiceConnection mExtConn = new ServiceConnection() {
        @Override public void onServiceConnected(ComponentName n, IBinder b) {
            mExtBinder = b;
            sMuxStatus = "bound — calling notifyLvdsInterrupt(" + CONTENT_AUDIO + ")";
            callNotifyLvdsInterrupt(CONTENT_AUDIO);
        }
        @Override public void onServiceDisconnected(ComponentName n) {
            mExtBinder = null;
            sMuxStatus = "ext service disconnected";
        }
    };

    private final ServiceConnection mVidConn = new ServiceConnection() {
        @Override public void onServiceConnected(ComponentName n, IBinder b) {
            mVidBinder = b;
            sMuxStatus += " | vid:bound";
        }
        @Override public void onServiceDisconnected(ComponentName n) { mVidBinder = null; }
    };

    // -------------------------------------------------------------------------
    // Service lifecycle
    // -------------------------------------------------------------------------

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (mOverlay != null) return START_STICKY;

        DisplayManager dm = (DisplayManager) getSystemService(Context.DISPLAY_SERVICE);
        Display[] displays = dm.getDisplays();

        if (displays.length < 2) {
            sStatus = "FAIL: only " + displays.length + " display(s) found";
            stopSelf();
            return START_NOT_STICKY;
        }

        Display clusterDisplay = displays[displays.length - 1];
        Point clusterSize = new Point();
        clusterDisplay.getSize(clusterSize);

        mClusterContext = createDisplayContext(clusterDisplay);
        mWindowManager = (WindowManager) mClusterContext.getSystemService(Context.WINDOW_SERVICE);

        mCanvasW = CANVAS_X2 - CANVAS_X1;
        mCanvasH = CANVAS_Y2 - CANVAS_Y1;

        mOverlay = new FrameLayout(mClusterContext);
        mOverlay.setBackgroundColor(0xFF000000);

        mContentContainer = new FrameLayout(mClusterContext);
        FrameLayout.LayoutParams containerLp = new FrameLayout.LayoutParams(mCanvasW, mCanvasH);
        containerLp.gravity    = Gravity.TOP | Gravity.LEFT;
        containerLp.leftMargin = CANVAS_X1;
        containerLp.topMargin  = CANVAS_Y1;
        mOverlay.addView(mContentContainer, containerLp);

        FrameLayout.LayoutParams markerLp = new FrameLayout.LayoutParams(mCanvasW, mCanvasH);
        markerLp.gravity    = Gravity.TOP | Gravity.LEFT;
        markerLp.leftMargin = CANVAS_X1;
        markerLp.topMargin  = CANVAS_Y1;
        mOverlay.addView(new CornerMarkersView(mClusterContext), markerLp);

        mDebugOverlay = new TextView(mClusterContext);
        mDebugOverlay.setTextColor(0xFFFF0000);
        mDebugOverlay.setTextSize(9);
        mDebugOverlay.setBackgroundColor(0xAA000000);
        mDebugOverlay.setPadding(dp(4), dp(4), dp(4), dp(4));
        FrameLayout.LayoutParams debugLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.LEFT);
        debugLp.leftMargin = CANVAS_X1 + dp(4);
        debugLp.topMargin = CANVAS_Y1 + dp(4);
        mOverlay.addView(mDebugOverlay, debugLp);

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_SYSTEM_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.LEFT;

        try {
            mWindowManager.addView(mOverlay, params);
            sStatus = "OK — display " + clusterDisplay.getDisplayId()
                    + " (" + clusterDisplay.getName() + ")"
                    + " " + clusterSize.x + "x" + clusterSize.y
                    + "  canvas=(" + CANVAS_X1 + "," + CANVAS_Y1
                    + ")-(" + CANVAS_X2 + "," + CANVAS_Y2 + ")";
        } catch (Exception e) {
            sStatus = "FAIL addView: " + e;
            mOverlay = null;
            stopSelf();
            return START_NOT_STICKY;
        }

        sInstance = this;

        mDataSource = new VehicleDataSource();
        mDataSource.addListener(mDataListener);
        mDataSource.start(this);

        mClimateSource = new ClimateDataSource();
        mClimateSource.start(this);

        mEcoTripSource = new EcoTripDataSource();
        mEcoTripSource.start(this);

        sMuxStatus = "binding…";
        Intent extIntent = new Intent();
        extIntent.setComponent(new ComponentName(EXT_PKG, EXT_CLS));
        if (!bindService(extIntent, mExtConn, Context.BIND_AUTO_CREATE)) {
            sMuxStatus = "FAIL: bindService returned false";
        }

        Intent vidIntent = new Intent(VID_DESCRIPTOR);
        if (!bindService(vidIntent, mVidConn, Context.BIND_AUTO_CREATE)) {
            sMuxStatus += " | vid bind FAIL";
        }

        // Restore the last active built-in screen.
        applyMode(AppSettings.getInstance(this).getActiveMode());
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (mActiveScreen != null) { mActiveScreen.onStop(); mActiveScreen = null; }
        if (mDataSource    != null) { mDataSource.stop();    mDataSource    = null; }
        if (mClimateSource != null) { mClimateSource.stop(); mClimateSource = null; }
        if (mEcoTripSource != null) { mEcoTripSource.stop(); mEcoTripSource = null; }
        sInstance = null;
        if (mExtBinder != null) {
            try { unbindService(mExtConn); } catch (Exception ignored) {}
            mExtBinder = null;
        }
        if (mVidBinder != null) {
            try { unbindService(mVidConn); } catch (Exception ignored) {}
            mVidBinder = null;
        }
        if (mOverlay != null && mWindowManager != null) {
            mWindowManager.removeView(mOverlay);
            mOverlay = null;
        }
        mMotionListeners.kill();
        mDrivetrainListeners.kill();
        mBrakeListeners.kill();
        mSteeringListeners.kill();
        mLightsListeners.kill();
        mCabinListeners.kill();
        mFuelListeners.kill();
        mAudioListeners.kill();
        mAdasListeners.kill();
        mMaintenanceListeners.kill();
        synchronized (mRenderLock) {
            if (mExternalRenderer != null) {
                deactivateRenderer(mExternalRenderer);
                if (mExternalRendererBinder != null) {
                    try { mExternalRendererBinder.unlinkToDeath(mRendererDeathRecipient, 0); } catch (Exception ignored) {}
                }
                mExternalRenderer       = null;
                mExternalRendererBinder = null;
            }
            mAttachedRenderSurface = null;
        }
        sStatus    = "stopped";
        sMuxStatus = "stopped";
    }

    @Override
    public IBinder onBind(Intent intent) {
        if (intent == null) return null;
        String action = intent.getAction();
        if (ClusterApiContract.ACTION_BIND_CLUSTER_DATA_SERVICE.equals(action)) {
            return mDataServiceBinder;
        }
        if (ClusterApiContract.ACTION_BIND_CLUSTER_RENDER_SERVICE.equals(action)) {
            return mRenderServiceBinder;
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // Screen management — public entry points
    // -------------------------------------------------------------------------

    /** Switch to a built-in screen by mode number. */
    static void setMode(int mode) {
        if (sInstance != null) sInstance.applyMode(mode);
    }

    /** Returns the currently-active screen, or null if the service is not running. */
    static ClusterPlugin getActiveScreen() {
        return sInstance != null ? sInstance.mActiveScreen : null;
    }

    // -------------------------------------------------------------------------
    // Screen management — internal
    // -------------------------------------------------------------------------

    private void handleLaneWatchOverride(VehicleSnapshot snapshot) {
        boolean enabled   = AppSettings.getInstance(this).isLaneWatchEnabled();
        boolean blinkerOn = snapshot.lights.rightBlinker || snapshot.lights.turnRight;

        if (enabled && blinkerOn && !mLaneWatchActive) {
            mPreLaneWatchMode = AppSettings.getInstance(this).getActiveMode();
            mLaneWatchActive = true;
            callOpenVideoPath();
            try {
                swapScreen(new LaneWatchScreen(), hostApkPath(), "builtin.lanewatch");
            } catch (Throwable t) {
                android.util.Log.e("ClusterDisplayService", "LaneWatch swapScreen failed", t);
                mLaneWatchActive = false;
                callCloseVideoPath();
                sStatus = "LaneWatch error: " + t.getClass().getSimpleName() + ": " + t.getMessage();
            }
        } else if (mLaneWatchActive && (!blinkerOn || !enabled)) {
            mLaneWatchActive = false;
            restorePreLaneWatch();
            callCloseVideoPath();
        }
    }

    private void updateDebugOverlay(VehicleSnapshot snapshot) {
        if (mDebugOverlay == null) return;
        String camInfo = LaneWatchScreen.debugInfo != null ? LaneWatchScreen.debugInfo : "none";
        final String text =
                "LW:" + (mLaneWatchActive ? "ON" : "off")
                + " blink=" + (snapshot.lights.rightBlinker ? "R" : "-")
                + " turnR=" + (snapshot.lights.turnRight ? "R" : "-")
                + " cam=" + camInfo;
        mDebugOverlay.post(() -> mDebugOverlay.setText(text));
    }

    private void restorePreLaneWatch() {
        applyMode(mPreLaneWatchMode);
    }

    private void applyMode(int mode) {
        mLaneWatchActive = false;
        sActiveApkPath   = hostApkPath();
        sActiveNamespace = "builtin." + mode;
        AppSettings.getInstance(this).setActiveMode(mode);
        swapScreen(buildScreen(mode), sActiveApkPath, sActiveNamespace);
    }

    /**
     * Replace the active screen.
     *
     * @param plugin    The screen to show.
     * @param apkPath   Absolute path of the APK whose {@code assets/} the screen may read.
     *                  Pass {@link #hostApkPath()} for locally-compiled screens.
     * @param namespace Settings namespace for this screen ("builtin.N").
     */
    private void swapScreen(ClusterPlugin plugin, String apkPath, String namespace) {
        if (mActiveScreen != null) mActiveScreen.onStop();
        mActiveScreen = plugin;
        mDataSource.setRefreshRateMs(mActiveScreen.getRefreshRateMs());

        mContentContainer.removeAllViews();
        PluginContext pc = new PluginContext(mClusterContext, apkPath, namespace, mCanvasW, mCanvasH);
        mContentContainer.addView(
                mActiveScreen.onCreateView(pc),
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT));
        mActiveScreen.onStart();
    }

    /**
     * Maps mode numbers to built-in screen implementations.
     * Add a new {@code case} here to publish a new screen.
     */
    private ClusterPlugin buildScreen(int mode) {
        switch (mode) {
            // ── Sub-state diagnostic screens (one per VehicleSnapshot group) ──
            case 2:  return new MotionScreen();
            case 3:  return new DrivetrainScreen();
            case 4:  return new BrakeScreen();
            case 5:  return new SteeringScreen();
            case 6:  return new LightsScreen();
            case 7:  return new CabinScreen();
            case 8:  return new FuelScreen();
            case 9:  return new AudioScreen();
            case 10: return new AdasScreen();
            case 11: return new MaintenanceScreen();
            // ── Main display ──────────────────────────────────────────────────
            case 12: return new DashboardScreen();
            // ── Full live-CAN inspector ───────────────────────────────────────
            case 13: return new CanDataScreen();
            // ── HVAC / climate (VehicleCoordinationService) ───────────────────
            case 14: return new ClimateScreen();
            // ── Hands the canvas to a third-party IClusterRenderService renderer ──
            case 15: return new ExternalRenderScreen(this);
            default: return new PlaceholderScreen(mode);
        }
    }

    /** Absolute path of the host APK — used as the asset source for locally-compiled screens. */
    private String hostApkPath() {
        return getApplicationInfo().sourceDir;
    }

    // -------------------------------------------------------------------------
    // ExternalDisplay mux
    // -------------------------------------------------------------------------

    private void callOpenVideoPath() {
        if (mVidBinder == null) { android.util.Log.w("ClusterDisplayService", "openVideoPath: no binder"); return; }
        callVideoTx(TX_SHOW_AUTO, "showVideoAuto");
        callVideoTx(TX_OPEN_PATH, "openVideoPath");
    }

    private void callCloseVideoPath() {
        if (mVidBinder == null) return;
        callVideoTx(TX_CLOSE_PATH, "closeVideoPath");
        callVideoTx(TX_HIDE_AUTO,  "hideVideoAuto");
    }

    private void callVideoTx(int code, String name) {
        if (mVidBinder == null) return;
        Parcel data = Parcel.obtain(), reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(VID_DESCRIPTOR);
            data.writeInt(VIDEO_TYPE_LWC);
            mVidBinder.transact(code, data, reply, 0);
            reply.readException();
        } catch (Exception e) {
            android.util.Log.w("ClusterDisplayService", name + " failed: " + e);
        } finally {
            data.recycle();
            reply.recycle();
        }
    }

    private void callNotifyLvdsInterrupt(int contentId) {
        if (mExtBinder == null) { sMuxStatus = "FAIL: binder is null"; return; }
        Parcel data = Parcel.obtain(), reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(EXT_DESCRIPTOR);
            data.writeInt(contentId);
            mExtBinder.transact(TX_LVDS, data, reply, 0);
            reply.readException();
            sMuxStatus = "notifyLvdsInterrupt(" + contentId + ") = " + (reply.readInt() != 0);
        } catch (Exception e) {
            sMuxStatus = "FAIL: " + e;
        } finally {
            data.recycle();
            reply.recycle();
        }
    }

    private int dp(int dp) {
        return Math.round(dp * mClusterContext.getResources().getDisplayMetrics().density);
    }

    // -------------------------------------------------------------------------
    // Calibration aid — cyan corner brackets drawn over the content area
    // -------------------------------------------------------------------------

    private static class CornerMarkersView extends View {
        private static final int ARM_PX    = 24;
        private static final int STROKE_PX = 3;
        private final Paint mPaint = new Paint();

        CornerMarkersView(Context ctx) {
            super(ctx);
            mPaint.setColor(0xFF00FFFF);
            mPaint.setStrokeWidth(STROKE_PX);
            mPaint.setAntiAlias(false);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth()  - 1;
            int h = getHeight() - 1;
            int a = ARM_PX;
            canvas.drawLine(0,     0,     a,     0,     mPaint);
            canvas.drawLine(0,     0,     0,     a,     mPaint);
            canvas.drawLine(w - a, 0,     w,     0,     mPaint);
            canvas.drawLine(w,     0,     w,     a,     mPaint);
            canvas.drawLine(0,     h - a, 0,     h,     mPaint);
            canvas.drawLine(0,     h,     a,     h,     mPaint);
            canvas.drawLine(w,     h - a, w,     h,     mPaint);
            canvas.drawLine(w - a, h,     w,     h,     mPaint);
        }
    }
}
