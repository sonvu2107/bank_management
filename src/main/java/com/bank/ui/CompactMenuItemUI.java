package com.bank.ui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Insets;
import java.awt.Rectangle;

import javax.swing.JComponent;
import javax.swing.JMenuItem;
import javax.swing.plaf.basic.BasicMenuItemUI;

/**
 * Custom MenuItem UI to fix menu dropdown spacing issues on Windows LAF
 * Forces menu item height to 22px and removes excessive left margin
 */
public class CompactMenuItemUI extends BasicMenuItemUI {
    
    @Override
    protected void installDefaults() {
        super.installDefaults();
        
        // Minimize all gaps and offsets that cause right-shifting
        defaultTextIconGap = 2;
        
        // Force minimal margin (top, left, bottom, right)
        if (menuItem != null) {
            menuItem.setMargin(new Insets(0, 0, 0, 0));
        }
    }

    @Override
    protected void paintText(Graphics g, JMenuItem menuItem, Rectangle textRect, String text) {
        // Force text to start at minimal left position (flush with border)
        textRect.x = 4; // Minimal padding (4px) for readability
        super.paintText(g, menuItem, textRect, text);
    }
    
    @Override
    public Dimension getPreferredSize(JComponent c) {
        Dimension d = super.getPreferredSize(c);
        d.height = 22; // Force height to 22px
        // Reduce width padding - make menu more compact
        if (c instanceof JMenuItem) {
            JMenuItem item = (JMenuItem) c;
            // Reduce width by removing excessive padding
            d.width = Math.max(d.width - 20, item.getText().length() * 7 + 8);
        }
        return d;
    }
}

