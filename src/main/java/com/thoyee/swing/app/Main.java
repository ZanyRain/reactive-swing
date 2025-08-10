package com.thoyee.swing.app;

import com.formdev.flatlaf.FlatIntelliJLaf;
import com.thoyee.swing.app.ui.MainFrame;
import org.greenrobot.eventbus.EventBus;

import javax.swing.*;

public class Main {
    private static final EventBus eventBus = EventBus.builder()
            .build();

    public static void main(String[] args) {

        FlatIntelliJLaf.setup();
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame(eventBus);
            mainFrame.setLocationRelativeTo(null);
            mainFrame.setVisible(true);
        });
    }
}
