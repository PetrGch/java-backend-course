package course.s1_1;

import java.util.ArrayList;
import java.util.List;

/** Records the order in which static and instance initialisation runs. */
public final class InitOrder {
    public static final List<String> LOG = new ArrayList<>();

    private InitOrder() {}

    public static class Base {
        static { LOG.add("Base static block"); }

        private final String baseField = log("Base field initializer");

        { LOG.add("Base instance block"); }

        public Base() {
            LOG.add("Base constructor body");
            LOG.add("Base calls describe(): " + describe());   // overridable call: dangerous
        }

        /** Overridden in Derived. Called from Base's constructor. */
        protected String describe() { return "base"; }
    }

    public static class Derived extends Base {
        static { LOG.add("Derived static block"); }

        private final String name = log("Derived field initializer");

        { LOG.add("Derived instance block"); }

        public Derived() {
            super();                                   // always runs first
            LOG.add("Derived constructor body");
        }

        @Override
        protected String describe() { return "derived, name=" + name; }   // name is still null here
    }

    static String log(String step) {
        LOG.add(step);
        return step;
    }
}
