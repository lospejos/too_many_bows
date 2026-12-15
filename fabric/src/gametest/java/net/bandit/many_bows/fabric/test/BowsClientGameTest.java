package net.bandit.many_bows.fabric.test;

import net.bandit.many_bows.ManyBowsMod;
import net.bandit.many_bows.item.ModBowItem;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/** Real client + integrated server: every mod item builds, every mod bow can be drawn and released without a crash. */
public class BowsClientGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        context.runOnClient(mc -> mc.options.getSoundSourceOptionInstance(net.minecraft.sounds.SoundSource.MASTER).set(0.0));
        List<Item> mine = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(ManyBowsMod.MOD_ID)) mine.add(item);
        }
        check(mine.size() > 40, "mod items registered: " + mine.size());
        check(mine.stream().anyMatch(i -> i instanceof ModBowItem), "no ModBowItem registered");

        try (var world = context.worldBuilder().create()) {
            var server = world.getServer();
            server.runCommand("gamemode survival @p");
            for (Item item : mine) {
                String id = BuiltInRegistries.ITEM.getKey(item).toString();
                check(!new ItemStack(item).isEmpty(), "empty stack for " + id);
                if (!(item instanceof ModBowItem)) continue;
                server.runCommand("clear @p");
                server.runOnServer(s -> {
                    var p = s.getPlayerList().getPlayers().getFirst();
                    p.getInventory().setItem(10, new ItemStack(Items.ARROW, 64));
                    p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
                });
                context.waitTicks(2);
                // 26.4: the client releases a draw by itself once its use key is up, so hold it.
                context.getInput().holdKey(o -> o.keyUse);
                server.runOnServer(s -> {
                    var p = s.getPlayerList().getPlayers().getFirst();
                    p.gameMode.useItem(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND);
                });
                context.waitTicks(25);
                server.runOnServer(s -> s.getPlayerList().getPlayers().getFirst().releaseUsingItem());
                context.getInput().releaseKey(o -> o.keyUse);
                context.waitTicks(3);
                check(server.computeOnServer(s -> s.isRunning()), "server died on " + id);
                server.runCommand("kill @e[type=!player]");
            }
        }
        exitAfterShutdown();
    }

    /** The Architectury dev runtime leaves non-daemon pools, so the JVM would hang on stop and Gradle would see a failure; reached only when every check passed. */
    private static void exitAfterShutdown() {
        Thread t = new Thread(() -> {
            try {
                Thread.sleep(10_000);
            } catch (InterruptedException ignored) {
            }
            Runtime.getRuntime().halt(0);
        }, "test-exit");
        t.setDaemon(true);
        t.start();
    }

    private static void check(boolean ok, String msg) {
        if (!ok) throw new AssertionError(msg);
    }
}
