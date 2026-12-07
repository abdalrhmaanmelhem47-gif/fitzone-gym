package com.fitzone.support;

import com.fitzone.exception.GymException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Runs one documented test case, compares the actual output with the expected output and
 * records the row (ID, condition, input, expected, actual, Pass/Fail) to
 * {@code target/test-cases.csv}. That file is used to fill the tables of the project report,
 * so every "Actual output" in the report comes from a real execution.
 */
public final class TestCaseLog {

    private static final Path OUTPUT = Path.of(System.getProperty("testcases.out", "target/test-cases.csv"));
    private static final Map<String, String> ROWS = new TreeMap<>();

    private TestCaseLog() {
    }

    /**
     * @param id        test case ID, e.g. {@code R5-BVA-03}
     * @param condition the input condition / partition / path being exercised
     * @param input     human readable description of the input
     * @param expected  expected output
     * @param action    the call under test; its return value (or exception) is the actual output
     */
    public static void check(String id, String condition, String input, String expected, Supplier<?> action) {
        String actual = run(action);
        boolean pass = expected.equals(actual);
        record(id, condition, input, expected, actual, pass);
        assertEquals(expected, actual, () -> id + " (" + condition + ")");
    }

    /** Executes the action and turns its result, or the business exception it throws, into text. */
    public static String run(Supplier<?> action) {
        try {
            return String.valueOf(action.get());
        } catch (GymException e) {
            return e.getClass().getSimpleName() + ": " + e.getMessage();
        }
    }

    private static synchronized void record(String id, String condition, String input,
                                            String expected, String actual, boolean pass) {
        ROWS.put(id, String.join(",", csv(id), csv(condition), csv(input), csv(expected), csv(actual),
                pass ? "Pass" : "Fail"));
        List<String> lines = new ArrayList<>();
        lines.add("id,condition,input,expected,actual,result");
        lines.addAll(ROWS.values());
        try {
            if (OUTPUT.getParent() != null) {
                Files.createDirectories(OUTPUT.getParent());
            }
            Files.write(OUTPUT, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
