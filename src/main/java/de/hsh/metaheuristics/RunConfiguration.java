package de.hsh.metaheuristics;

import java.nio.file.Path;
import java.util.OptionalLong;

/**
 * Parameters the bench passes to a submission on the command line.
 *
 * @param instance         the instance file; null when only {@code --describe} was requested
 * @param timeLimitMillis  run time after which the framework ends the run
 * @param seed             seed for the solver's random numbers, makes runs reproducible
 * @param targetCost       known optimum: the run ends as soon as a valid tour reaches it
 * @param describe         only print metadata and exit
 */
public record RunConfiguration(Path instance, long timeLimitMillis, long seed, OptionalLong targetCost,
                               boolean describe) {

    /** @throws IllegalArgumentException with a message that names the offending parameter */
    public static RunConfiguration parse(String[] arguments) {
        Path instance = null;
        Long timeLimitMillis = null;
        long seed = 0;
        OptionalLong targetCost = OptionalLong.empty();
        boolean describe = false;

        for (int position = 0; position < arguments.length; position++) {
            String parameter = arguments[position];
            if (parameter.equals("--describe")) {
                describe = true;
                continue;
            }
            if (!parameter.equals("--instance") && !parameter.equals("--time-limit-ms")
                    && !parameter.equals("--seed") && !parameter.equals("--target-cost")) {
                throw new IllegalArgumentException("Unknown parameter " + parameter);
            }
            if (position + 1 >= arguments.length) {
                throw new IllegalArgumentException("Parameter " + parameter + " needs a value");
            }
            String value = arguments[++position];
            switch (parameter) {
                case "--instance" -> instance = Path.of(value);
                case "--time-limit-ms" -> timeLimitMillis = parseNumber(parameter, value);
                case "--seed" -> seed = parseNumber(parameter, value);
                default -> targetCost = OptionalLong.of(parseNumber(parameter, value));
            }
        }

        if (describe) {
            return new RunConfiguration(instance, timeLimitMillis == null ? 0 : timeLimitMillis, seed, targetCost, true);
        }
        if (instance == null) {
            throw new IllegalArgumentException("Parameter --instance is required");
        }
        if (timeLimitMillis == null) {
            throw new IllegalArgumentException("Parameter --time-limit-ms is required");
        }
        if (timeLimitMillis <= 0) {
            throw new IllegalArgumentException("Parameter --time-limit-ms must be positive but is " + timeLimitMillis);
        }
        return new RunConfiguration(instance, timeLimitMillis, seed, targetCost, false);
    }

    private static long parseNumber(String parameter, String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Parameter " + parameter + " needs a whole number but got '" + value + "'");
        }
    }
}
