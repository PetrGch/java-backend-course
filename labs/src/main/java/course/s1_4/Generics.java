package course.s1_4;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/** Small generic utilities that show bounded types and PECS. */
public final class Generics {
    private Generics() {}

    /** Producer extends, consumer super: copy Integers into a List<Number> or List<Object>. */
    public static <T> void copy(List<? super T> dst, List<? extends T> src) {
        for (T item : src) dst.add(item);
    }

    /**
     * T must be comparable to itself or to a supertype: works for LocalDate,
     * whose compareTo is declared in ChronoLocalDate (a supertype).
     */
    public static <T extends Comparable<? super T>> T max(Collection<? extends T> items) {
        Iterator<? extends T> it = items.iterator();
        if (!it.hasNext()) throw new NoSuchElementException("empty");
        T best = it.next();
        while (it.hasNext()) {
            T next = it.next();
            if (next.compareTo(best) > 0) best = next;
        }
        return best;
    }

    /** A read-only view of any list of numbers: List<Integer>, List<BigDecimal>… */
    public static double sum(List<? extends Number> numbers) {
        double total = 0;
        for (Number n : numbers) total += n.doubleValue();
        return total;
    }
}
