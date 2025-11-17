package com.bank.ui;

import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicPopupMenuUI;

/**
 * Custom PopupMenu UI to fix dropdown spacing issues
 * Removes excessive padding from popup menu container
 */
public class CompactPopupMenuUI extends BasicPopupMenuUI {

    @Override
    public void installDefaults() {
        super.installDefaults();
        // Remove all padding - text should be flush with borders
        popupMenu.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        Dimension d = super.getPreferredSize(c);
        return d;
    }
}

