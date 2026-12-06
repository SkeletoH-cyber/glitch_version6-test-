package com.ruslan.glitch.world;

import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BucketItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;

/** В мирах Глича блоки нельзя ломать и ставить НИКОМУ (даже в креативе). Сундуки и двери открываться могут. */
public final class Protection {
    private Protection() {}

    public static void register() {
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> !Dreams.isGlitchWorld(world));
        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) ->
                Dreams.isGlitchWorld(world) ? ActionResult.FAIL : ActionResult.PASS);
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (!Dreams.isGlitchWorld(world)) return ActionResult.PASS;
            Item item = player.getStackInHand(hand).getItem();
            if (item instanceof BlockItem || item instanceof BucketItem || item == Items.FLINT_AND_STEEL || item == Items.FIRE_CHARGE) {
                return ActionResult.FAIL;
            }
            return ActionResult.PASS;
        });
    }
}
