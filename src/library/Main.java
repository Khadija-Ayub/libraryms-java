package library;

import library.ui.MainFrame;
import library.util.UIConstants;

import javax.swing.*;

/**
 * Entry point for LibraryMS Desktop Application.
 *
 * Run this class to launch the application.
 * All data is saved automatically in the /data folder.
 */
public class Main {

    public static void main(String[] args) {
        // Use system look and feel as base, then apply our custom styles
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // Fall back to default
        }

        // Global UI defaults
        UIManager.put("OptionPane.background",            UIConstants.BG_CARD);
        UIManager.put("Panel.background",                 UIConstants.BG_CARD);
        UIManager.put("OptionPane.messageForeground",     UIConstants.TEXT_PRIMARY);
        UIManager.put("Button.background",                UIConstants.BG_INPUT);
        UIManager.put("Button.foreground",                UIConstants.TEXT_PRIMARY);
        UIManager.put("TextField.background",             UIConstants.BG_INPUT);
        UIManager.put("TextField.foreground",             UIConstants.TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground",        UIConstants.TEXT_PRIMARY);
        UIManager.put("ComboBox.background",              UIConstants.BG_INPUT);
        UIManager.put("ComboBox.foreground",              UIConstants.TEXT_PRIMARY);

        // Launch on the Event Dispatch Thread (Swing thread safety)
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
