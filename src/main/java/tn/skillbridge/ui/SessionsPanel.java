
package tn.skillbridge.ui;

import tn.skillbridge.model.MatchingResult;
import tn.skillbridge.model.SkillSession;
import tn.skillbridge.service.MatchingService;
import tn.skillbridge.service.SessionService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class SessionsPanel extends JPanel {

    private final SessionService sessionService;
    private final MatchingService matchingService;

    private JComboBox<MatchingResult> matchComboBox;

    private JTextField dateField;
    private JTextField startTimeField;
    private JTextField endTimeField;
    private JTextField notesField;

    private JTable sessionsTable;
    private DefaultTableModel tableModel;

    private JLabel resultLabel;

    public SessionsPanel() {

        sessionService = new SessionService();
        matchingService = new MatchingService();

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(245, 247, 250));

        // 1. Page heading
        JLabel title = new JLabel("Session Management");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(new Color(25, 45, 75));

        JLabel subtitle = new JLabel(
                "Book, confirm, cancel and manage learning sessions."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));

        JPanel headingPanel = new JPanel();
        headingPanel.setLayout(new BoxLayout(headingPanel, BoxLayout.Y_AXIS));
        headingPanel.setBackground(new Color(245, 247, 250));

        headingPanel.add(title);
        headingPanel.add(Box.createVerticalStrut(5));
        headingPanel.add(subtitle);

        // 2. Booking form
        JPanel bookingPanel = createBookingPanel();

        JPanel topPanel = new JPanel(new BorderLayout(10, 12));
        topPanel.setBackground(new Color(245, 247, 250));

        topPanel.add(headingPanel, BorderLayout.NORTH);
        topPanel.add(bookingPanel, BorderLayout.CENTER);

        // 3. Sessions table
        String[] columns = {
                "ID",
                "Teacher",
                "Student",
                "Skill",
                "Date",
                "Start",
                "End",
                "Status",
                "Notes"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        sessionsTable = new JTable(tableModel);
        sessionsTable.setRowHeight(27);
        sessionsTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        sessionsTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        sessionsTable.getTableHeader().setBackground(
                new Color(220, 230, 245)
        );

        sessionsTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        int[] widths = {
                45, 130, 130, 90, 95, 75, 75, 100, 150
        };

        for (int i = 0; i < widths.length; i++) {
            sessionsTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        JScrollPane scrollPane = new JScrollPane(sessionsTable);

        // 4. Session management buttons
        JButton refreshButton = new JButton("Refresh");
        JButton confirmButton = new JButton("Confirm");
        JButton cancelButton = new JButton("Cancel");
        JButton completeButton = new JButton("Complete");

        refreshButton.addActionListener(e -> loadSessions());

        confirmButton.addActionListener(e -> updateSelectedSession("CONFIRM"));
        cancelButton.addActionListener(e -> updateSelectedSession("CANCEL"));
        completeButton.addActionListener(e -> updateSelectedSession("COMPLETE"));

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        buttonsPanel.setBackground(new Color(245, 247, 250));

        buttonsPanel.add(refreshButton);
        buttonsPanel.add(confirmButton);
        buttonsPanel.add(cancelButton);
        buttonsPanel.add(completeButton);

        resultLabel = new JLabel("Loading sessions...");

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(245, 247, 250));

        bottomPanel.add(buttonsPanel, BorderLayout.NORTH);
        bottomPanel.add(resultLabel, BorderLayout.SOUTH);

        // 5. Add components to the main panel
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // 6. Load initial data
        loadMatchingSuggestions();
        loadSessions();
    }


    // Create the booking form
    private JPanel createBookingPanel() {

        JPanel panel = new JPanel(new GridBagLayout());

        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 235)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Matching suggestion
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Matching suggestion:"), gbc);

        matchComboBox = new JComboBox<>();

        matchComboBox.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                );

                if (value instanceof MatchingResult match) {

                    setText(
                            match.getOffer().getStudent().getFullName()
                                    + " teaches "
                                    + match.getOffer().getSkill().getName()
                                    + " to "
                                    + match.getRequest().getStudent().getFullName()
                    );
                }

                return this;
            }
        });

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        gbc.weightx = 1;
        panel.add(matchComboBox, gbc);

        // Date
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Date (YYYY-MM-DD):"), gbc);

        dateField = new JTextField(10);

        gbc.gridx = 1;
        gbc.gridy = 1;
        panel.add(dateField, gbc);

        // Start time
        gbc.gridx = 2;
        gbc.gridy = 1;
        panel.add(new JLabel("Start (HH:MM):"), gbc);

        startTimeField = new JTextField(6);

        gbc.gridx = 3;
        gbc.gridy = 1;
        panel.add(startTimeField, gbc);

        // End time
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("End (HH:MM):"), gbc);

        endTimeField = new JTextField(6);

        gbc.gridx = 1;
        gbc.gridy = 2;
        panel.add(endTimeField, gbc);

        // Notes
        gbc.gridx = 2;
        gbc.gridy = 2;
        panel.add(new JLabel("Notes:"), gbc);

        notesField = new JTextField(15);

        gbc.gridx = 3;
        gbc.gridy = 2;
        panel.add(notesField, gbc);

        // Book button
        JButton bookButton = new JButton("Book Session");

        bookButton.setBackground(new Color(36, 87, 214));
        bookButton.setForeground(Color.WHITE);
        bookButton.setFocusPainted(false);

        bookButton.addActionListener(e -> bookSession());

        gbc.gridx = 3;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(bookButton, gbc);

        return panel;
    }


    // Load matching suggestions into the combo box
    private void loadMatchingSuggestions() {

        try {

            matchComboBox.removeAllItems();

            List<MatchingResult> matches =
                    matchingService.findMatches();

            for (MatchingResult match : matches) {
                matchComboBox.addItem(match);
            }

            if (matches.isEmpty()) {
                resultLabel.setText(
                        "No matching suggestions available for booking."
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load matching suggestions:\n" + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }


    // Book a session using the selected matching suggestion
    private void bookSession() {

        try {

            MatchingResult selectedMatch =
                    (MatchingResult) matchComboBox.getSelectedItem();

            if (selectedMatch == null) {
                throw new IllegalArgumentException(
                        "Please select a matching suggestion."
                );
            }

            // Convert the text fields into Java date and time objects
            LocalDate date = LocalDate.parse(dateField.getText().trim());

            LocalTime startTime =
                    LocalTime.parse(startTimeField.getText().trim());

            LocalTime endTime =
                    LocalTime.parse(endTimeField.getText().trim());

            String notes = notesField.getText().trim();

            // Call the service to validate and save the session
            int sessionId = sessionService.bookSession(
                    selectedMatch.getOffer(),
                    selectedMatch.getRequest(),
                    date,
                    startTime,
                    endTime,
                    notes
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Session booked successfully!\nSession ID: " + sessionId,
                    "Booking Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            // Clear the form
            dateField.setText("");
            startTimeField.setText("");
            endTimeField.setText("");
            notesField.setText("");

            // Reload the sessions table
            loadSessions();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Booking failed:\n" + e.getMessage(),
                    "Booking Error",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }


    // Load sessions from MySQL and display them
    private void loadSessions() {

        try {

            tableModel.setRowCount(0);

            List<SkillSession> sessions =
                    sessionService.getAllSessions();

            for (SkillSession session : sessions) {

                tableModel.addRow(new Object[]{

                        session.getId(),

                        session.getOffer().getStudent().getFullName(),

                        session.getRequest().getStudent().getFullName(),

                        session.getOffer().getSkill().getName(),

                        session.getSessionDate(),

                        session.getStartTime(),

                        session.getEndTime(),

                        session.getStatus(),

                        session.getNotes()
                });
            }

            resultLabel.setText(
                    "Total sessions: " + sessions.size()
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load sessions:\n" + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }


    // Confirm, cancel or complete the selected session
    private void updateSelectedSession(String action) {

        int selectedRow = sessionsTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a session from the table first.",
                    "No Session Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int sessionId = (int) tableModel.getValueAt(selectedRow, 0);

        try {

            boolean updated = false;

            switch (action) {

                case "CONFIRM":
                    updated = sessionService.confirmSession(sessionId);
                    break;

                case "CANCEL":
                    updated = sessionService.cancelSession(sessionId);
                    break;

                case "COMPLETE":
                    updated = sessionService.completeSession(sessionId);
                    break;
            }

            if (updated) {

                JOptionPane.showMessageDialog(
                        this,
                        "Session status updated successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "This action is not allowed for the current session status.",
                        "Invalid Operation",
                        JOptionPane.WARNING_MESSAGE
                );
            }

            loadSessions();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not update session:\n" + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }
}
