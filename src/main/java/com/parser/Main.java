package com.parser;

import com.formdev.flatlaf.FlatDarkLaf;
import com.parser.ui.ParserGUI;

import javax.swing.*;

public class Main {

    // Запуск приложения с темной темой FlatDarkLaf
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new ParserGUI().setVisible(true);
        });
    }
}
