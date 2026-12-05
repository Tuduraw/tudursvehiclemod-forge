package com.example.tudursvehiclemod.compat.mc.client.renderer.state;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/** Forge 1.20.1 stand-in for 1.21.9's CameraRenderState: a snapshot of the main camera. */
public final class CameraRenderState {
	public Vec3 pos = Vec3.ZERO;
	public boolean initialized;
	/** The camera's rotation in 1.21's convention (for camera-facing billboards: mulPose(orientation)). 1.20.1's Camera.rotation()
	 * faces the other way round (it maps +Z to the view direction; 1.21's maps -Z): turning it half way round Y gives 1.21's
	 * rotationYXZ(PI - yaw, -pitch, 0). */
	public Quaternionf orientation = new Quaternionf();

	public static CameraRenderState current() {
		CameraRenderState state = new CameraRenderState();
		Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
		if (camera != null) {
			state.pos = camera.getPosition();
			state.initialized = camera.isInitialized();
			state.orientation = new Quaternionf(camera.rotation()).rotateY((float) Math.PI);
		}
		return state;
	}
}
