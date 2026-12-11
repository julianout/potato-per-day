package fr.patateparjour;

import fr.patateparjour.ChallengePackets.Mode;
import fr.patateparjour.ChallengePackets.Notice;
import fr.patateparjour.ChallengePackets.Request;
import fr.patateparjour.ChallengePackets.Row;
import fr.patateparjour.ChallengePackets.Snapshot;
import fr.patateparjour.ChallengePackets.State;
import fr.patateparjour.ChallengePackets.Status;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

final class ChallengeService {
    private static final long TICKS_PER_DAY = 24_000L;

    private ChallengeService() {}

    static void open(ServerPlayer player, BlockPos pos) {
        ChallengeData data = ChallengeData.get(player.level().getServer());
        Challenge challenge = find(player, data);
        advance(player, data, challenge, worldDay(player.level().getServer()));
        GlobalPos depot = pos == null ? null : GlobalPos.of(player.level().dimension(), pos);
        send(player, challenge, Mode.OPEN, Notice.NONE, Optional.ofNullable(depot), 0);
    }

    static void tick(MinecraftServer server) {
        if (server.getTickCount() % 10 != 0 || server.getPlayerList().getPlayers().isEmpty()) {
            return;
        }
        ChallengeData data = ChallengeData.get(server);
        long worldDay = worldDay(server);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            Challenge challenge = data.find(player.getUUID().toString());
            if (challenge != null && advance(player, data, challenge, worldDay)) {
                Mode mode = challenge.phase() == Challenge.Phase.FAILED ? Mode.FAILURE : Mode.UPDATE;
                send(player, challenge, mode, Notice.NONE, Optional.empty(), 0);
            }
        }
    }

    static void login(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        ChallengeData data = ChallengeData.get(server);
        String playerId = player.getUUID().toString();
        Challenge challenge = data.find(playerId);
        if (challenge == null) {
            challenge = new Challenge();
            if (data.put(playerId, challenge)) {
                player.sendSystemMessage(PatateParJour.message("notice.recovered").withStyle(ChatFormatting.YELLOW));
            }
        }
        if (!challenge.starterDepotGiven()) {
            InventoryAccess.give(player.getInventory(),
                    new ItemStack(BuiltInRegistries.ITEM.getValue(PatateParJour.DEPOT_ITEM)));
            challenge.markStarterDepotGiven();
            data.setDirty();
            welcome(player, challenge.phase() == Challenge.Phase.READY);
        }
        if (challenge.phase() == Challenge.Phase.READY) {
            return;
        }
        if (!advance(player, data, challenge, worldDay(server)) && challenge.phase() == Challenge.Phase.FAILED) {
            notifyFailure(player, challenge);
        }
        Mode mode = challenge.phase() == Challenge.Phase.FAILED ? Mode.FAILURE : Mode.UPDATE;
        send(player, challenge, mode, Notice.NONE, Optional.empty(), 0);
    }

    private static void welcome(ServerPlayer player, boolean newChallenge) {
        player.sendSystemMessage(PatateParJour.message("title").withStyle(ChatFormatting.GOLD)
                .append(Component.literal(" — ").withStyle(ChatFormatting.WHITE))
                .append(PatateParJour.message(newChallenge ? "welcome.depot" : "welcome.extra_depot")
                        .withStyle(ChatFormatting.WHITE)));
        player.sendSystemMessage(PatateParJour.message("welcome.rules").append(" ")
                .append(PatateParJour.message("welcome.journal").withStyle(style -> style
                        .withColor(ChatFormatting.YELLOW)
                        .withUnderlined(true)
                        .withClickEvent(new ClickEvent.RunCommand("/patates"))
                        .withHoverEvent(new HoverEvent.ShowText(PatateParJour.message("welcome.journal_tooltip"))))));
    }

    static void handle(ServerPlayer player, Request request) {
        MinecraftServer server = player.level().getServer();
        ChallengeData data = ChallengeData.get(server);
        Challenge challenge = find(player, data);
        long worldDay = worldDay(server);
        boolean advanced = advance(player, data, challenge, worldDay);
        Notice notice = Notice.NONE;
        int pageEnd = 0;
        if (request.action() == ChallengePackets.Action.PAGE) {
            pageEnd = request.pageEnd();
        } else if (request.day() == challenge.currentDay() && !advanced) {
            if (player.isSpectator() || !player.isAlive()) {
                notice = Notice.SPECTATOR;
            } else {
                switch (request.action()) {
                    case START -> {
                        if (challenge.phase() == Challenge.Phase.READY || challenge.phase() == Challenge.Phase.STOPPED) {
                            challenge.start(worldDay);
                            data.put(player.getUUID().toString(), challenge);
                        }
                    }
                    case CONTINUE -> {
                        if (challenge.phase() == Challenge.Phase.FAILED) {
                            challenge.resume(worldDay);
                            data.setDirty();
                        }
                    }
                    case STOP -> {
                        if (challenge.phase() == Challenge.Phase.FAILED) {
                            challenge.stop();
                            data.setDirty();
                        }
                    }
                    case DEPOSIT -> {
                        if (challenge.phase() == Challenge.Phase.ACTIVE) {
                            notice = deposit(player, data, challenge, request.depot().orElse(null));
                        }
                    }
                    case PAGE -> { }
                }
            }
        }
        Mode mode = advanced && challenge.phase() == Challenge.Phase.FAILED ? Mode.FAILURE : Mode.UPDATE;
        send(player, challenge, mode, notice, Optional.empty(), pageEnd);
    }

    private static Notice deposit(ServerPlayer player, ChallengeData data, Challenge challenge, GlobalPos depot) {
        if (depot == null || !depot.dimension().equals(player.level().dimension())
                || !player.isWithinBlockInteractionRange(depot.pos(), 0)
                || !player.level().hasChunkAt(depot.pos())
                || !player.level().getBlockState(depot.pos()).is(PatateParJour.DEPOT)) {
            return Notice.TOO_FAR;
        }
        int remaining = challenge.remaining().min(BigInteger.valueOf(Integer.MAX_VALUE)).intValueExact();
        if (remaining == 0) {
            return Notice.NONE;
        }
        Inventory inventory = player.getInventory();
        int transferred = 0;
        for (int slot = 0; slot < inventory.getContainerSize() && transferred < remaining; slot++) {
            if (inventory.getItem(slot).is(Items.POTATO)) {
                transferred += inventory.removeItem(slot, remaining - transferred).getCount();
            }
        }
        if (transferred == 0) {
            return Notice.NO_POTATOES;
        }
        challenge.deposit(transferred);
        data.setDirty();
        return Notice.NONE;
    }

    private static long worldDay(MinecraftServer server) {
        return Math.floorDiv(server.overworld().getOverworldClockTime(), TICKS_PER_DAY);
    }

    private static Challenge find(ServerPlayer player, ChallengeData data) {
        Challenge saved = data.find(player.getUUID().toString());
        return saved == null ? new Challenge() : saved;
    }

    private static boolean advance(ServerPlayer player, ChallengeData data, Challenge challenge, long worldDay) {
        if (!challenge.advance(worldDay)) {
            return false;
        }
        data.setDirty();
        if (challenge.phase() == Challenge.Phase.FAILED) {
            notifyFailure(player, challenge);
        }
        return true;
    }

    private static void notifyFailure(ServerPlayer player, Challenge challenge) {
        player.sendSystemMessage(PatateParJour.message("alert.failed", challenge.currentDay())
                .withStyle(ChatFormatting.RED));
    }

    private static void send(ServerPlayer player, Challenge challenge, Mode mode, Notice notice,
            Optional<GlobalPos> depot, int pageEnd) {
        int day = challenge.currentDay();
        int end = pageEnd <= 0 ? day : Math.clamp(pageEnd, Math.min(day, ChallengePackets.PAGE_SIZE), day);
        int first = (end - 1) / ChallengePackets.PAGE_SIZE * ChallengePackets.PAGE_SIZE + 1;
        List<Row> rows = new ArrayList<>(ChallengePackets.PAGE_SIZE);
        State state = switch (challenge.phase()) {
            case READY -> State.READY;
            case ACTIVE -> State.ACTIVE;
            case FAILED -> State.FAILED;
            case STOPPED -> State.STOPPED;
        };
        Row current = row(challenge, day);
        if (state != State.READY) {
            for (int index = first; index <= end; index++) {
                rows.add(index == day ? current : row(challenge, index));
            }
        }
        boolean metQuota = state == State.ACTIVE && challenge.remaining().signum() == 0;
        long dawnTick = state == State.ACTIVE ? challenge.deadline() * TICKS_PER_DAY : 0;
        LoaderEntrypoint.send(player, new Snapshot(mode, state, day, end, current.deposited(), current.quota(),
                dawnTick, metQuota, notice, depot, rows));
    }

    private static Row row(Challenge challenge, int day) {
        Challenge.Result result = challenge.result(day);
        String quota = day < 40 ? Challenge.quota(day).toString() : "2^" + (day - 1);
        return result == null
                ? new Row(day, formatCount(challenge.deposited()), quota, Status.TODAY)
                : new Row(day, formatCount(result.deposited()), quota, result.passed() ? Status.PASSED : Status.FAILED);
    }

    private static String formatCount(BigInteger count) {
        if (count.bitLength() <= 39) {
            return count.toString();
        }
        return count.bitCount() == 1 ? "2^" + (count.bitLength() - 1)
                : "~2^" + (count.bitLength() - 1);
    }
}
