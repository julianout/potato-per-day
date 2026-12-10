package fr.patateparjour;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class ChallengePackets {
    public static final int PAGE_SIZE = 6;

    public enum Action { PAGE, START, DEPOSIT, CONTINUE, STOP }
    public enum Mode { OPEN, UPDATE, FAILURE }
    public enum State { READY, ACTIVE, FAILED, STOPPED }
    public enum Status { TODAY, PASSED, FAILED }
    public enum Notice { NONE, NO_POTATOES, TOO_FAR, SPECTATOR }

    private ChallengePackets() {}

    public record Request(Action action, int day, int pageEnd, Optional<GlobalPos> depot)
            implements CustomPacketPayload {
        static final Type<Request> TYPE = new Type<>(PatateParJour.id("request"));
        static final StreamCodec<RegistryFriendlyByteBuf, Request> CODEC =
                StreamCodec.ofMember(Request::encode, Request::decode);

        private static Request decode(RegistryFriendlyByteBuf buffer) {
            return new Request(buffer.readEnum(Action.class), buffer.readVarInt(), buffer.readVarInt(),
                    buffer.readOptional(GlobalPos.STREAM_CODEC));
        }

        private void encode(RegistryFriendlyByteBuf buffer) {
            buffer.writeEnum(action);
            buffer.writeVarInt(day);
            buffer.writeVarInt(pageEnd);
            buffer.writeOptional(depot, GlobalPos.STREAM_CODEC);
        }

        @Override
        public Type<Request> type() {
            return TYPE;
        }
    }

    public record Row(int day, String deposited, String quota, Status status) {}

    public record Snapshot(Mode mode, State state, int day, int pageEnd, String deposited, String quota,
            long dawnTick, boolean metQuota, Notice notice, Optional<GlobalPos> depot, List<Row> rows)
            implements CustomPacketPayload {
        public static final Type<Snapshot> TYPE = new Type<>(PatateParJour.id("snapshot"));
        static final StreamCodec<RegistryFriendlyByteBuf, Snapshot> CODEC =
                StreamCodec.ofMember(Snapshot::encode, Snapshot::decode);

        private static Snapshot decode(RegistryFriendlyByteBuf buffer) {
            Mode mode = buffer.readEnum(Mode.class);
            State state = buffer.readEnum(State.class);
            int day = buffer.readVarInt();
            int pageEnd = buffer.readVarInt();
            String deposited = buffer.readUtf(32);
            String quota = buffer.readUtf(32);
            long dawnTick = buffer.readVarLong();
            boolean metQuota = buffer.readBoolean();
            Notice notice = buffer.readEnum(Notice.class);
            Optional<GlobalPos> depot = buffer.readOptional(GlobalPos.STREAM_CODEC);
            int size = buffer.readVarInt();
            if (size < 0 || size > PAGE_SIZE) {
                throw new IllegalArgumentException("Invalid challenge page size: " + size);
            }
            List<Row> rows = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                rows.add(new Row(buffer.readVarInt(), buffer.readUtf(32), buffer.readUtf(32),
                        buffer.readEnum(Status.class)));
            }
            return new Snapshot(mode, state, day, pageEnd, deposited, quota, dawnTick, metQuota, notice,
                    depot, List.copyOf(rows));
        }

        private void encode(RegistryFriendlyByteBuf buffer) {
            buffer.writeEnum(mode);
            buffer.writeEnum(state);
            buffer.writeVarInt(day);
            buffer.writeVarInt(pageEnd);
            buffer.writeUtf(deposited, 32);
            buffer.writeUtf(quota, 32);
            buffer.writeVarLong(dawnTick);
            buffer.writeBoolean(metQuota);
            buffer.writeEnum(notice);
            buffer.writeOptional(depot, GlobalPos.STREAM_CODEC);
            buffer.writeVarInt(rows.size());
            for (Row row : rows) {
                buffer.writeVarInt(row.day());
                buffer.writeUtf(row.deposited(), 32);
                buffer.writeUtf(row.quota(), 32);
                buffer.writeEnum(row.status());
            }
        }

        @Override
        public Type<Snapshot> type() {
            return TYPE;
        }
    }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("2")
                .playToClient(Snapshot.TYPE, Snapshot.CODEC)
                .playToServer(Request.TYPE, Request.CODEC, (request, context) -> {
                    if (context.player() instanceof ServerPlayer player) {
                        ChallengeService.handle(player, request);
                    }
                });
    }
}
