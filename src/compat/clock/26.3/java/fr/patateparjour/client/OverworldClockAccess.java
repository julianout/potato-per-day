package fr.patateparjour.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.clock.WorldClocks;

final class OverworldClockAccess {
    private OverworldClockAccess() {}

    static float rate(ClientLevel level) {
        var clock = level.registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD);
        return level.clockManager().getInstance(clock).rate();
    }
}
