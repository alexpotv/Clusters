package io.github.alexpotv.clusters.screens;

import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;

import io.github.alexpotv.clusterapi.legacy.ClusterPlugin;
import io.github.alexpotv.clusterapi.legacy.PluginContext;
import io.github.alexpotv.clusterapi.legacy.VehicleSnapshot;
import io.github.alexpotv.clusters.ClusterDisplayService;

/**
 * Built-in screen that hands the cluster canvas off to a third party.
 *
 * Hosts a bare SurfaceView sized to the canvas; its Surface is handed to whichever
 * app is currently registered via IClusterRenderService (see
 * ClusterDisplayService#attachRenderSurface / #detachRenderSurface). Selected the
 * same way as any other built-in screen — see ClusterDisplayService#buildScreen.
 */
public class ExternalRenderScreen implements ClusterPlugin {

    private final ClusterDisplayService mHost;

    public ExternalRenderScreen(ClusterDisplayService host) {
        mHost = host;
    }

    @Override
    public View onCreateView(PluginContext context) {
        SurfaceView surfaceView = new SurfaceView(context.getAndroidContext());
        surfaceView.getHolder().addCallback(new SurfaceHolder.Callback() {
            @Override
            public void surfaceCreated(SurfaceHolder holder) {
                // Real size arrives in surfaceChanged; nothing to hand off yet.
            }

            @Override
            public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
                mHost.attachRenderSurface(holder.getSurface(), width, height);
            }

            @Override
            public void surfaceDestroyed(SurfaceHolder holder) {
                mHost.detachRenderSurface();
            }
        });
        return surfaceView;
    }

    @Override public void onStart() {}

    @Override public void onVehicleSnapshotChanged(VehicleSnapshot snapshot) {}

    @Override public void onStop() {}
}
