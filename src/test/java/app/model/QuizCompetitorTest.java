package app.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class QuizCompetitorTest {

    @Test
    void overallScore_intermediateTop4() {
        // Intermediate => top 4 average
        int[] scores = {1, 2, 3, 4, 5}; // top4 avg = (2+3+4+5)/4 = 3.5
        QuizCompetitor c = new QuizCompetitor(10, new Name("A", "", "B"), Level.INTERMEDIATE, 20, scores);
        assertEquals(3.5, c.getOverallScore(), 1e-9);
    }

    @Test
    void shortDetails_startsWithRequiredFormat() {
        QuizCompetitor c = new QuizCompetitor(
                100,
                new Name("Ali", "B", "Khan"),
                Level.BEGINNER,
                19,
                new int[]{5, 0, 5, 0, 5}
        );
        assertTrue(c.getShortDetails().startsWith("CN 100 (ABK)"));
    }
}