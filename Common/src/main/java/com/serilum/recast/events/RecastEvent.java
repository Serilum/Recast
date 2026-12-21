package com.serilum.recast.events;

import com.natamus.collective.functions.BlockPosFunctions;
import com.serilum.recast.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;

public class RecastEvent {
	private static final HashMap<Player, Vec3> recasting = new HashMap<Player, Vec3>();
	private static final HashMap<Player, Integer> recastingAtTick = new HashMap<>();
	private static final HashMap<FishingHook, Vec3> lastcastlocation = new HashMap<FishingHook, Vec3>();

	public static void onPlayerTick(ServerLevel serverLevel, ServerPlayer player) {
		if (!recasting.containsKey(player)) {
			return;
		}

		if (player.tickCount < recastingAtTick.get(player)) {
			return;
		}

		Vec3 castLocation = recasting.remove(player);
		recastingAtTick.remove(player);

		if (player.fishing != null) {
			return;
		}

		InteractionHand rodHand = Util.getFishingRodHand(player);
		if (rodHand == null) {
			return;
		}

		player.getItemInHand(rodHand).use(serverLevel, player, rodHand);

		FishingHook fishingHook = player.fishing;
		if (fishingHook == null) {
			return;
		}

		fishingHook.teleportTo(castLocation.x, castLocation.y, castLocation.z);
		lastcastlocation.put(fishingHook, castLocation);
	}

	public static void onFishingCatch(List<ItemStack> loot, FishingHook fbe) {
		if (loot.isEmpty()) {
			return;
		}

		Player player = fbe.getPlayerOwner();
		Level level = player.level();
		if (level.isClientSide()) {
			return;
		}

		Vec3 fbvec = fbe.position();
		if (lastcastlocation.containsKey(fbe)) {
			Vec3 lastvec = lastcastlocation.get(fbe);
			if (BlockPosFunctions.withinDistance(BlockPos.containing(fbvec.x, fbvec.y, fbvec.z), BlockPos.containing(lastvec.x, lastvec.y, lastvec.z), 5)) {
				fbvec = lastvec;
			}
		}

		recasting.put(player, fbvec);
		recastingAtTick.put(player, player.tickCount + 20);
		lastcastlocation.remove(fbe);
	}
}
