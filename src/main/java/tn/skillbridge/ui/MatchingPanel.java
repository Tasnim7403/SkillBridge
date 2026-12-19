package tn.skillbridge.ui;

import tn.skillbridge.model.MatchingResult;
import tn.skillbridge.service.MatchingService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MatchingPanel extends JPanel {

    private final MatchingService matchingService;

    private JTable matchingTable;
    private DefaultTableModel tableModel;
    private JLabel resultLabel;
    private JButton findMatchesButton;

    public MatchingPanel() {

        matchingService = new MatchingService();

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        setBackground(new Color(245, 247, 250));

        // 1. Title and description
        JLabel title = new JLabel("Intelligent Matching");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(25, 45, 75));

        JLabel description = new JLabel(
                "Discover students with complementary skill offers and requests."
        );
        description.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(new Color(245, 247, 250));

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(8));
        titlePanel.add(description);

        // 2. Find Matches button
        findMatchesButton = new JButton("Find Matches");
        findMatchesButton.setFont(new Font("Arial", Font.BOLD, 14));
        findMatchesButton.setBackground(new Color(36, 87, 214));
        findMatchesButton.setForeground(Color.WHITE);
        findMatchesButton.setFocusPainted(false);

        findMatchesButton.addActionListener(e -> loadMatches());

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(new Color(245, 247, 250));

        topPanel.add(titlePanel, BorderLayout.CENTER);
        topPanel.add(findMatchesButton, BorderLayout.EAST);

        // 3. Table columns
        String[] columns = {
                "Student Offering",
                "Skill",
                "Student Requesting",
                "Offer Description",
                "Request Description",
                "Description Similarity"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        matchingTable = new JTable(tableModel);
        matchingTable.setRowHeight(35);
        matchingTable.setFont(new Font("Arial", Font.PLAIN, 12));
        matchingTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        matchingTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        matchingTable.getTableHeader().setBackground(
                new Color(220, 230, 245)
        );

        matchingTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        // Set column widths
        int[] columnWidths = {150, 100, 150, 200, 200, 150};

        for (int i = 0; i < columnWidths.length; i++) {
            matchingTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(columnWidths[i]);
        }

        JScrollPane scrollPane = new JScrollPane(matchingTable);
        scrollPane.setBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 225))
        );

        // 4. Results information
        resultLabel = new JLabel(
                "Click Find Matches to search for compatible students."
        );

        resultLabel.setFont(new Font("Arial", Font.BOLD, 13));

        // 5. Add everything to the panel
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(resultLabel, BorderLayout.SOUTH);
    }

    private void loadMatches() {

        try {

            // Remove previous results
            tableModel.setRowCount(0);

            // Retrieve matching results from the service
            List<MatchingResult> matches =
                    matchingService.findMatches();

            // Add every match to the table
            for (MatchingResult match : matches) {

                tableModel.addRow(new Object[]{

                        match.getOffer().getStudent().getFullName(),

                        match.getOffer().getSkill().getName(),

                        match.getRequest().getStudent().getFullName(),

                        match.getOffer().getDescription(),

                        match.getRequest().getDescription(),

                        match.getFormattedScore()
                });
            }

            // Display the number of matches
            resultLabel.setText(
                    "Total matches found: " + matches.size()
            );

            if (matches.isEmpty()) {
                resultLabel.setText(
                        "No matching offers and requests were found."
                );
            }

        } catch (Exception ex) {

            resultLabel.setText("An error occurred while loading matches.");

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load matching results:\n" + ex.getMessage(),
                    "Matching Error",
                    JOptionPane.ERROR_MESSAGE
            );

            ex.printStackTrace();
        }
    }
}
