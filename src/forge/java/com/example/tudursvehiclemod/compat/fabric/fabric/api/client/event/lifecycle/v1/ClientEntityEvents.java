package com.example.tudursvehiclemod.compat.fabric.fabric.api.client.event.lifecycle.v1;

import com.example.tudursvehiclemod.compat.fabric.fabric.api.event.Event;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;

/** Forge stand-in for Fabric API's ClientEntityEvents. ENTITY_LOAD is fired from forge.ForgeClientEvents (EntityJoinLevelEvent on a client level). */
public final class ClientEntityEvents {
	private ClientEntityEvents() {
	}

	@FunctionalInterface
	public interface Load {
		void onLoad(Entity entity, ClientLevel world);
	}

	public static final Event<Load> ENTITY_LOAD = new Event<>(l -> (e, w) -> l.forEach(x -> x.onLoad(e, w)));
}
