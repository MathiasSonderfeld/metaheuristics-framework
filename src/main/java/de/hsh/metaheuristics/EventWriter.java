package de.hsh.metaheuristics;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.Writer;

/**
 * Writes the run protocol: one JSON object per line, field {@code type} first, flushed after every line.
 * Readers must ignore unknown types and unknown fields, that is how the protocol is extended.
 */
public final class EventWriter {
    public static final int PROTOCOL_VERSION = 1;

    private final Writer output;

    public EventWriter(Writer output) {
        this.output = output;
    }

    public void hello(String frameworkVersion, String solver, String instance, long seed) {
        write(new StringBuilder("{\"type\":\"hello\",\"protocol\":").append(PROTOCOL_VERSION)
                .append(",\"frameworkVersion\":").append(quote(frameworkVersion))
                .append(",\"solver\":").append(quote(solver))
                .append(",\"instance\":").append(quote(instance))
                .append(",\"seed\":").append(seed));
    }

    public void improvement(long timeMillis, long evaluations, long cost, int[] tour) {
        write(new StringBuilder("{\"type\":\"improvement\",\"timeMs\":").append(timeMillis)
                .append(",\"evaluations\":").append(evaluations)
                .append(",\"cost\":").append(cost)
                .append(",\"tour\":").append(tourAsJson(tour)));
    }

    public void metric(long timeMillis, String name, double value) {
        write(new StringBuilder("{\"type\":\"metric\",\"timeMs\":").append(timeMillis)
                .append(",\"name\":").append(quote(name))
                .append(",\"value\":").append(Double.isFinite(value) ? Double.toString(value) : "null"));
    }

    public void finish(String reason, long timeMillis, long evaluations, long cost, int[] tour) {
        write(finishPrefix(reason, timeMillis, evaluations)
                .append(",\"cost\":").append(cost)
                .append(",\"tour\":").append(tourAsJson(tour)));
    }

    public void finishWithoutResult(String reason, long timeMillis, long evaluations) {
        write(finishPrefix(reason, timeMillis, evaluations));
    }

    public void error(String message) {
        write(new StringBuilder("{\"type\":\"error\",\"message\":").append(quote(message)));
    }

    private static StringBuilder finishPrefix(String reason, long timeMillis, long evaluations) {
        return new StringBuilder("{\"type\":\"finish\",\"reason\":").append(quote(reason))
                .append(",\"timeMs\":").append(timeMillis)
                .append(",\"evaluations\":").append(evaluations);
    }

    private static String tourAsJson(int[] tour) {
        StringBuilder json = new StringBuilder("[");
        for (int position = 0; position < tour.length; position++) {
            if (position > 0) {
                json.append(',');
            }
            json.append(tour[position]);
        }
        return json.append(']').toString();
    }

    private static String quote(String text) {
        StringBuilder json = new StringBuilder("\"");
        for (char character : text.toCharArray()) {
            switch (character) {
                case '"' -> json.append("\\\"");
                case '\\' -> json.append("\\\\");
                case '\n' -> json.append("\\n");
                case '\r' -> json.append("\\r");
                case '\t' -> json.append("\\t");
                default -> {
                    if (character < 0x20) {
                        json.append(String.format("\\u%04x", (int) character));
                    } else {
                        json.append(character);
                    }
                }
            }
        }
        return json.append('"').toString();
    }

    private synchronized void write(StringBuilder objectWithoutClosingBrace) {
        try {
            output.append(objectWithoutClosingBrace).append("}\n");
            output.flush();
        } catch (IOException exception) {
            throw new UncheckedIOException("Cannot write the run protocol", exception);
        }
    }
}
