package com.example.recursivelister;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public class Main {
    public static void main(String[] args) {
        // Try to use Nimbus look and feel for a nicer UI
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException e) {
            // Fallback silently to default LAF
        }

        SwingUtilities.invokeLater(() -> {
            RecursiveListerFrame frame = new RecursiveListerFrame();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
