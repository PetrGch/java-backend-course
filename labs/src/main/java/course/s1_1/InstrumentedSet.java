package course.s1_1;

import java.util.Collection;
import java.util.Set;

/**
 * Composition: wraps ANY Set and counts additions.
 * addAll() on the wrapped set calls the wrapped set's own add(),
 * not ours, so nothing is counted twice.
 */
public class InstrumentedSet<E> extends ForwardingSet<E> {
    private int addCount = 0;

    public InstrumentedSet(Set<E> s) { super(s); }

    @Override
    public boolean add(E e) {
        addCount++;
        return super.add(e);
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        addCount += c.size();
        return super.addAll(c);
    }

    public int getAddCount() {
        return addCount;
    }
}
