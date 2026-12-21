package com.serilum.recast.util;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FishingRodItem;

public class Util {
	public static InteractionHand getFishingRodHand(Player player) {
		if (player.getMainHandItem().getItem() instanceof FishingRodItem) {
			return InteractionHand.MAIN_HAND;
		}

		if (player.getOffhandItem().getItem() instanceof FishingRodItem) {
			return InteractionHand.OFF_HAND;
		}

		return null;
	}
}
