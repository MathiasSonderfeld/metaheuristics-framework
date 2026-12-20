package de.hsh.metaheuristics;

import java.io.IOException;

/** The instance file could be read but does not describe a supported problem. */
public class InvalidInstanceException extends IOException {

    public InvalidInstanceException(String message) {
        super(message);
    }

    public InvalidInstanceException(String message, Throwable cause) {
        super(message, cause);
    }
}
