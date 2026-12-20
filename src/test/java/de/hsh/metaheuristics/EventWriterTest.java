package de.hsh.metaheuristics;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.StringWriter;
import org.junit.jupiter.api.Test;

class EventWriterTest {
    private final StringWriter output = new StringWriter();
    private final EventWriter eventWriter = new EventWriter(output);

    @Test
    void writesHelloWithProtocolVersion() {
        eventWriter.hello("0.1.0", "AntColony", "a280", 7);

        assertEquals("{\"type\":\"hello\",\"protocol\":1,\"frameworkVersion\":\"0.1.0\",\"solver\":\"AntColony\","
                + "\"instance\":\"a280\",\"seed\":7}\n", output.toString());
    }

    @Test
    void writesImprovementWithTour() {
        eventWriter.improvement(1520, 3400, 3120, new int[]{0, 5, 12});

        assertEquals("{\"type\":\"improvement\",\"timeMs\":1520,\"evaluations\":3400,\"cost\":3120,"
                + "\"tour\":[0,5,12]}\n", output.toString());
    }

    @Test
    void writesFinishWithBestResult() {
        eventWriter.finish("timeUp", 60001, 1200000, 2701, new int[]{2, 1, 0});

        assertEquals("{\"type\":\"finish\",\"reason\":\"timeUp\",\"timeMs\":60001,\"evaluations\":1200000,"
                + "\"cost\":2701,\"tour\":[2,1,0]}\n", output.toString());
    }

    @Test
    void writesFinishWithoutResultWhenNoValidTourWasFound() {
        eventWriter.finishWithoutResult("timeUp", 5000, 42);

        assertEquals("{\"type\":\"finish\",\"reason\":\"timeUp\",\"timeMs\":5000,\"evaluations\":42}\n",
                output.toString());
    }

    @Test
    void escapesQuotesAndLineBreaksInMessages() {
        eventWriter.error("bad \"input\"\nsecond line");

        assertEquals("{\"type\":\"error\",\"message\":\"bad \\\"input\\\"\\nsecond line\"}\n", output.toString());
    }

    @Test
    void writesMetricAndReplacesNonFiniteValuesByNull() {
        eventWriter.metric(1600, "temperature", 0.5);
        eventWriter.metric(1700, "diversity", Double.NaN);

        assertEquals("{\"type\":\"metric\",\"timeMs\":1600,\"name\":\"temperature\",\"value\":0.5}\n"
                + "{\"type\":\"metric\",\"timeMs\":1700,\"name\":\"diversity\",\"value\":null}\n", output.toString());
    }
}
