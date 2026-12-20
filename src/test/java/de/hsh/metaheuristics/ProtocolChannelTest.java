package de.hsh.metaheuristics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class ProtocolChannelTest {

    @Test
    void protocolKeepsTheRealStdoutWhileSystemOutGoesToStderr() throws IOException {
        PrintStream realOut = System.out;
        PrintStream realErr = System.err;
        ByteArrayOutputStream standardOutputBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream standardErrorBytes = new ByteArrayOutputStream();
        System.setOut(new PrintStream(standardOutputBytes, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(standardErrorBytes, true, StandardCharsets.UTF_8));
        try {
            Writer protocol = ProtocolChannel.takeOverStandardOutput();
            System.out.println("student debug output");
            protocol.write("{\"type\":\"hello\"}\n");
            protocol.flush();

            assertEquals("{\"type\":\"hello\"}\n", standardOutputBytes.toString(StandardCharsets.UTF_8));
            assertTrue(standardErrorBytes.toString(StandardCharsets.UTF_8).contains("student debug output"));
        } finally {
            System.setOut(realOut);
            System.setErr(realErr);
        }
    }
}
