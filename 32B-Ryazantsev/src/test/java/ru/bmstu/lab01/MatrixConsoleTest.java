package ru.bmstu.lab01;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.InputMismatchException;
import java.util.NoSuchElementException;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.bmstu.lab01.task_49.Task49;
import ru.bmstu.lab01.task_50.Task50;
import ru.bmstu.lab01.task_51.Task51;
import ru.bmstu.lab01.task_52.Task52;
import ru.bmstu.lab01.task_54.Task54;
import ru.bmstu.lab01.task_55.Task55;
import ru.bmstu.lab01.task_58.Task58;
import ru.bmstu.lab01.task_59.Task59;

/** Проверяет ввод и вывод через точки входа задач ЛР1. */
@Isolated
class MatrixConsoleTest {
    @ParameterizedTest(name = "Задача {0}")
    @MethodSource("matrixPrograms")
    void shouldReadAndPrintThroughMain(int task, Consumer<String[]> main, String input, String expected) {
        assertEquals(expected.replace("\n", System.lineSeparator()), runMain(main, input));
    }

    private static Stream<Arguments> matrixPrograms() {
        return Stream.of(
                arguments(49, (Consumer<String[]>) Task49::main, "1 4\n7 -5 0 -7\n", "-5\n"),
                arguments(50, (Consumer<String[]>) Task50::main,
                        "2 2\n2147483647 -2147483648\n2147483647 -2147483648\n", "4294967294 -4294967296\n"),
                arguments(51, (Consumer<String[]>) Task51::main, "3 2\n7 -2\n-5 -5\n-9 -6\n", "7 -5 -6\n"),
                arguments(52, (Consumer<String[]>) Task52::main, "1 4\n3 -1 0 2\n", "3 -1 0 2\n"),
                arguments(54, (Consumer<String[]>) Task54::main,
                        "2 2\n-2147483648 100\n200 -2147483648\n", "-4294967296\n"),
                arguments(55, (Consumer<String[]>) Task55::main,
                        "2 2\n1 2147483647\n2147483647 2\n", "4294967294\n"),
                arguments(58, (Consumer<String[]>) Task58::main,
                        "3 4\n", "1 2 3 4\n8 7 6 5\n9 10 11 12\n"),
                arguments(59, (Consumer<String[]>) Task59::main, "3 3\n2 1 0\n1 3 2\n-1 0 4\n", "18\n"));
    }

    @Test
    void shouldRejectNonNumericMatrixElement() {
        assertThrows(InputMismatchException.class, () -> runMain(Task49::main, "1 3\n2 x 5\n"));
    }

    @Test
    void shouldRejectIncompleteDeterminantInput() {
        assertThrows(NoSuchElementException.class, () -> runMain(Task59::main, "3 3\n1 0 0\n0 1 0\n0 0\n"));
    }

    private static String runMain(Consumer<String[]> main, String input) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        try (PrintStream captured = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(captured);
            main.accept(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }

        return buffer.toString(StandardCharsets.UTF_8);
    }
}
