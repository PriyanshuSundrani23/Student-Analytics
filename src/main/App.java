package main;

import ui.LoginFrame;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        // Enforce robust Windows execution loops completely decoupling from visual print mappings shifting seamlessly into interactive memory threading boundaries

        SwingUtilities.invokeLater(() -> {
            try {
                // Implements native aesthetics avoiding messy outdated metal fallback schemas securely mapping parameters explicitly.
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            // Starts execution thread
            new LoginFrame().setVisible(true);
        });
    }
}
