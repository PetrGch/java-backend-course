package course.s1_2;

import java.util.Objects;

/** BROKEN ON PURPOSE: a HashMap key whose hashCode changes after insertion. */
public class MutableKey {
    private String name;

    public MutableKey(String name) { this.name = name; }

    public void rename(String newName) { this.name = newName; }

    @Override
    public boolean equals(Object o) {
        return o instanceof MutableKey k && Objects.equals(name, k.name);
    }

    @Override
    public int hashCode() { return Objects.hashCode(name); }
}
