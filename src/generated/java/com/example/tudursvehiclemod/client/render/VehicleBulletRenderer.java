package com.example.tudursvehiclemod.client.render;

import com.example.tudursvehiclemod.entity.projectile.VehicleProjectileEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.example.tudursvehiclemod.compat.mc.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import com.example.tudursvehiclemod.compat.mc.client.renderer.state.CameraRenderState;

/** The plain round (no bullet model): vanilla's thrown-item sprite as before, plus a tracer's or a flare's glow (ProjectileGlowRenderer). */
public class VehicleBulletRenderer extends ThrownItemRenderer<VehicleProjectileEntity> {
	public VehicleBulletRenderer(EntityRendererProvider.Context ctx) {
		super(ctx);
	}

	// Forge 1.20.1: ThrownItemRenderer draws straight from the entity (no render states). The round is drawn moved by its launch
	// compensation, and its tracer / illumination glow drawn on top - what extractRenderState() and submit() do in 1.21.11.
	@Override
	public void render(VehicleProjectileEntity entity, float yaw, float partialTick, PoseStack matrices, MultiBufferSource buffers, int light) {
		Vec3 offset = ProjectileLaunchCompensation.offset(entity, partialTick);
		matrices.pushPose();
		matrices.translate(offset.x, offset.y, offset.z);
		super.render(entity, yaw, partialTick, matrices, buffers, light);
		ProjectileGlowRenderer.Glow glow = new ProjectileGlowRenderer.Glow();
		double x = Mth.lerp(partialTick, entity.xo, entity.getX()) + offset.x;
		double y = Mth.lerp(partialTick, entity.yo, entity.getY()) + offset.y;
		double z = Mth.lerp(partialTick, entity.zo, entity.getZ()) + offset.z;
		ProjectileGlowRenderer.extract(entity, glow, x, y, z, partialTick);
		ProjectileGlowRenderer.submit(glow, matrices, new SubmitNodeCollector(buffers), CameraRenderState.current());
		matrices.popPose();
	}

	@Override
	public boolean shouldRender(VehicleProjectileEntity entity, Frustum frustum, double x, double y, double z) {
		if (ProjectileGlowRenderer.alwaysRender(entity)) {
			return true;
		}
		return super.shouldRender(entity, frustum, x, y, z);
	}
}
