package tn.skillbridge.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    public MainFrame() {
        setTitle("SkillBridge");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        // One shared application window; each module is a separate CardLayout card.
        contentPanel.add(new DashboardPanel(), "DASHBOARD");
        contentPanel.add(new StudentPanel(), "STUDENTS");
        contentPanel.add(new SkillsPanel(), "SKILLS");
        contentPanel.add(new OffersPanel(), "OFFERS");
        contentPanel.add(new RequestsPanel(), "REQUESTS");
        contentPanel.add(new MatchingPanel(), "MATCHING");
        contentPanel.add(new SessionsPanel(), "SESSIONS");
        contentPanel.add(new EvaluationsPanel(), "EVALUATIONS");

        JPanel navigation = new JPanel(new GridLayout(0, 1, 5, 5));
        navigation.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        addNavigationButton(navigation, "Dashboard", "DASHBOARD");
        addNavigationButton(navigation, "Students", "STUDENTS");
        addNavigationButton(navigation, "Skills", "SKILLS");
        addNavigationButton(navigation, "Offers", "OFFERS");
        addNavigationButton(navigation, "Requests", "REQUESTS");
        addNavigationButton(navigation, "Matching", "MATCHING");
        addNavigationButton(navigation, "Sessions", "SESSIONS");
        addNavigationButton(navigation, "Evaluations", "EVALUATIONS");

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(190, 0));
        JLabel logo = new JLabel("  SkillBridge", SwingConstants.CENTER);
        logo.setBorder(BorderFactory.createEmptyBorder(18, 5, 18, 5));
        logo.setFont(logo.getFont().deriveFont(Font.BOLD, 20f));
        sidebar.add(logo, BorderLayout.NORTH);
        sidebar.add(navigation, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
        showPage("DASHBOARD");
    }

    private void addNavigationButton(JPanel panel, String label, String cardName) {
        JButton button = new JButton(label);
        button.addActionListener(e -> showPage(cardName));
        panel.add(button);
    }

    public void showPage(String cardName) {
        cardLayout.show(contentPanel, cardName);
    }
}
