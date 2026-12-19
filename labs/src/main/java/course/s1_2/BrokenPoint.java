package course.s1_2;

/** BROKEN ON PURPOSE: overrides equals() but not hashCode(). */
public class BrokenPoint {
    private final int x, y;

    public BrokenPoint(int x, int y) { this.x = x; this.y = y; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BrokenPoint p)) return false;
        return x == p.x && y == p.y;
    }
    // hashCode() is inherited from Object: based on identity, so equal
    // points land in different HashSet buckets.
}
