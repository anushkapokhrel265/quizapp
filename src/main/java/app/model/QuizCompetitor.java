package app.model;

import java.sql.*;
import java.util.*;

public class QuizCompetitor {
    private int competitorId;
    private Name name;
    private Level level;
    private int age;            // extra attribute (PDF decision)
    private int[] scores = new int[5];  // PDF: array of 5 integer scores

    public QuizCompetitor(int competitorId, Name name, Level level, int age, int[] scores) {
        this.competitorId = competitorId;
        this.name = name;
        this.level = level;
        this.age = age;
        setScores(scores);
    }

    public int getCompetitorId() { return competitorId; }
    public void setCompetitorId(int competitorId) { this.competitorId = competitorId; }

    public Name getName() { return name; }
    public void setName(Name name) { this.name = name; }

    public Level getLevel() { return level; }
    public void setLevel(Level level) { this.level = level; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public void setScores(int[] scores) {
        if (scores == null || scores.length != 5) throw new IllegalArgumentException("scores must be length 5");
        this.scores = Arrays.copyOf(scores, 5);
    }

    // PDF exact name
    public int[] getScoreArray() {
        return Arrays.copyOf(scores, scores.length);
    }

    // PDF exact name (Part 2/3 real calculation)
    // Rule: average of top n scores where n = levelNumber (Beginner 3, Intermediate 4, Advanced 5)
    public double getOverallScore() {
        int n = Math.min(level.getLevelNumber(), scores.length);
        int[] copy = Arrays.copyOf(scores, scores.length);
        Arrays.sort(copy); // ascending
        int sum = 0;
        for (int i = copy.length - n; i < copy.length; i++) sum += copy[i];
        return sum / (double) n;
    }

    // PDF exact name
    public String getFullDetails() {
        return "Competitor number " + competitorId + ", name " + name + ", age " + age + ".\n"
                + name.getFirstName() + " is a " + level + " and received these scores: "
                + scores[0] + ", " + scores[1] + ", " + scores[2] + ", " + scores[3] + ", " + scores[4] + ".\n"
                + "This gives an overall score of " + String.format("%.1f", getOverallScore()) + ".";
    }

    // PDF exact name and format style
    public String getShortDetails() {
        return "CN " + competitorId + " (" + name.getInitials() + ") has overall score " +
                String.format("%.1f", getOverallScore()) + ".";
    }

    // ---------------- JDBC CRUD (uses given Connection) ----------------

    public void save(Connection conn) throws SQLException {
        // Insert if new, otherwise update (upsert-style)
        try {
            insert(conn);
        } catch (SQLIntegrityConstraintViolationException dup) {
            update(conn);
        }
    }

    private void insert(Connection conn) throws SQLException {
        String sql = """
            INSERT INTO Competitors
            (competitor_id, first_name, middle_name, last_name, level, age, score1, score2, score3, score4, score5)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, competitorId);
            ps.setString(2, name.getFirstName());
            ps.setString(3, blankToNull(name.getMiddleName()));
            ps.setString(4, name.getLastName());
            ps.setString(5, level.getLabel());
            ps.setInt(6, age);
            for (int i = 0; i < 5; i++) ps.setInt(7 + i, scores[i]);
            ps.executeUpdate();
        }
    }

    private void update(Connection conn) throws SQLException {
        String sql = """
            UPDATE Competitors SET
              first_name=?, middle_name=?, last_name=?, level=?, age=?,
              score1=?, score2=?, score3=?, score4=?, score5=?
            WHERE competitor_id=?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.getFirstName());
            ps.setString(2, blankToNull(name.getMiddleName()));
            ps.setString(3, name.getLastName());
            ps.setString(4, level.getLabel());
            ps.setInt(5, age);
            for (int i = 0; i < 5; i++) ps.setInt(6 + i, scores[i]);
            ps.setInt(11, competitorId);
            ps.executeUpdate();
        }
    }
    
    public void deleteFromDb(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM Competitors WHERE competitor_id=?")) {
            ps.setInt(1, competitorId);
            ps.executeUpdate();
        }
    }

    public static Optional<QuizCompetitor> loadById(Connection conn, int id) throws SQLException {
        String sql = "SELECT * FROM Competitors WHERE competitor_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();

                Name n = new Name(rs.getString("first_name"), rs.getString("middle_name"), rs.getString("last_name"));
                Level lvl = Level.fromString(rs.getString("level"));
                int age = rs.getInt("age");
                int[] sc = new int[] {
                        rs.getInt("score1"), rs.getInt("score2"), rs.getInt("score3"), rs.getInt("score4"), rs.getInt("score5")
                };
                return Optional.of(new QuizCompetitor(id, n, lvl, age, sc));
            }
        }
    }

    public static List<QuizCompetitor> loadAll(Connection conn) throws SQLException {
        List<QuizCompetitor> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM Competitors");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("competitor_id");
                Name n = new Name(rs.getString("first_name"), rs.getString("middle_name"), rs.getString("last_name"));
                Level lvl = Level.fromString(rs.getString("level"));
                int age = rs.getInt("age");
                int[] sc = new int[] {
                        rs.getInt("score1"), rs.getInt("score2"), rs.getInt("score3"), rs.getInt("score4"), rs.getInt("score5")
                };
                list.add(new QuizCompetitor(id, n, lvl, age, sc));
            }
        }
        return list;
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}