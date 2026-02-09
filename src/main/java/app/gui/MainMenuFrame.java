package app.gui;

import javax.swing.*;
import java.awt.*;

public class MainMenuFrame extends JFrame {

    public MainMenuFrame() {
        setTitle("Quiz App - Main Menu");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 320);
        setLocationRelativeTo(null);

        JButton takeQuizBtn = new JButton("Take Quiz");
        JButton reportBtn = new JButton("Generate Report");
        JButton findBtn = new JButton("Find Competitor (Short Details)");
        JButton manageBtn = new JButton("Manage Competitor (Update/Delete)");
        JButton exitBtn = new JButton("Exit");

        takeQuizBtn.addActionListener(e -> new QuizFrame().setVisible(true));
        reportBtn.addActionListener(e -> new ReportFrame().setVisible(true));
        findBtn.addActionListener(e -> new FindCompetitorFrame().setVisible(true));
        manageBtn.addActionListener(e -> new ManageCompetitorFrame().setVisible(true));
        exitBtn.addActionListener(e -> System.exit(0));

        JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(takeQuizBtn);
        panel.add(reportBtn);
        panel.add(findBtn);
        panel.add(manageBtn);
        panel.add(exitBtn);

        setContentPane(panel);
    }
}