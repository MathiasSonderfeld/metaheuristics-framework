package de.hsh.metaheuristics;

/** Why a tour is not a valid solution. Codes instead of texts so that the UI decides the language. */
public enum ViolationType {
    NONE,
    WRONG_LENGTH,
    UNKNOWN_NODE,
    DUPLICATE_NODE,
    WRONG_START_OR_END,
    PRECEDENCE_VIOLATED
}
