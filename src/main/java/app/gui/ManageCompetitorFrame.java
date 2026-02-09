package app.gui;

import app.db.Db;
import app.model.Level;
import app.model.Name;
import app.model.QuizCompetitor;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

public class ManageCompetitorFrame extends JFrame {

    private final JTextField idField = new JTextField(10);

    private final JTextField firstField = new JTextField(12);
    private final JTextField middleField = new JTextField(12);
    private final JTextField lastField = new JTextField(12);

    private final JTextField ageField = new JTextField(5);
    private final JComboBox<Level> levelBox = new JComboBox<>(Level.values());

    private final JTextField[] scoreFields = {
            new JTextField(3), new JTextField(3), new JTextField(3), new JTextField(3), new JTextField(3)
    };

    public ManageCompetitorFrame() {
        setTitle("Manage Competitor (Load / Update / Delete)");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(760, 360);
        setLocationRelativeTo(null);

        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildFormPanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);
    }

    private JPanel buildTopPanel() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        JButton loadBtn = new JButton("Load");
        loadBtn.addActionListener(e -> loadCompetitor());

        top.add(new JLabel("Competitor ID:"));
        top.add(idField);
        top.add(loadBtn);

        return top;
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridLayout(4, 4, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Competitor Details"));

        form.add(new JLabel("First name:"));
        form.add(firstField);
        form.add(new JLabel("Middle name:"));
        form.add(middleField);

        form.add(new JLabel("Last name:"));
        form.add(lastField);
        form.add(new JLabel("Age (10..120):"));
        form.add(ageField);

        form.add(new JLabel("Level:"));
        form.add(levelBox);
        form.add(new JLabel(""));
        form.add(new JLabel(""));

        form.add(new JLabel("Scores (0..5):"));
        JPanel scoresPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        for (JTextField sf : scoreFields) scoresPanel.add(sf);
        form.add(scoresPanel);
        form.add(new JLabel(""));
        form.add(new JLabel(""));

        return form;
    }

    private JPanel buildBottomPanel() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));

        JButton saveBtn = new JButton("Save Updates");
        saveBtn.addActionListener(e -> saveUpdates());

        JButton deleteBtn = new JButton("Delete");
        deleteBtn.addActionListener(e -> deleteCompetitor());

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dispose());

        bottom.add(saveBtn);
        bottom.add(deleteBtn);
        bottom.add(closeBtn);

        return bottom;
    }

    private void loadCompetitor() {
        try {
            int id = parsePositiveInt(idField.getText(), "Competitor ID");

            try (Connection conn = Db.getConnection()) {
                var opt = QuizCompetitor.loadById(conn, id);
                if (opt.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No competitor found with ID " + id);
                    return;
                }

                QuizCompetitor c = opt.get();

                firstField.setText(c.getName().getFirstName());
                middleField.setText(c.getName().getMiddleName());
                lastField.setText(c.getName().getLastName());
                ageField.setText(String.valueOf(c.getAge()));
                levelBox.setSelectedItem(c.getLevel());

                int[] s = c.getScoreArray();
                for (int i = 0; i < 5; i++) scoreFields[i].setText(String.valueOf(s[i]));

                JOptionPane.showMessageDialog(this, "Loaded:\n" + c.getShortDetails());
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Load error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveUpdates() {
        try {
            int id = parsePositiveInt(idField.getText(), "Competitor ID");

            String first = firstField.getText().trim();
            String middle = middleField.getText().trim();
            String last = lastField.getText().trim();

            if (first.isBlank() || last.isBlank()) {
                JOptionPane.showMessageDialog(this, "First name and Last name are required.");
                return;
            }

            int age = parseIntInRange(ageField.getText(), "Age", 10, 120);
            Level level = (Level) levelBox.getSelectedItem();

            int[] scores = new int[5];
            for (int i = 0; i < 5; i++) {
                scores[i] = parseIntInRange(scoreFields[i].getText(), "Score " + (i + 1), 0, 5);
            }

            QuizCompetitor c = new QuizCompetitor(id, new Name(first, middle, last), level, age, scores);

            try (Connection conn = Db.getConnection()) {
                c.save(conn); // update if exists, insert if not
            }

            JOptionPane.showMessageDialog(this, "Saved successfully:\n" + c.getFullDetails());

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Save error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteCompetitor() {
        try {
            int id = parsePositiveInt(idField.getText(), "Competitor ID");

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete competitor ID " + id + "?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm != JOptionPane.YES_OPTION) return;

            try (Connection conn = Db.getConnection()) {
                var opt = QuizCompetitor.loadById(conn, id);
                if (opt.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No competitor found with ID " + id);
                    return;
                }
                opt.get().deleteFromDb(conn);
            }

            JOptionPane.showMessageDialog(this, "Deleted competitor ID " + id);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Delete error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int parsePositiveInt(String text, String fieldName) {
        int v = Integer.parseInt(text.trim());
        if (v <= 0) throw new IllegalArgumentException(fieldName + " must be > 0.");
        return v;
    }

    private int parseIntInRange(String text, String fieldName, int min, int max) {
        int v = Integer.parseInt(text.trim());
        if (v < min || v > max) throw new IllegalArgumentException(fieldName + " must be in range " + min + " to " + max + ".");
        return v;
    }
}