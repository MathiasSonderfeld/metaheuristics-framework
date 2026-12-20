package de.hsh.metaheuristics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class RunConfigurationTest {

    @Test
    void parsesAllParameters() {
        RunConfiguration configuration = RunConfiguration.parse(new String[]{
                "--instance", "data/berlin52.tsp", "--time-limit-ms", "60000", "--seed", "7", "--target-cost", "7542"});

        assertEquals(Path.of("data/berlin52.tsp"), configuration.instance());
        assertEquals(60000, configuration.timeLimitMillis());
        assertEquals(7, configuration.seed());
        assertEquals(7542, configuration.targetCost().getAsLong());
        assertFalse(configuration.describe());
    }

    @Test
    void seedDefaultsToZeroAndTargetCostIsOptional() {
        RunConfiguration configuration = RunConfiguration.parse(new String[]{
                "--instance", "a.tsp", "--time-limit-ms", "1000"});

        assertEquals(0, configuration.seed());
        assertTrue(configuration.targetCost().isEmpty());
    }

    @Test
    void describeNeedsNoOtherParameter() {
        assertTrue(RunConfiguration.parse(new String[]{"--describe"}).describe());
    }

    @Test
    void rejectsMissingInstance() {
        assertThrows(IllegalArgumentException.class,
                () -> RunConfiguration.parse(new String[]{"--time-limit-ms", "1000"}));
    }

    @Test
    void rejectsMissingTimeLimit() {
        assertThrows(IllegalArgumentException.class,
                () -> RunConfiguration.parse(new String[]{"--instance", "a.tsp"}));
    }

    @Test
    void rejectsUnknownParameterAndNamesIt() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> RunConfiguration.parse(new String[]{"--instance", "a.tsp", "--time-limit-ms", "1000", "--speed", "3"}));

        assertTrue(exception.getMessage().contains("--speed"), exception.getMessage());
    }

    @Test
    void rejectsParameterWithoutValue() {
        assertThrows(IllegalArgumentException.class,
                () -> RunConfiguration.parse(new String[]{"--instance", "a.tsp", "--time-limit-ms"}));
    }

    @Test
    void rejectsNonNumericAndNonPositiveTimeLimit() {
        assertThrows(IllegalArgumentException.class,
                () -> RunConfiguration.parse(new String[]{"--instance", "a.tsp", "--time-limit-ms", "soon"}));
        assertThrows(IllegalArgumentException.class,
                () -> RunConfiguration.parse(new String[]{"--instance", "a.tsp", "--time-limit-ms", "0"}));
    }
}
