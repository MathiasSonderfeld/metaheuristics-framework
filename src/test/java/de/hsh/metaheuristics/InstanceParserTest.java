package de.hsh.metaheuristics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class InstanceParserTest {
    @TempDir
    Path temporaryDirectory;

    private static Path testInstance(String fileName) {
        return Paths.get("src/test/resources/instances", fileName);
    }

    private Path writeInstance(String content) throws IOException {
        return Files.writeString(temporaryDirectory.resolve("instance.txt"), content);
    }

    @Test
    void readsTspInstanceWithTsplibHeader() throws IOException {
        Problem problem = InstanceParser.read(testInstance("berlin52.tsp"));

        assertInstanceOf(TspProblem.class, problem);
        assertEquals("berlin52", problem.name());
        assertEquals(52, problem.size());
        // node 1 (565, 575) to node 2 (25, 185): sqrt(540^2 + 390^2) = 666.1
        assertEquals(666, problem.cost(0, 1));
    }

    @Test
    void readsTspInstanceWhereHeaderKeysHaveSpaceBeforeTheColon() throws IOException {
        Path instance = writeInstance("""
                NAME : tiny
                COMMENT : with spaces
                TYPE : TSP
                DIMENSION : 3
                EDGE_WEIGHT_TYPE : EUC_2D
                NODE_COORD_SECTION
                1 0 0
                2 3 4
                3 6 8
                EOF
                """);

        Problem problem = InstanceParser.read(instance);

        assertEquals(3, problem.size());
        assertEquals(5, problem.cost(0, 1));
    }

    @Test
    void readsSopInstanceAndKeepsPrecedenceConstraints() throws IOException {
        Problem problem = InstanceParser.read(testInstance("ESC07.sop"));

        assertInstanceOf(SopProblem.class, problem);
        assertEquals(9, problem.size());
        assertEquals(3175, problem.evaluate(new int[]{0, 1, 2, 3, 4, 6, 7, 5, 8}).cost());
        assertEquals(ViolationType.PRECEDENCE_VIOLATED,
                problem.evaluate(new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8}).violation());
    }

    @Test
    void readsSopInstanceWithTrailingBlanksInHeaderLines() throws IOException {
        Problem problem = InstanceParser.read(testInstance("br17.10.sop"));

        assertEquals(18, problem.size());
    }

    @Test
    void rejectsMissingFileWithIoException() {
        assertThrows(NoSuchFileException.class, () -> InstanceParser.read(temporaryDirectory.resolve("missing.tsp")));
    }

    @Test
    void rejectsUnsupportedEdgeWeightTypeAndNamesIt() throws IOException {
        Path instance = writeInstance("""
                NAME: geo
                TYPE: TSP
                DIMENSION: 2
                EDGE_WEIGHT_TYPE: GEO
                NODE_COORD_SECTION
                1 1.0 1.0
                2 2.0 2.0
                """);

        InvalidInstanceException exception = assertThrows(InvalidInstanceException.class,
                () -> InstanceParser.read(instance));

        assertTrue(exception.getMessage().contains("GEO"), exception.getMessage());
    }

    @Test
    void rejectsUnknownProblemType() throws IOException {
        Path instance = writeInstance("NAME: x\nTYPE: CVRP\nDIMENSION: 2\n");

        assertThrows(InvalidInstanceException.class, () -> InstanceParser.read(instance));
    }

    @Test
    void rejectsInstanceWithoutDimension() throws IOException {
        Path instance = writeInstance("NAME: x\nTYPE: TSP\nEDGE_WEIGHT_TYPE: EUC_2D\nNODE_COORD_SECTION\n1 0 0\n");

        assertThrows(InvalidInstanceException.class, () -> InstanceParser.read(instance));
    }

    @Test
    void rejectsTspInstanceWithFewerNodesThanAnnounced() throws IOException {
        Path instance = writeInstance("""
                NAME: x
                TYPE: TSP
                DIMENSION: 3
                EDGE_WEIGHT_TYPE: EUC_2D
                NODE_COORD_SECTION
                1 0 0
                2 1 1
                EOF
                """);

        InvalidInstanceException exception = assertThrows(InvalidInstanceException.class,
                () -> InstanceParser.read(instance));

        assertTrue(exception.getMessage().contains("3"), exception.getMessage());
    }

    @Test
    void rejectsTspInstanceWithNonNumericCoordinate() throws IOException {
        Path instance = writeInstance("""
                NAME: x
                TYPE: TSP
                DIMENSION: 2
                EDGE_WEIGHT_TYPE: EUC_2D
                NODE_COORD_SECTION
                1 0 0
                2 abc 1
                """);

        assertThrows(InvalidInstanceException.class, () -> InstanceParser.read(instance));
    }

    @Test
    void rejectsSopMatrixWithTooFewEntries() throws IOException {
        Path instance = writeInstance("""
                NAME: x
                TYPE: SOP
                DIMENSION: 3
                EDGE_WEIGHT_TYPE: EXPLICIT
                EDGE_WEIGHT_FORMAT: FULL_MATRIX
                EDGE_WEIGHT_SECTION
                3
                0 1 2
                -1 0 3
                """);

        assertThrows(InvalidInstanceException.class, () -> InstanceParser.read(instance));
    }
}
