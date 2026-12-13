package fr.patateparjour;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

final class Challenge {
    enum Phase { READY, ACTIVE, FAILED, STOPPED }

    private static final Codec<Phase> PHASE_CODEC = Codec.STRING.comapFlatMap(name -> {
        for (Phase phase : Phase.values()) {
            if (phase.name().equals(name)) return DataResult.success(phase);
        }
        return DataResult.error(() -> "Unknown challenge phase");
    }, Phase::name);

    private static final Codec<BigInteger> COUNT_CODEC = Codec.STRING.comapFlatMap(value -> {
        try {
            BigInteger count = new BigInteger(value);
            if (count.signum() >= 0) return DataResult.success(count);
        } catch (NumberFormatException ignored) {
            // Return an error through the codec so only this player's entry needs recovery.
        }
        return DataResult.error(() -> "Invalid potato count");
    }, BigInteger::toString);

    record Result(BigInteger deposited, boolean passed) {
        static final Codec<Result> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                COUNT_CODEC.fieldOf("deposited").forGetter(Result::deposited),
                Codec.BOOL.fieldOf("passed").forGetter(Result::passed)
        ).apply(instance, Result::new));
    }

    static final Codec<Challenge> CODEC = RecordCodecBuilder.<Challenge>create(instance -> instance.group(
            PHASE_CODEC.fieldOf("phase").forGetter(challenge -> challenge.phase),
            Codec.LONG.fieldOf("deadline").forGetter(challenge -> challenge.deadline),
            COUNT_CODEC.fieldOf("deposited").forGetter(challenge -> challenge.deposited),
            Result.CODEC.listOf().fieldOf("history").forGetter(challenge -> challenge.history),
            Codec.BOOL.optionalFieldOf("starter_depot_given", false).forGetter(Challenge::starterDepotGiven)
    ).apply(instance, Challenge::new)).validate(Challenge::validate);

    private DataResult<Challenge> validate() {
        if (phase == Phase.READY && !history.isEmpty()) {
            return DataResult.error(() -> "Unstarted challenge has a history");
        }
        if ((phase == Phase.FAILED || phase == Phase.STOPPED) && (history.isEmpty() || history.getLast().passed())) {
            return DataResult.error(() -> "Missing failed day");
        }
        if (phase == Phase.ACTIVE ? remaining().signum() < 0 : deposited.signum() != 0) {
            return DataResult.error(() -> "Unexpected current deposit");
        }
        return DataResult.success(this);
    }

    private Phase phase;
    private long deadline;
    private BigInteger deposited;
    private final List<Result> history;
    private boolean starterDepotGiven;

    Challenge() {
        this(Phase.READY, 0, BigInteger.ZERO, List.of(), false);
    }

    private Challenge(Phase phase, long deadline, BigInteger deposited, List<Result> history, boolean starterDepotGiven) {
        this.phase = phase;
        this.deadline = deadline;
        this.deposited = deposited;
        this.history = new ArrayList<>(history);
        this.starterDepotGiven = starterDepotGiven;
    }

    Phase phase() {
        return phase;
    }

    BigInteger deposited() {
        return deposited;
    }

    long deadline() {
        return deadline;
    }

    boolean starterDepotGiven() {
        return starterDepotGiven;
    }

    void markStarterDepotGiven() {
        starterDepotGiven = true;
    }

    int currentDay() {
        return phase == Phase.FAILED || phase == Phase.STOPPED ? history.size() : history.size() + 1;
    }

    Result result(int day) {
        return day <= history.size() ? history.get(day - 1) : null;
    }

    static BigInteger quota(int day) {
        return BigInteger.ONE.shiftLeft(day - 1);
    }

    BigInteger remaining() {
        return quota(currentDay()).subtract(deposited);
    }

    void start(long worldDay) {
        history.clear();
        resume(worldDay);
    }

    boolean retry(long worldDay) {
        if (phase != Phase.FAILED) {
            return false;
        }
        // While failed, the last history row represents the current day, not a completed one.
        history.removeLast();
        resume(worldDay);
        return true;
    }

    private void resume(long worldDay) {
        phase = Phase.ACTIVE;
        deadline = worldDay + 1;
    }

    void stop() {
        phase = Phase.STOPPED;
    }

    void deposit(int count) {
        deposited = deposited.add(BigInteger.valueOf(count));
    }

    boolean advance(long worldDay) {
        if (phase != Phase.ACTIVE || worldDay < deadline) {
            return false;
        }
        do {
            boolean passed = remaining().signum() == 0;
            history.add(new Result(deposited, passed));
            deposited = BigInteger.ZERO;
            deadline++;
            if (!passed) {
                phase = Phase.FAILED;
            }
        } while (phase == Phase.ACTIVE && worldDay >= deadline);
        return true;
    }
}
