package fr.patateparjour.client;

import java.math.BigInteger;

/** Display-only arithmetic for the compact counts sent by the server. */
record RemainingPotatoes(String potatoes, String stacks, int loose) {
    private static final BigInteger STACK_SIZE = BigInteger.valueOf(64);
    private static final int MAX_DISPLAY_POWER = 75;
    static final int UNKNOWN_LOOSE = -1;

    static RemainingPotatoes calculate(int day, String deposited, boolean metQuota) {
        if (metQuota) return exact(BigInteger.ZERO);
        if (day < 1) return unavailable();

        int quotaPower = day - 1;
        try {
            int caret = deposited.indexOf('^');
            if (caret >= 0) {
                int depositPower = Integer.parseInt(deposited.substring(caret + 1));
                if (depositPower < 0 || !deposited.startsWith("2^") && !deposited.startsWith("~2^")) {
                    return unavailable();
                }
                if (deposited.startsWith("~")) {
                    // The server intentionally omits the low bits for this display value.
                    // Near the quota those missing bits can radically change what's left.
                    return depositPower < quotaPower - 1 ? approximate(quotaPower) : unavailable();
                }
                if (depositPower >= quotaPower) return exact(BigInteger.ZERO);
                if (quotaPower > MAX_DISPLAY_POWER) return approximate(quotaPower);
                return exact(BigInteger.ONE.shiftLeft(quotaPower).subtract(BigInteger.ONE.shiftLeft(depositPower)));
            }
            BigInteger count = new BigInteger(deposited);
            if (count.signum() < 0) return unavailable();
            if (quotaPower > MAX_DISPLAY_POWER) return approximate(quotaPower);
            return exact(BigInteger.ONE.shiftLeft(quotaPower).subtract(count).max(BigInteger.ZERO));
        } catch (NumberFormatException ignored) {
            return unavailable();
        }
    }

    private static RemainingPotatoes exact(BigInteger count) {
        BigInteger[] stacks = count.divideAndRemainder(STACK_SIZE);
        return new RemainingPotatoes(count.toString(), stacks[0].toString(), stacks[1].intValueExact());
    }

    private static RemainingPotatoes approximate(int power) {
        return new RemainingPotatoes("≈2^" + power, "≈2^" + (power - 6), UNKNOWN_LOOSE);
    }

    private static RemainingPotatoes unavailable() {
        return new RemainingPotatoes("?", "?", UNKNOWN_LOOSE);
    }

    static double progressFraction(int day, String deposited, boolean metQuota) {
        if (metQuota) return 1;
        if (day < 1) return 0;
        try {
            int caret = deposited.indexOf('^');
            double value = caret >= 0
                    ? Math.scalb(1.0, Integer.parseInt(deposited.substring(caret + 1)) - (day - 1))
                    : Math.scalb(Double.parseDouble(deposited), -(day - 1));
            return Double.isFinite(value) ? Math.clamp(value, 0.0, 1.0) : 0;
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }
}
