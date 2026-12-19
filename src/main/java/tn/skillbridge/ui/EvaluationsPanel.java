
package tn.skillbridge.ui;

import tn.skillbridge.model.Evaluation;
import tn.skillbridge.model.SkillSession;
import tn.skillbridge.model.Student;
import tn.skillbridge.service.EvaluationService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EvaluationsPanel extends JPanel {

    private final EvaluationService evaluationService;

    private JComboBox<SkillSession> sessionCombo;
    private JComboBox<Student> evaluatorCombo;
    private JComboBox<Integer> ratingCombo;

    private JTextArea commentArea;

    private JComboBox<Student> reputationCombo;
    private JLabel reputationLabel;

    private JTable evaluationTable;
    private DefaultTableModel tableModel;

    public EvaluationsPanel() {

        evaluationService = new EvaluationService();

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));

        // Main title
        JLabel title = new JLabel("Evaluations and Reputation");
        title.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel subtitle = new JLabel(
                "Rate students after completed skill exchange sessions."
        );

        JPanel header = new JPanel(new GridLayout(2, 1, 5, 5));
        header.setBackground(getBackground());
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));
        header.add(title);
        header.add(subtitle);

        add(header, BorderLayout.NORTH);

        // Center content
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(getBackground());
        centerPanel.setBorder(
                BorderFactory.createEmptyBorder(5, 20, 15, 20)
        );

        // Evaluation form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                "Submit an Evaluation"
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        sessionCombo = new JComboBox<>();

        evaluatorCombo = new JComboBox<>();

        ratingCombo = new JComboBox<>(
                new Integer[]{1, 2, 3, 4, 5}
        );

        commentArea = new JTextArea(3, 25);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);

        addFormRow(formPanel, gbc, 0,
                "Completed session:", sessionCombo);

        addFormRow(formPanel, gbc, 1,
                "Evaluator:", evaluatorCombo);

        addFormRow(formPanel, gbc, 2,
                "Rating (1-5):", ratingCombo);

        addFormRow(formPanel, gbc, 3,
                "Comment (optional):",
                new JScrollPane(commentArea));

        JButton submitButton = new JButton("Submit Evaluation");
        submitButton.addActionListener(e -> submitEvaluation());

        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.weightx = 1;
        formPanel.add(submitButton, gbc);

        centerPanel.add(formPanel);
        centerPanel.add(Box.createVerticalStrut(15));

        // Reputation panel
        JPanel reputationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        reputationPanel.setBackground(Color.WHITE);
        reputationPanel.setBorder(BorderFactory.createTitledBorder(
                "Student Reputation"
        ));

        reputationCombo = new JComboBox<>();

        JButton calculateButton = new JButton("Calculate Reputation");
        calculateButton.addActionListener(e -> calculateReputation());

        reputationLabel = new JLabel("Average rating: Not calculated");

        reputationPanel.add(new JLabel("Student:"));
        reputationPanel.add(reputationCombo);
        reputationPanel.add(calculateButton);
        reputationPanel.add(reputationLabel);

        centerPanel.add(reputationPanel);
        centerPanel.add(Box.createVerticalStrut(15));

        // Evaluations table
        String[] columns = {
                "ID",
                "Session ID",
                "Evaluator",
                "Student Evaluated",
                "Rating",
                "Comment"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        evaluationTable = new JTable(tableModel);
        evaluationTable.setRowHeight(25);

        JScrollPane tableScroll = new JScrollPane(evaluationTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder(
                "Evaluation History"
        ));

        centerPanel.add(tableScroll);

        add(centerPanel, BorderLayout.CENTER);

        // Update evaluator choices when the session changes
        sessionCombo.addActionListener(e -> updateEvaluatorChoices());

        // Load information from database
        refreshData();
    }

    // Add a label and component to the form
    private void addFormRow(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String label,
            Component component) {

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;

        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;

        panel.add(component, gbc);
    }

    // Load completed sessions, evaluations and students
    private void refreshData() {

        try {

            sessionCombo.removeAllItems();
            reputationCombo.removeAllItems();
            tableModel.setRowCount(0);

            List<SkillSession> sessions =
                    evaluationService.getCompletedSessions();

            Map<Integer, Student> students = new LinkedHashMap<>();

            for (SkillSession session : sessions) {

                sessionCombo.addItem(session);

                Student teacher = session.getOffer().getStudent();
                Student learner = session.getRequest().getStudent();

                students.put(teacher.getId(), teacher);
                students.put(learner.getId(), learner);
            }

            for (Student student : students.values()) {
                reputationCombo.addItem(student);
            }

            loadEvaluations();

            updateEvaluatorChoices();

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error loading evaluation data: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Show the two participants of the selected session
    private void updateEvaluatorChoices() {

        evaluatorCombo.removeAllItems();

        SkillSession session =
                (SkillSession) sessionCombo.getSelectedItem();

        if (session == null) {
            return;
        }

        evaluatorCombo.addItem(session.getOffer().getStudent());

        evaluatorCombo.addItem(session.getRequest().getStudent());
    }

    // Submit an evaluation
    private void submitEvaluation() {

        try {

            SkillSession session =
                    (SkillSession) sessionCombo.getSelectedItem();

            Student evaluator =
                    (Student) evaluatorCombo.getSelectedItem();

            Integer rating =
                    (Integer) ratingCombo.getSelectedItem();

            if (session == null || evaluator == null || rating == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please select a completed session and an evaluator."
                );

                return;
            }

            String comment = commentArea.getText().trim();

            evaluationService.submitEvaluation(
                    session.getId(),
                    evaluator.getId(),
                    rating,
                    comment
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Evaluation submitted successfully!"
            );

            commentArea.setText("");

            refreshData();

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error submitting evaluation: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Display all evaluations in the table
    private void loadEvaluations() throws SQLException {

        tableModel.setRowCount(0);

        List<Evaluation> evaluations =
                evaluationService.getAllEvaluations();

        for (Evaluation evaluation : evaluations) {

            Object[] row = {
                    evaluation.getId(),
                    evaluation.getSessionId(),
                    evaluation.getEvaluator().getFullName(),
                    evaluation.getEvaluatee().getFullName(),
                    evaluation.getRating() + "/5",
                    evaluation.getComment()
            };

            tableModel.addRow(row);
        }
    }

    // Calculate and display a student's average rating
    private void calculateReputation() {

        try {

            Student student =
                    (Student) reputationCombo.getSelectedItem();

            if (student == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "No student available."
                );

                return;
            }

            double average =
                    evaluationService.getAverageRating(student.getId());

            reputationLabel.setText(
                    String.format("Average rating: %.2f / 5", average)
            );

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error calculating reputation: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
