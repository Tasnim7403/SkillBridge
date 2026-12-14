package tn.skillbridge.ui;

import javax.swing.*;
import java.awt.*;

public class ModulePanel extends JPanel {
    public ModulePanel(String title, String description) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel heading = new JLabel(title);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 26f));

        JLabel info = new JLabel(description);
        info.setFont(info.getFont().deriveFont(15f));

        add(heading, BorderLayout.NORTH);
        add(info, BorderLayout.CENTER);
    }
}
