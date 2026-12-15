package com.grocery.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

/** Common colours and fonts so every screen looks the same. */
public final class UITheme {
    public static final Color PRIMARY    = new Color(27, 127, 75);
    public static final Color PRIMARY_DK = new Color(18, 92, 54);
    public static final Color ACCENT     = new Color(243, 156, 18);
    public static final Color DANGER     = new Color(192, 57, 43);
    public static final Color BG         = new Color(244, 247, 245);
    public static final Color SIDEBAR    = new Color(33, 47, 61);
    public static final Font  TITLE  = new Font("DejaVu Sans", Font.BOLD, 20);
    public static final Font  LABEL  = new Font("DejaVu Sans", Font.PLAIN, 13);
    public static final Font  BOLD   = new Font("DejaVu Sans", Font.BOLD, 13);

    private UITheme() { }

    public static JButton button(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(BOLD);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static void styleTable(JTable t) {
        t.setRowHeight(26);
        t.setFont(LABEL);
        t.setGridColor(new Color(220, 226, 222));
        t.setSelectionBackground(new Color(200, 235, 214));
        t.setSelectionForeground(Color.BLACK);
        JTableHeader h = t.getTableHeader();
        h.setFont(BOLD);
        h.setBackground(PRIMARY);
        h.setForeground(Color.WHITE);
        h.setReorderingAllowed(false);
    }
}
