package swimschool;

/** Swim levels, lowest to highest. */
public enum Level {
    NOVICE("Novice"),
    IMPROVER("Improver"),
    ADVANCED("Advanced");

    private final String label;

    Level(String label) {
        this.label = label;
    }

    /** The next level up, or null if this is the top level. */
    public Level next() {
        int i = ordinal() + 1;
        return i < values().length ? values()[i] : null;
    }

    @Override
    public String toString() {
        return label;
    }
}
