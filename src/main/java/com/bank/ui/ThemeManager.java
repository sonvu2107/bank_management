package com.bank.ui;

import java.awt.Color;

import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;

/**
 * Theme Manager for Dark Mode and Light Mode switching
 */
public class ThemeManager {
    public enum ThemeMode {
        LIGHT,
        DARK
    }
    
    private static ThemeMode currentTheme = ThemeMode.LIGHT;
    
    public static ThemeMode getCurrentTheme() {
        return currentTheme;
    }
    
    public static void setTheme(ThemeMode theme) {
        currentTheme = theme;
        applyTheme(theme);
    }
    
    public static void toggleTheme() {
        setTheme(currentTheme == ThemeMode.LIGHT ? ThemeMode.DARK : ThemeMode.LIGHT);
    }
    
    private static void applyTheme(ThemeMode theme) {
        UIDefaults defaults = UIManager.getLookAndFeelDefaults();
        
        if (theme == ThemeMode.DARK) {
            // Dark theme colors
            defaults.put("Panel.background", new ColorUIResource(45, 45, 48));
            defaults.put("Label.foreground", new ColorUIResource(255, 255, 255));
            defaults.put("Button.background", new ColorUIResource(60, 60, 63));
            defaults.put("Button.foreground", new ColorUIResource(255, 255, 255));
            defaults.put("TextField.background", new ColorUIResource(37, 37, 38));
            defaults.put("TextField.foreground", new ColorUIResource(255, 255, 255));
            defaults.put("TextArea.background", new ColorUIResource(37, 37, 38));
            defaults.put("TextArea.foreground", new ColorUIResource(255, 255, 255));
            defaults.put("PasswordField.background", new ColorUIResource(37, 37, 38));
            defaults.put("PasswordField.foreground", new ColorUIResource(255, 255, 255));
            defaults.put("Table.background", new ColorUIResource(30, 30, 30));
            defaults.put("Table.foreground", new ColorUIResource(255, 255, 255));
            defaults.put("TableHeader.background", new ColorUIResource(51, 51, 51));
            defaults.put("TableHeader.foreground", new ColorUIResource(255, 255, 255));
            defaults.put("Table.gridColor", new ColorUIResource(70, 70, 70));
            defaults.put("MenuBar.background", new ColorUIResource(51, 51, 51));
            defaults.put("MenuBar.foreground", new ColorUIResource(255, 255, 255));
            defaults.put("Menu.background", new ColorUIResource(45, 45, 48));
            defaults.put("Menu.foreground", new ColorUIResource(255, 255, 255));
            defaults.put("MenuItem.background", new ColorUIResource(45, 45, 48));
            defaults.put("MenuItem.foreground", new ColorUIResource(255, 255, 255));
            defaults.put("ComboBox.background", new ColorUIResource(37, 37, 38));
            defaults.put("ComboBox.foreground", new ColorUIResource(255, 255, 255));
            defaults.put("ScrollPane.background", new ColorUIResource(45, 45, 48));
            defaults.put("TabbedPane.background", new ColorUIResource(45, 45, 48));
            defaults.put("TabbedPane.foreground", new ColorUIResource(255, 255, 255));
            defaults.put("TabbedPane.selected", new ColorUIResource(60, 60, 63));
            defaults.put("TabbedPane.unselectedBackground", new ColorUIResource(45, 45, 48));
            defaults.put("TitledBorder.titleColor", new ColorUIResource(255, 255, 255));
            defaults.put("Dialog.background", new ColorUIResource(45, 45, 48));
            defaults.put("Dialog.foreground", new ColorUIResource(255, 255, 255));
            defaults.put("OptionPane.background", new ColorUIResource(45, 45, 48));
            defaults.put("OptionPane.foreground", new ColorUIResource(255, 255, 255));
            defaults.put("OptionPane.messageForeground", new ColorUIResource(255, 255, 255));
            defaults.put("ToolTip.background", new ColorUIResource(60, 60, 63));
            defaults.put("ToolTip.foreground", new ColorUIResource(255, 255, 255));
            defaults.put("Separator.foreground", new ColorUIResource(70, 70, 70));
            defaults.put("PopupMenu.background", new ColorUIResource(45, 45, 48));
            defaults.put("PopupMenu.foreground", new ColorUIResource(255, 255, 255));
            defaults.put("CheckBox.background", new ColorUIResource(45, 45, 48));
            defaults.put("CheckBox.foreground", new ColorUIResource(255, 255, 255));
            defaults.put("RadioButton.background", new ColorUIResource(45, 45, 48));
            defaults.put("RadioButton.foreground", new ColorUIResource(255, 255, 255));
        } else {
            // Light theme colors (default)
            defaults.put("Panel.background", new ColorUIResource(Color.WHITE));
            defaults.put("Label.foreground", new ColorUIResource(Color.BLACK));
            defaults.put("Button.background", new ColorUIResource(238, 238, 238));
            defaults.put("Button.foreground", new ColorUIResource(Color.BLACK));
            defaults.put("TextField.background", new ColorUIResource(Color.WHITE));
            defaults.put("TextField.foreground", new ColorUIResource(Color.BLACK));
            defaults.put("TextArea.background", new ColorUIResource(Color.WHITE));
            defaults.put("TextArea.foreground", new ColorUIResource(Color.BLACK));
            defaults.put("PasswordField.background", new ColorUIResource(Color.WHITE));
            defaults.put("PasswordField.foreground", new ColorUIResource(Color.BLACK));
            defaults.put("Table.background", new ColorUIResource(Color.WHITE));
            defaults.put("Table.foreground", new ColorUIResource(Color.BLACK));
            defaults.put("TableHeader.background", new ColorUIResource(238, 238, 238));
            defaults.put("TableHeader.foreground", new ColorUIResource(Color.BLACK));
            defaults.put("Table.gridColor", new ColorUIResource(217, 217, 217));
            defaults.put("MenuBar.background", new ColorUIResource(238, 238, 238));
            defaults.put("MenuBar.foreground", new ColorUIResource(Color.BLACK));
            defaults.put("Menu.background", new ColorUIResource(238, 238, 238));
            defaults.put("Menu.foreground", new ColorUIResource(Color.BLACK));
            defaults.put("MenuItem.background", new ColorUIResource(238, 238, 238));
            defaults.put("MenuItem.foreground", new ColorUIResource(Color.BLACK));
            defaults.put("ComboBox.background", new ColorUIResource(Color.WHITE));
            defaults.put("ComboBox.foreground", new ColorUIResource(Color.BLACK));
            defaults.put("ScrollPane.background", new ColorUIResource(Color.WHITE));
            defaults.put("TabbedPane.background", new ColorUIResource(Color.WHITE));
            defaults.put("TabbedPane.foreground", new ColorUIResource(Color.BLACK));
            defaults.put("TabbedPane.selected", new ColorUIResource(238, 238, 238));
            defaults.put("TabbedPane.unselectedBackground", new ColorUIResource(Color.WHITE));
            defaults.put("TitledBorder.titleColor", new ColorUIResource(Color.BLACK));
            defaults.put("Dialog.background", new ColorUIResource(Color.WHITE));
            defaults.put("Dialog.foreground", new ColorUIResource(Color.BLACK));
            defaults.put("OptionPane.background", new ColorUIResource(Color.WHITE));
            defaults.put("OptionPane.foreground", new ColorUIResource(Color.BLACK));
            defaults.put("OptionPane.messageForeground", new ColorUIResource(Color.BLACK));
            defaults.put("ToolTip.background", new ColorUIResource(255, 255, 220));
            defaults.put("ToolTip.foreground", new ColorUIResource(Color.BLACK));
            defaults.put("Separator.foreground", new ColorUIResource(217, 217, 217));
            defaults.put("PopupMenu.background", new ColorUIResource(238, 238, 238));
            defaults.put("PopupMenu.foreground", new ColorUIResource(Color.BLACK));
            defaults.put("CheckBox.background", new ColorUIResource(Color.WHITE));
            defaults.put("CheckBox.foreground", new ColorUIResource(Color.BLACK));
            defaults.put("RadioButton.background", new ColorUIResource(Color.WHITE));
            defaults.put("RadioButton.foreground", new ColorUIResource(Color.BLACK));
        }
        
        // Update all windows
        javax.swing.SwingUtilities.invokeLater(() -> {
            for (java.awt.Window window : java.awt.Window.getWindows()) {
                javax.swing.SwingUtilities.updateComponentTreeUI(window);
            }
        });
    }
}

