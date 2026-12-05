package com.example.tudursvehiclemod.forge.mixin;

import com.example.tudursvehiclemod.entity.DamageScaling;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Forge 1.20.1 version of ScaledExplosionMixin: scales the block-breaking reach of this mod's explosions
 * (DamageScaling.blockScaleOf()).
 *
 * <p>1.21.11 splits the block part of an explosion into ServerExplosion.calculateExplodedPositions(); 1.20.1 does it at the
 * start of Explosion.explode(), whose first read of the radius is the per-ray strength of the block pass
 * (radius * (0.7 + random * 0.6)). Only that read is scaled - the later one (radius * 2, the reach for entities) is left as it
 * is, as in 1.21.11.
 */
@Mixin(Explosion.class)
public abstract class ScaledExplosionForgeMixin {

	@Shadow
	@Final
	private ExplosionDamageCalculator damageCalculator;

	@Shadow
	@Final
	private float radius;

	@Redirect(method = "explode", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/Explosion;radius:F", opcode = Opcodes.GETFIELD, ordinal = 0))
	private float tudursvehiclemod$scaleBlockRadius(Explosion explosion) {
		return this.radius * DamageScaling.blockScaleOf(this.damageCalculator);
	}

	/** 1.21.11 scales the entity damage in DamageScaling.Calculator.getEntityDamageAmount()/shouldDamageEntity(), which 1.20.1's calculator doesn't have: at 0 no damage (the push still happens), otherwise the damage times the blast scale. */
	@Redirect(method = "explode", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
	private boolean tudursvehiclemod$scaleEntityDamage(net.minecraft.world.entity.Entity entity, net.minecraft.world.damagesource.DamageSource source, float amount) {
		if (this.damageCalculator instanceof DamageScaling.Calculator calculator) {
			float scale = calculator.tudursvehiclemod$blastScale();
			if (scale <= 0f) {
				return false;
			}
			return entity.hurt(source, amount * scale);
		}
		return entity.hurt(source, amount);
	}
}
