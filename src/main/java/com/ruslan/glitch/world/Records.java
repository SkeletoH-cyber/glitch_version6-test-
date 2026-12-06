package com.ruslan.glitch.world;

import com.ruslan.glitch.item.ModItems;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.JukeboxBlockEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;

/**
 * Пластинки с голосом создателя Глича. Когда пластинку вставляют в проигрыватель, реплики появляются над хотбаром
 * ровно в такт озвучке (метки времени в TapeData).
 */
public final class Records {
    private Records() {}

    private static Item[] items() {
        return new Item[]{ModItems.RECORD_1, ModItems.RECORD_2, ModItems.RECORD_3};
    }

    private static int indexOf(ItemStack stack) {
        Item[] it = items();
        for (int i = 0; i < it.length; i++) if (stack.isOf(it[i])) return i;
        return -1;
    }

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient || !(world instanceof ServerWorld sw)) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            if (!world.getBlockState(pos).isOf(Blocks.JUKEBOX)) return ActionResult.PASS;
            int idx = indexOf(player.getStackInHand(hand));
            if (idx < 0) return ActionResult.PASS;
            MinecraftServer server = sw.getServer();
            Dreams.later(server, 6, () -> start(sw, pos, idx));
            return ActionResult.PASS;
        });
    }

    private static boolean stillPlaying(ServerWorld w, BlockPos pos, int idx) {
        BlockEntity be = w.getBlockEntity(pos);
        return be instanceof JukeboxBlockEntity jb && jb.getStack().isOf(items()[idx]);
    }

    private static void show(ServerWorld w, BlockPos pos, String text, int seconds) {
        for (ServerPlayerEntity p : w.getPlayers()) {
            if (p.squaredDistanceTo(pos.toCenterPos()) < 48.0 * 48.0) Msg.bar(p, text, seconds);
        }
    }

    private static void start(ServerWorld w, BlockPos pos, int idx) {
        if (!stillPlaying(w, pos, idx)) return;
        MinecraftServer server = w.getServer();
        show(w, pos, "§8" + TapeData.TITLES[idx], 5);
        double[] times = TapeData.TIMES[idx];
        String[] lines = TapeData.LINES[idx];
        for (int i = 0; i < lines.length; i++) {
            final int fi = i;
            double next = i + 1 < lines.length ? times[i + 1] : times[i] + 6;
            int seconds = Math.max(3, (int) Math.ceil(next - times[i]));
            Dreams.later(server, (long) (times[i] * 20) + 6, () -> {
                if (stillPlaying(w, pos, idx)) show(w, pos, "§7[Recording] §f" + lines[fi], seconds);
            });
        }
    }
}
