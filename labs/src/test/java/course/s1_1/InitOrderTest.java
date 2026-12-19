package course.s1_1;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InitOrderTest {

    @Test
    void initialisationRunsInAFixedOrder() {
        InitOrder.LOG.clear();
        new InitOrder.Derived();
        new InitOrder.Derived();   // second object: static blocks do NOT run again

        List<String> oneObject = List.of(
                "Base field initializer",
                "Base instance block",
                "Base constructor body",
                "Base calls describe(): derived, name=null",
                "Derived field initializer",
                "Derived instance block",
                "Derived constructor body");

        // Static blocks ran only if this JVM had not loaded the classes yet,
        // so compare the instance part of the log, which repeats per object.
        List<String> log = InitOrder.LOG.stream().filter(s -> !s.contains("static")).toList();
        assertEquals(oneObject, log.subList(0, 7));
        assertEquals(oneObject, log.subList(7, 14));
    }
}
