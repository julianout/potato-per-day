package fr.patateparjour;

import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

final class ChallengeData extends SavedData {
    // Keep an unreadable entry intact across saves, even if the player never joins again.
    private static final Codec<Either<Challenge, Dynamic<?>>> PLAYER = Codec.either(Challenge.CODEC, Codec.PASSTHROUGH);
    private static final Codec<ChallengeData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(Codec.STRING, PLAYER).fieldOf("players").forGetter(data -> data.players),
            Codec.unboundedMap(Codec.STRING, Codec.PASSTHROUGH)
                    .optionalFieldOf("recovery", Map.of()).forGetter(data -> data.recovery)
    ).apply(instance, ChallengeData::new));
    private static final SavedDataType<ChallengeData> TYPE = new SavedDataType<>(
            PatateParJour.id("challenges"), () -> new ChallengeData(Map.of(), Map.of()), CODEC, null);

    private final Map<String, Either<Challenge, Dynamic<?>>> players;
    private final Map<String, Dynamic<?>> recovery;

    private ChallengeData(Map<String, Either<Challenge, Dynamic<?>>> players, Map<String, Dynamic<?>> recovery) {
        this.players = new HashMap<>(players);
        this.recovery = new HashMap<>(recovery);
    }

    static ChallengeData get(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    Challenge find(String playerId) {
        var entry = players.get(playerId);
        return entry == null ? null : entry.left().orElse(null);
    }

    boolean put(String playerId, Challenge challenge) {
        var previous = players.put(playerId, Either.left(challenge));
        setDirty();
        if (previous == null || previous.right().isEmpty()) return false;

        String key = playerId;
        for (int copy = 2; recovery.containsKey(key); copy++) {
            key = playerId + "-" + copy;
        }
        recovery.put(key, previous.right().orElseThrow());
        LogUtils.getLogger().warn("Unreadable challenge for {} preserved under recovery/{}", playerId, key);
        return true;
    }
}
