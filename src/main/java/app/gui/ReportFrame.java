package app.gui;

import app.db.Db;
import app.model.QuizCompetitor;
import app.service.CompetitorList;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.util.Map;

public class ReportFrame extends JFrame {

    private final DefaultTableModel competitorModel = new DefaultTableModel(
            new Object[]{"ID", "Name", "Level", "Age", "S1", "S2", "S3", "S4", "S5", "Overall"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int col) { return false; }
    };

    private final DefaultTableModel freqModel = new DefaultTableModel(
            new Object[]{"Score", "Frequency"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int col) { return false; }
    };

    private final JLabel totalLabel = new JLabel("Total competitors: 0");
    private final JLabel topLabel = new JLabel("Top performer: -");

    private final JTextArea textReportArea = new JTextArea();

    public ReportFrame() {
        setTitle("Quiz App - Report");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        JTable competitorTable = new JTable(competitorModel);
        JTable freqTable = new JTable(freqModel);

        textReportArea.setEditable(false);
        textReportArea.setLineWrap(true);
        textReportArea.setWrapStyleWord(true);

        JPanel summaryPanel = new JPanel(new GridLayout(2, 1));
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        summaryPanel.add(totalLabel);
        summaryPanel.add(topLabel);

        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Score Frequency"));
        rightPanel.add(new JScrollPane(freqTable), BorderLayout.CENTER);

        JPanel tablePanel = new JPanel(new BorderLayout(8, 8));
        tablePanel.add(summaryPanel, BorderLayout.NORTH);
        tablePanel.add(new JScrollPane(competitorTable), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tablePanel, rightPanel);
        split.setResizeWeight(0.75);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Tables", split);
        tabs.addTab("Text Report", new JScrollPane(textReportArea));

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadReport());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(refreshBtn);

        add(tabs, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        loadReport(); // auto-load on open
    }

    private void loadReport() {
        competitorModel.setRowCount(0);
        freqModel.setRowCount(0);
        textReportArea.setText("");

        try (Connection conn = Db.getConnection()) {
            CompetitorList list = new CompetitorList();
            list.loadFromDb(conn);

            // Fill competitor table
            for (QuizCompetitor c : list.getAll()) {
                int[] s = c.getScoreArray();
                competitorModel.addRow(new Object[]{
                        c.getCompetitorId(),
                        c.getName().toString(),
                        c.getLevel().toString(),
                        c.getAge(),
                        s[0], s[1], s[2], s[3], s[4],
                        String.format("%.1f", c.getOverallScore())
                });
            }

            // Summary
            totalLabel.setText("Total competitors: " + list.size());
            var top = list.getTopPerformer();
            if (top.isPresent()) {
                topLabel.setText("Top performer: " + top.get().getName()
                        + " with overall score " + String.format("%.1f", top.get().getOverallScore()));
            } else {
                topLabel.setText("Top performer: -");
            }

            // Frequency
            Map<Integer, Integer> freq = list.getScoreFrequency();
            for (var entry : freq.entrySet()) {
                freqModel.addRow(new Object[]{entry.getKey(), entry.getValue()});
            }

            // Text report (use the required methods)
            StringBuilder sb = new StringBuilder();
            sb.append("=== Competitor Full Details ===\n\n");
            for (QuizCompetitor c : list.getAll()) {
                sb.append(c.getFullDetails()).append("\n\n");
            }
            if (top.isPresent()) {
                sb.append("=== Top Performer ===\n");
                sb.append(top.get().getFullDetails()).append("\n\n");
            }
            sb.append("=== Frequency Summary ===\n");
            for (var entry : freq.entrySet()) {
                sb.append("Score ").append(entry.getKey()).append(" => ").append(entry.getValue()).append("\n");
            }
            textReportArea.setText(sb.toString());

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error generating report: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}