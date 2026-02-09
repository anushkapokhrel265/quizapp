package app.service;

import app.model.QuizCompetitor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

/**
 * Stores and manages a list of quiz competitors loaded from the database.
 * Provides summary/report operations such as top performer and score frequency.
 *
 * <p>This class is used by the GUI report screens to produce:</p>
 * <ul>
 *   <li>Total competitors count</li>
 *   <li>Top performer (highest overall score)</li>
 *   <li>Frequency of individual score values</li>
 * </ul>
 */

public class CompetitorList {

	
    private final List<QuizCompetitor> competitors = new ArrayList<>();

 // Default constructor (keeps normal app working)
    public CompetitorList() {}

    // Extra constructor for unit testing (no DB)
    public CompetitorList(List<QuizCompetitor> initial) {
        competitors.addAll(initial);
    }
    /**
     * Loads all competitors from the database into this list.
     *
     * @param conn an open JDBC connection
     * @throws SQLException if the database query fails
     */
    public void loadFromDb(Connection conn) throws SQLException {
        competitors.clear();
        competitors.addAll(QuizCompetitor.loadAll(conn));
    }

    /**
     * @return an unmodifiable view of competitors.
     */
    public List<QuizCompetitor> getAll() {
        return Collections.unmodifiableList(competitors);
    }

    /**
     * Finds a competitor by competitor ID in the loaded list.
     *
     * @param id competitor ID
     * @return Optional containing competitor if found
     */
    public Optional<QuizCompetitor> findById(int id) {
        return competitors.stream().filter(c -> c.getCompetitorId() == id).findFirst();
    }

    /**
     * @return Optional containing competitor with the highest overall score (top performer)
     */
    public Optional<QuizCompetitor> getTopPerformer() {
        return competitors.stream().max(Comparator.comparingDouble(QuizCompetitor::getOverallScore));
    }

    /**
     * Builds frequency of individual score values across all competitors.
     *
     * @return a sorted map where key=score value, value=frequency
     */
    public Map<Integer, Integer> getScoreFrequency() {
        Map<Integer, Integer> freq = new TreeMap<>();
        for (QuizCompetitor c : competitors) {
            for (int s : c.getScoreArray()) {
                freq.merge(s, 1, Integer::sum);
            }
        }
        return freq;
    }

    /**
     * @return number of loaded competitors
     */
    public int size() {
        return competitors.size();
    }
}