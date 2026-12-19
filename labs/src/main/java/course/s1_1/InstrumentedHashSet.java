package course.s1_1;

import java.util.Collection;
import java.util.HashSet;

/**
 * BROKEN ON PURPOSE: counts every element ever added, using inheritance.
 * HashSet.addAll() internally calls add() for each element, so each
 * element added through addAll() is counted twice.
 */
public class InstrumentedHashSet<E> extends HashSet<E> {
    private int addCount = 0;

    @Override
    public boolean add(E e) {
        addCount++;
        return super.add(e);
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        addCount += c.size();
        return super.addAll(c);   // calls this.add(...) again for every element
    }

    public int getAddCount() {
        return addCount;
    }
}
