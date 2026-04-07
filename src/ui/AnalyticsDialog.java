package ui;

import model.Student;
import service.AnalyticsService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AnalyticsDialog extends JDialog {

    private final AnalyticsService analyticsService;

    public AnalyticsDialog(JFrame parent, AnalyticsService analyticsService) {
        super(parent, "Unified Metric Bounds Mapping", true);
        this.analyticsService = analyticsService;
        initUI();
    }

    private void initUI() {
        setSize(450, 400);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        JPanel centerPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Placed holders masking load traces preventing visual empty locks smoothly
        JLabel lblAverage = new JLabel("Extracting calculation bounds...", SwingConstants.CENTER);
        JLabel lblTop = new JLabel("Structuring top array thresholds...", SwingConstants.CENTER);
        JLabel lblRisk = new JLabel("Parsing boundary checks risk logs...", SwingConstants.CENTER);
        
        lblAverage.setFont(new Font("Segoe UI", Font.BOLD, 15));
        
        centerPanel.add(lblAverage);
        centerPanel.add(new JScrollPane(lblTop));
        centerPanel.add(new JScrollPane(lblRisk));

        add(centerPanel, BorderLayout.CENTER);

        JButton btnClose = new JButton("Close Output Mappings");
        btnClose.addActionListener(e -> dispose());
        add(btnClose, BorderLayout.SOUTH);

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            private double avg;
            private List<Student> topPerformers;
            private List<Student> riskStudents;

            @Override
            protected Void doInBackground() {
                avg = analyticsService.calculateAverageMarks();
                topPerformers = analyticsService.getTopPerformers(5);
                riskStudents = analyticsService.getAtRiskStudents();
                return null;
            }

            @Override
            protected void done() {
                lblAverage.setText(String.format("Global Active Marking Trajectory Average: %.2f", avg));
                
                StringBuilder topSb = new StringBuilder("<html><b>Top 5 Local Array Entity Performers:</b><br>");
                for(Student s : topPerformers) topSb.append(" - ").append(s.getName()).append("<br>");
                topSb.append("</html>");
                lblTop.setText(topSb.toString());

                StringBuilder riskSb = new StringBuilder("<html><b>Targeted At-Risk System Parameters Logged Flag Entities:</b><br>");
                if (riskStudents.isEmpty()) riskSb.append("<br>None mapped successfully at boundaries.");
                for(Student s : riskStudents) riskSb.append(" - ").append(s.getName()).append("<br>");
                riskSb.append("</html>");
                lblRisk.setText(riskSb.toString());
            }
        };
        worker.execute();
    }
}
