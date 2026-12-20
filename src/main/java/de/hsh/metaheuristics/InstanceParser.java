package de.hsh.metaheuristics;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads TSPLIB files: TSP with EUC_2D coordinates and SOP with a full explicit matrix.
 * Node numbers in the file start at 1, the resulting {@link Problem} counts from 0.
 */
public final class InstanceParser {
    private static final String COORDINATE_SECTION = "NODE_COORD_SECTION";
    private static final String MATRIX_SECTION = "EDGE_WEIGHT_SECTION";
    private static final String END_OF_FILE = "EOF";

    private InstanceParser() {
    }

    public static Problem read(Path file) throws IOException {
        // ISO-8859-1 never fails on the special characters some TSPLIB comments contain
        List<String> lines = Files.readAllLines(file, StandardCharsets.ISO_8859_1);
        Map<String, String> header = new HashMap<>();
        int firstDataLine = -1;
        String section = null;
        for (int lineNumber = 0; lineNumber < lines.size(); lineNumber++) {
            String line = lines.get(lineNumber).trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.equals(COORDINATE_SECTION) || line.equals(MATRIX_SECTION)) {
                section = line;
                firstDataLine = lineNumber + 1;
                break;
            }
            int colon = line.indexOf(':');
            if (colon < 0) {
                throw new InvalidInstanceException("Line " + (lineNumber + 1) + " of " + file
                        + " is neither 'KEY : value' nor a known section: '" + line + "'");
            }
            header.put(line.substring(0, colon).trim(), line.substring(colon + 1).trim());
        }

        String type = require(header, "TYPE", file);
        int dimension = parseDimension(require(header, "DIMENSION", file), file);
        String name = header.getOrDefault("NAME", file.getFileName().toString());
        return switch (type) {
            case "TSP" -> readTsp(file, name, header, dimension, section, lines, firstDataLine);
            case "SOP" -> readSop(file, name, header, dimension, section, lines, firstDataLine);
            default -> throw new InvalidInstanceException("Unsupported TYPE '" + type + "' in " + file
                    + " (supported: TSP, SOP)");
        };
    }

    private static Problem readTsp(Path file, String name, Map<String, String> header, int dimension,
                                   String section, List<String> lines, int firstDataLine) throws IOException {
        String edgeWeightType = require(header, "EDGE_WEIGHT_TYPE", file);
        if (!edgeWeightType.equals("EUC_2D")) {
            throw new InvalidInstanceException("Unsupported EDGE_WEIGHT_TYPE '" + edgeWeightType + "' in " + file
                    + " (supported for TSP: EUC_2D)");
        }
        if (!COORDINATE_SECTION.equals(section)) {
            throw new InvalidInstanceException(file + " has no " + COORDINATE_SECTION);
        }
        double[] xCoordinates = new double[dimension];
        double[] yCoordinates = new double[dimension];
        int nodesRead = 0;
        for (int lineNumber = firstDataLine; lineNumber < lines.size(); lineNumber++) {
            String line = lines.get(lineNumber).trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.equals(END_OF_FILE)) {
                break;
            }
            if (nodesRead == dimension) {
                throw new InvalidInstanceException(file + " announces " + dimension + " nodes but has more");
            }
            String[] columns = line.split("\\s+");
            try {
                if (columns.length != 3 || Integer.parseInt(columns[0]) != nodesRead + 1) {
                    throw new InvalidInstanceException("Line " + (lineNumber + 1) + " of " + file
                            + " should be 'id x y' with id " + (nodesRead + 1) + ": '" + line + "'");
                }
                xCoordinates[nodesRead] = Double.parseDouble(columns[1]);
                yCoordinates[nodesRead] = Double.parseDouble(columns[2]);
            } catch (NumberFormatException exception) {
                throw new InvalidInstanceException("Line " + (lineNumber + 1) + " of " + file
                        + " contains a number that cannot be read: '" + line + "'", exception);
            }
            nodesRead++;
        }
        if (nodesRead != dimension) {
            throw new InvalidInstanceException(file + " announces " + dimension + " nodes but has only " + nodesRead);
        }
        return new TspProblem(name, xCoordinates, yCoordinates);
    }

    private static Problem readSop(Path file, String name, Map<String, String> header, int dimension,
                                   String section, List<String> lines, int firstDataLine) throws IOException {
        String edgeWeightFormat = require(header, "EDGE_WEIGHT_FORMAT", file);
        if (!edgeWeightFormat.equals("FULL_MATRIX")) {
            throw new InvalidInstanceException("Unsupported EDGE_WEIGHT_FORMAT '" + edgeWeightFormat + "' in " + file
                    + " (supported for SOP: FULL_MATRIX)");
        }
        if (!MATRIX_SECTION.equals(section)) {
            throw new InvalidInstanceException(file + " has no " + MATRIX_SECTION);
        }
        int expectedNumbers = 1 + dimension * dimension; // the matrix is preceded by the dimension once more
        int[] numbers = new int[expectedNumbers];
        int numbersRead = 0;
        for (int lineNumber = firstDataLine; lineNumber < lines.size(); lineNumber++) {
            String line = lines.get(lineNumber).trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.equals(END_OF_FILE)) {
                break;
            }
            for (String token : line.split("\\s+")) {
                if (numbersRead == expectedNumbers) {
                    throw new InvalidInstanceException(file + " has more matrix entries than " + dimension + " x " + dimension);
                }
                try {
                    numbers[numbersRead++] = Integer.parseInt(token);
                } catch (NumberFormatException exception) {
                    throw new InvalidInstanceException("Line " + (lineNumber + 1) + " of " + file
                            + " contains a number that cannot be read: '" + token + "'", exception);
                }
            }
        }
        if (numbersRead != expectedNumbers) {
            throw new InvalidInstanceException(file + " needs " + dimension + " x " + dimension
                    + " matrix entries but has only " + Math.max(0, numbersRead - 1));
        }
        if (numbers[0] != dimension) {
            throw new InvalidInstanceException(file + " repeats dimension " + numbers[0] + " before the matrix, expected " + dimension);
        }
        int[][] costs = new int[dimension][dimension];
        for (int row = 0; row < dimension; row++) {
            System.arraycopy(numbers, 1 + row * dimension, costs[row], 0, dimension);
        }
        return new SopProblem(name, costs);
    }

    private static String require(Map<String, String> header, String key, Path file) throws InvalidInstanceException {
        String value = header.get(key);
        if (value == null) {
            throw new InvalidInstanceException(file + " has no " + key + " header");
        }
        return value;
    }

    private static int parseDimension(String text, Path file) throws InvalidInstanceException {
        try {
            int dimension = Integer.parseInt(text);
            if (dimension < 2) {
                throw new InvalidInstanceException("DIMENSION must be at least 2 in " + file + " but is " + dimension);
            }
            return dimension;
        } catch (NumberFormatException exception) {
            throw new InvalidInstanceException("DIMENSION '" + text + "' in " + file + " is not a number", exception);
        }
    }
}
