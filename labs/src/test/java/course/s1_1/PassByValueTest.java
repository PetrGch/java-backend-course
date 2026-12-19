package course.s1_1;

import course.s1_1.PassByValue.Point;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PassByValueTest {

    @Test
    void reassigningAParameterDoesNotChangeTheCaller() {
        Point p = new Point(1, 1);
        PassByValue.reassign(p);
        assertEquals(1, p.x);
    }

    @Test
    void mutatingThroughTheReferenceIsVisibleToTheCaller() {
        Point p = new Point(1, 1);
        PassByValue.mutate(p);
        assertEquals(99, p.x);
    }

    @Test
    void primitivesAreCopied() {
        int n = 5;
        PassByValue.increment(n);
        assertEquals(5, n);
    }
}
