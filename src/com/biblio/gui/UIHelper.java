package com.biblio.gui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;

public class UIHelper {

    // Couleurs
    public static final Color SIDEBAR_BG = new Color(45, 45, 45);
    public static final Color SIDEBAR_BUTTON_BG = new Color(60, 60, 60);
    public static final Color SIDEBAR_BUTTON_HOVER = new Color(80, 80, 80);
    public static final Color ACCENT_COLOR = new Color(70, 130, 180); // Bleu acier
    public static final Color ACCENT_HOVER = new Color(100, 160, 210);
    public static final Color DANGER_COLOR = new Color(180, 70, 70);
    public static final Color DANGER_HOVER = new Color(210, 100, 100);
    public static final Color CONTENT_BG = new Color(245, 245, 245);
    public static final Color TABLE_HEADER_BG = new Color(220, 220, 220);
    public static final Color TABLE_ODD_ROW = Color.WHITE;
    public static final Color TABLE_EVEN_ROW = new Color(240, 240, 240);
    public static final Color TABLE_SELECTION_BG = new Color(200, 220, 240);

    // Polices
    public static final Font DEFAULT_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 14);

    /**
     * Applique le style global à l'application (look and feel système, puis personnalisations)
     */
    public static void applyGlobalStyles() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Personnalisation des couleurs par défaut (optionnel)
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.selectionBackground", TABLE_SELECTION_BG);
        UIManager.put("Table.gridColor", new Color(200, 200, 200));
        UIManager.put("TableHeader.background", TABLE_HEADER_BG);
        UIManager.put("TableHeader.font", HEADER_FONT);
        UIManager.put("Button.background", ACCENT_COLOR);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.font", DEFAULT_FONT);
        UIManager.put("Label.font", DEFAULT_FONT);
        UIManager.put("TextField.font", DEFAULT_FONT);
        UIManager.put("ComboBox.font", DEFAULT_FONT);
        // On peut ajouter d'autres personnalisations
    }

    /**
     * Crée un bouton stylisé pour la sidebar
     */
    public static JButton createSidebarButton(String text, String icon) {
        JButton btn = new JButton(icon + " " + text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btn.setBackground(SIDEBAR_BUTTON_BG);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setBorder(new EmptyBorder(0, 15, 0, 0));
        // Effet de survol
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(SIDEBAR_BUTTON_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(SIDEBAR_BUTTON_BG);
            }
        });
        return btn;
    }

    /**
     * Crée un bouton d'action (Ajouter, Modifier, etc.)
     */
    public static JButton createActionButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(ACCENT_COLOR);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(DEFAULT_FONT);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(ACCENT_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(ACCENT_COLOR);
            }
        });
        return btn;
    }

    /**
     * Crée un bouton de suppression/danger
     */
    public static JButton createDangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(DANGER_COLOR);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(DEFAULT_FONT);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(DANGER_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(DANGER_COLOR);
            }
        });
        return btn;
    }

    /**
     * Applique un style de table avec couleurs alternées
     */
    public static void styleTable(JTable table) {
        table.setFont(DEFAULT_FONT);
        table.setRowHeight(25);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(TABLE_SELECTION_BG);
        // Couleurs alternées
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(TABLE_ODD_ROW);
                    } else {
                        c.setBackground(TABLE_EVEN_ROW);
                    }
                } else {
                    c.setBackground(TABLE_SELECTION_BG);
                }
                return c;
            }
        });
    }
}