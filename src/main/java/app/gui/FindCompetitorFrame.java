package app.gui;

import app.db.Db;
import app.model.QuizCompetitor;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

public class FindCompetitorFrame extends JFrame {

    private final JTextField idField = new JTextField(10);
    private final JTextArea outputArea = new JTextArea(6, 40);

    public FindCompetitorFrame() {
        setTitle("Find Competitor (Short Details)");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(600, 300);
        setLocationRelativeTo(null);

        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);

        JButton findBtn = new JButton("Find");
        findBtn.addActionListener(e -> find());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        top.add(new JLabel("Competitor ID:"));
        top.add(idField);
        top.add(findBtn);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);
    }

    private void find() {
        outputArea.setText("");
        try {
            int id = Integer.parseInt(idField.getText().trim());

            try (Connection conn = Db.getConnection()) {
                var opt = QuizCompetitor.loadById(conn, id);
                if (opt.isPresent()) {
                    // PDF format method
                    outputArea.setText(opt.get().getShortDetails());
                } else {
                    outputArea.setText("No competitor found with ID " + id);
                }
            }
        } catch (NumberFormatException nfe) {
            outputArea.setText("Please enter a valid numeric Competitor ID.");
        } catch (Exception ex) {
            outputArea.setText("Error: " + ex.getMessage());
        }
    }
}