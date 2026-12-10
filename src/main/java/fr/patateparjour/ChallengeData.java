package fr.patateparjour;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

final class ChallengeData extends SavedData {
    private static final Codec<ChallengeData> CODEC = Codec.unboundedMap(Codec.STRING, Challenge.CODEC)
            .fieldOf("players").codec().xmap(ChallengeData::new, data -> data.players);
    private static final SavedDataType<ChallengeData> TYPE = new SavedDataType<>(
            PatateParJour.id("challenges"), () -> new ChallengeData(Map.of()), CODEC, null);

    private final Map<String, Challenge> players;

    private ChallengeData(Map<String, Challenge> players) {
        this.players = new HashMap<>(players);
    }

    static ChallengeData get(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    Challenge find(String playerId) {
        return players.get(playerId);
    }

    void put(String playerId, Challenge challenge) {
        players.put(playerId, challenge);
        setDirty();
    }
}
