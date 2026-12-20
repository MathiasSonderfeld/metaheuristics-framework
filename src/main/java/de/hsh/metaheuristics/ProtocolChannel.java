package de.hsh.metaheuristics;

import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;

/**
 * The run protocol uses the real standard output. Everything a student prints with {@code System.out}
 * is moved to standard error so that it cannot corrupt the protocol; the bench shows it as the run's console.
 */
public final class ProtocolChannel {

    private ProtocolChannel() {
    }

    /** Call once at program start, before the solver runs. */
    public static Writer takeOverStandardOutput() {
        Writer protocol = new OutputStreamWriter(System.out, StandardCharsets.UTF_8);
        System.setOut(System.err);
        return protocol;
    }
}
