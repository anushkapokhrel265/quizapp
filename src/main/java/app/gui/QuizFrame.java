package app.gui;

import app.db.Db;
import app.model.Level;
import app.model.Name;
import app.model.QuizCompetitor;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

public class QuizFrame extends JFrame {

    private final JTextField idField = new JTextField(10);
    private final JTextField firstField = new JTextField(12);
    private final JTextField middleField = new JTextField(12);
    private final JTextField lastField = new JTextField(12);
    private final JTextField ageField = new JTextField(5);
    private final JComboBox<Level> levelBox = new JComboBox<>(Level.values());

    private final ButtonGroup[] groups = new ButtonGroup[5];
    private final JRadioButton[][] options = new JRadioButton[5][4];

    public QuizFrame() {
        setTitle("Quiz App - Take Quiz");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(750, 600);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        add(buildParticipantPanel(), BorderLayout.NORTH);
        add(buildQuestionsPanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);
    }

    private JPanel buildParticipantPanel() {
        JPanel p = new JPanel(new GridLayout(3, 4, 8, 8));
        p.setBorder(BorderFactory.createTitledBorder("Participant Details"));

        p.add(new JLabel("Competitor ID:"));
        p.add(idField);
        p.add(new JLabel("Level:"));
        p.add(levelBox);

        p.add(new JLabel("First name:"));
        p.add(firstField);
        p.add(new JLabel("Middle name:"));
        p.add(middleField);

        p.add(new JLabel("Last name:"));
        p.add(lastField);
        p.add(new JLabel("Age:"));
        p.add(ageField);

        return p;
    }

    private JScrollPane buildQuestionsPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createTitledBorder("Quiz Questions"));

        String[] qText = {
                "Q1) Which keyword is used to inherit a class in Java?",
                "Q2) Which OOP concept means “hide data using private fields and public methods”?",
                "Q3) Which JDBC object is used for parameterised SQL?",
                "Q4) Which collection does NOT allow duplicates?",
                "Q5) Which is a correct constructor rule?"
        };

        String[][] qOptions = {
                {"implements", "extends", "inherits", "instanceof"},
                {"Inheritance", "Encapsulation", "Polymorphism", "Compilation"},
                {"Statement", "PreparedStatement", "ResultSet", "Driver"},
                {"ArrayList", "LinkedList", "HashSet", "Vector"},
                {"Constructor must have a return type", "Constructor name must match class name", "Constructor must be static", "Constructor must be private"}
        };

        int[] correctIndex = {1, 1, 1, 2, 1}; // 0-based index of correct option

        for (int i = 0; i < 5; i++) {
            JPanel qp = new JPanel(new GridLayout(0, 1));
            qp.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

            qp.add(new JLabel(qText[i]));

            groups[i] = new ButtonGroup();
            for (int j = 0; j < 4; j++) {
                options[i][j] = new JRadioButton(qOptions[i][j]);
                options[i][j].setActionCommand(String.valueOf(j));
                groups[i].add(options[i][j]);
                qp.add(options[i][j]);
            }

            // Store correct index in panel client property (easy way)
            qp.putClientProperty("correctIndex", correctIndex[i]);

            p.add(qp);
        }

        return new JScrollPane(p);
    }

    private JPanel buildBottomPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton submit = new JButton("Submit Quiz & Save");
        submit.addActionListener(e -> submitQuiz());

        JButton close = new JButton("Close");
        close.addActionListener(e -> dispose());

        p.add(submit);
        p.add(close);
        return p;
    }

    private void submitQuiz() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            if (id <= 0) {
                JOptionPane.showMessageDialog(this, "Competitor ID must be > 0.");
                return;
            }

            int age = Integer.parseInt(ageField.getText().trim());
            if (age < 10 || age > 120) {
                JOptionPane.showMessageDialog(this, "Age must be between 10 and 120.");
                return;
            }

            String first = firstField.getText().trim();
            String middle = middleField.getText().trim();
            String last = lastField.getText().trim();
            Level level = (Level) levelBox.getSelectedItem();

            if (first.isBlank() || last.isBlank()) {
                JOptionPane.showMessageDialog(this, "First name and Last name are required.");
                return;
            }

            // REQUIRED: all questions must be answered
            for (int i = 0; i < 5; i++) {
                if (groups[i].getSelection() == null) {
                    JOptionPane.showMessageDialog(this, "Please answer all questions (missing Q" + (i + 1) + ").");
                    return;
                }
            }

            int[] scores = calculateScores();

            QuizCompetitor c = new QuizCompetitor(
                    id,
                    new Name(first, middle, last),
                    level,
                    age,
                    scores
            );

            try (Connection conn = Db.getConnection()) {
                c.save(conn);
            }

            JTextArea area = new JTextArea(c.getFullDetails());
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);

            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Saved", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Competitor ID and Age must be numbers.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private int[] calculateScores() {
        // 5 for correct, 0 for wrong
        int[] scores = new int[5];

        // same correct index array as in buildQuestionsPanel
        int[] correctIndex = {1, 1, 1, 2, 1};

        for (int i = 0; i < 5; i++) {
            ButtonModel selected = groups[i].getSelection();
            if (selected == null) {
                scores[i] = 0; // unanswered treated as wrong
                continue;
            }
            int chosen = Integer.parseInt(selected.getActionCommand());
            scores[i] = (chosen == correctIndex[i]) ? 5 : 0;
        }
        return scores;
    }
}