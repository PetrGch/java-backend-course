package course.s1_1;

/** Java passes every argument by value. For objects, the value is the reference. */
public final class PassByValue {
    private PassByValue() {}

    public static final class Point {
        public int x, y;
        public Point(int x, int y) { this.x = x; this.y = y; }
    }

    /** Reassigns the parameter: the caller's variable is NOT affected. */
    public static void reassign(Point p) {
        p = new Point(99, 99);
    }

    /** Mutates the object the parameter points to: the caller SEES the change. */
    public static void mutate(Point p) {
        p.x = 99;
    }

    /** A primitive is a plain copy: the caller's int never changes. */
    public static void increment(int n) {
        n++;
    }
}
