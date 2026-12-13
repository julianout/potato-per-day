package fr.patateparjour.client;

public final class RemainingPotatoesTest {
    private RemainingPotatoesTest() {}

    public static void main(String[] args) {
        expect(1, "0", false, "1", "0", 1);
        expect(7, "0", false, "64", "1", 0);
        expect(8, "3", false, "125", "1", 61);
        expect(8, "64", false, "64", "1", 0);
        expect(8, "128", true, "0", "0", 0);
        expect(8, "130", false, "0", "0", 0);
        expect(40, "2^38", false, "274877906944", "4294967296", 0);
        expect(42, "~2^40", false, "?", "?", -1);
        expect(50, "~2^40", false, "≈2^49", "≈2^43", -1);
        expect(1026, "2^1024", false, "≈2^1025", "≈2^1019", -1);
        expect(8, "bad", false, "?", "?", -1);
        if (RemainingPotatoes.progressFraction(8, "3", false) != 3.0 / 128
                || RemainingPotatoes.progressFraction(1026, "2^1024", false) != 0.5
                || RemainingPotatoes.progressFraction(8, "128", true) != 1.0) {
            throw new AssertionError("Wrong HUD progress fraction");
        }
        System.out.println("14 potato-count and progress checks passed.");
    }

    private static void expect(int day, String deposit, boolean met, String total, String stacks, int loose) {
        var actual = RemainingPotatoes.calculate(day, deposit, met);
        var expected = new RemainingPotatoes(total, stacks, loose);
        if (!expected.equals(actual)) {
            throw new AssertionError("day " + day + ", deposited " + deposit + ": " + actual + " != " + expected);
        }
    }
}
