package com.bank.ui;

import java.awt.Dimension;

import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicMenuUI;

/**
 * Custom Menu UI for JMenu (parent menu items in menu bar)
 * Forces menu height to 22px for compact appearance
 */
public class CompactMenuUI extends BasicMenuUI {

    @Override
    public Dimension getPreferredSize(JComponent c) {
        Dimension d = super.getPreferredSize(c);
        d.height = 22; // Chiều cao chuẩn cho menu cha
        return d;
    }
}

