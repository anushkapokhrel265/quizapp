package app.model;

public enum Level {
    BEGINNER("Beginner", 3),
    INTERMEDIATE("Intermediate", 4),
    ADVANCED("Advanced", 5);

    private final String label;
    private final int levelNumber;

    Level(String label, int levelNumber) {
        this.label = label;
        this.levelNumber = levelNumber;
    }

    public String getLabel() { return label; }
    public int getLevelNumber() { return levelNumber; }

    @Override
    public String toString() { return label; }

    public static Level fromString(String s) {
        if (s == null) return BEGINNER;
        return switch (s.trim().toLowerCase()) {
            case "beginner" -> BEGINNER;
            case "intermediate" -> INTERMEDIATE;
            case "advanced" -> ADVANCED;
            default -> BEGINNER;
        };
    }
}