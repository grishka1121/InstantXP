package ru.instantxp;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;

/** Забирает все сферы опыта рядом с игроком без ванильной задержки. */
public class InstantXp implements ModInitializer {
    /** На каком расстоянии (в блоках) собирать опыт. */
    private static final double RADIUS = 16.0;
    /** Максимум подборов за тик (20 тиков в секунду), чтобы игра не лагала. */
    private static final int PER_TICK = 100;

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                collect(player);
            }
        });
    }

    private static void collect(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }
        int left = PER_TICK;
        for (ExperienceOrb orb : player.level().getEntitiesOfClass(
                ExperienceOrb.class, player.getBoundingBox().inflate(RADIUS))) {
            // В одной сфере может быть склеено несколько: трогаем, пока не исчезнет.
            while (left > 0 && !orb.isRemoved()) {
                player.takeXpDelay = 0;
                orb.playerTouch(player); // обычный подбор, поэтому починка работает
                left--;
            }
            if (left <= 0) {
                break;
            }
        }
    }
}
