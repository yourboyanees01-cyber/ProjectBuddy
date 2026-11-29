package org.example;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class TeamCapacityTest {
    @ParameterizedTest(name = "accepts {0} as {1}")
    @CsvSource({"2, 2", "3, 3", "' 4 ', 4"})
    void acceptsWholeNumbersAtOrAboveMinimum(String input, int expected) {
        int result = TeamCapacity.parse(input);

        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "rejects [{0}]")
    @EmptySource
    @ValueSource(strings = {" ", "0", "1", "-1", "2.5", "abc", "2147483648"})
    void rejectsInvalidInput(String input) {
        assertThrows(NumberFormatException.class, () -> TeamCapacity.parse(input));
    }
}
