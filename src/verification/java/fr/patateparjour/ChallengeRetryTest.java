package fr.patateparjour;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.math.BigInteger;

public final class ChallengeRetryTest {
    private ChallengeRetryTest() {}

    public static void main(String[] args) {
        var firstDay = new Challenge();
        firstDay.start(10);
        check(firstDay.advance(11) && firstDay.currentDay() == 1, "day 1 fails");
        check(firstDay.retry(12) && firstDay.currentDay() == 1 && firstDay.deadline() == 13L,
                "retry day one at next dawn");
        check(!firstDay.advance(12) && !firstDay.retry(12), "an active run ignores a repeated retry");
        check(firstDay.advance(13) && firstDay.retry(14) && firstDay.currentDay() == 1, "repeat a failed first day");
        firstDay.deposit(1);
        check(firstDay.advance(15) && firstDay.currentDay() == 2, "advance after success");

        var oldSave = JsonParser.parseString("""
                {"phase":"FAILED","deadline":20,"deposited":"0","history":[
                    {"deposited":"1","passed":true},{"deposited":"2","passed":true},
                    {"deposited":"3","passed":false}],"starter_depot_given":true}
                """);
        var restored = Challenge.CODEC.parse(JsonOps.INSTANCE, oldSave).getOrThrow();
        check(restored.currentDay() == 3 && !restored.result(3).passed(), "old failure is read");
        check(restored.retry(45) && restored.deadline() == 46L && restored.currentDay() == 3, "retry day 3");
        check(restored.deposited().equals(BigInteger.ZERO) && restored.remaining().equals(BigInteger.valueOf(4)),
                "same quota and zero credited potatoes on retry");
        check(restored.result(1).passed() && restored.result(2).passed() && restored.result(3) == null,
                "keep previous results and replace failed row by current attempt");
        var savedRetry = Challenge.CODEC.encodeStart(JsonOps.INSTANCE, restored).getOrThrow();
        restored = Challenge.CODEC.parse(JsonOps.INSTANCE, savedRetry).getOrThrow();
        check(restored.currentDay() == 3 && restored.deadline() == 46L && restored.starterDepotGiven(),
                "retry survives a save and reload");
        restored.deposit(4);
        check(restored.advance(46) && restored.currentDay() == 4 && restored.result(3).passed(), "day 3 can pass");
        check(restored.advance(47) && restored.currentDay() == 4, "next day can still fail");
        restored.stop();
        check(!restored.retry(49) && restored.currentDay() == 4, "stopped challenge cannot be retried");
        System.out.println("13 challenge retry checks passed.");
    }

    private static void check(boolean passed, String label) {
        if (!passed) throw new AssertionError(label);
    }
}
