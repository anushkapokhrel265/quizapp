
package app.service;

import app.model.Level;
import app.model.Name;
import app.model.QuizCompetitor;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CompetitorListTest {

    @Test
    void scoreFrequency_countsCorrectly() {
        QuizCompetitor c1 = new QuizCompetitor(1, new Name("A","","A"), Level.BEGINNER, 20, new int[]{5,0,5,0,5});
        QuizCompetitor c2 = new QuizCompetitor(2, new Name("B","","B"), Level.BEGINNER, 21, new int[]{0,0,5,5,0});

        CompetitorList list = new CompetitorList(List.of(c1, c2)); // requires the constructor below
        Map<Integer, Integer> freq = list.getScoreFrequency();

        assertEquals(5, freq.get(0));
        assertEquals(5, freq.get(5));
    }
}