package com.biblio.gui;

import com.biblio.beans.StatistiqueBean;
import com.biblio.beans.EmpruntBean;
import com.biblio.beans.LivreBean;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class StatistiquePanel extends JPanel {
    private BibliothequeGUI parent;
    private JLabel lblEtudiants;
    private JLabel lblLivres;
    private JLabel lblEmprunts;
    private JLabel lblPenalites;
    private JLabel lblLivresDisponibles;
    private JLabel lblTauxOccupation;
    private JProgressBar progressBar;
    
    private static final Color COULEUR_PRINCIPALE = new Color(26, 188, 156);     // Turquoise
    private static final Color COULEUR_SECONDAIRE = new Color(52, 73, 94);

    public StatistiquePanel(BibliothequeGUI parent) {
        this.parent = parent;
        setLayout(new BorderLayout());
        setBackground(new Color(236, 240, 241));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("📊 Tableau de Bord Statistique");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(COULEUR_SECONDAIRE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Panneau principal avec grille
        JPanel statsGrid = new JPanel(new GridLayout(2, 3, 15, 15));
        statsGrid.setBackground(new Color(236, 240, 241));
        statsGrid.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Cartes de statistiques
        statsGrid.add(createStatCard("👥 Étudiants", "0", COULEUR_PRINCIPALE));
        statsGrid.add(createStatCard("📚 Livres", "0", new Color(52, 152, 219)));
        statsGrid.add(createStatCard("📋 Emprunts en cours", "0", new Color(241, 196, 15)));
        statsGrid.add(createStatCard("⚠️ Pénalités actives", "0", new Color(231, 76, 60)));
        statsGrid.add(createStatCard("✅ Livres disponibles", "0", new Color(46, 204, 113)));
        statsGrid.add(createStatCard("📊 Taux d'occupation", "0%", new Color(155, 89, 182)));

        add(statsGrid, BorderLayout.CENTER);

        // Panneau des graphiques simples
        JPanel chartPanel = createChartPanel();
        add(chartPanel, BorderLayout.SOUTH);

        // Récupérer les labels pour mise à jour
        Component[] components = ((JPanel)statsGrid.getComponent(0)).getComponents();
        for (Component comp : components) {
            if (comp instanceof JLabel) {
                JLabel label = (JLabel) comp;
                String text = label.getText();
                if (text.startsWith("0") && label.getFont().getSize() > 20) {
                    switch (label.getParent().getName()) {
                        case "👥 Étudiants": lblEtudiants = label; break;
                        case "📚 Livres": lblLivres = label; break;
                        case "📋 Emprunts en cours": lblEmprunts = label; break;
                        case "⚠️ Pénalités actives": lblPenalites = label; break;
                        case "✅ Livres disponibles": lblLivresDisponibles = label; break;
                        case "📊 Taux d'occupation": lblTauxOccupation = label; break;
                    }
                }
            }
        }

        // Bouton d'actualisation
        JButton btnActualiser = createStyledButton("🔄 Actualiser les statistiques", COULEUR_PRINCIPALE);
        btnActualiser.addActionListener(e -> chargerStatistiques());
        add(btnActualiser, BorderLayout.SOUTH);

        chargerStatistiques();
    }

    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setName(title);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(Color.GRAY);
        card.add(titleLabel, BorderLayout.NORTH);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(valueLabel, BorderLayout.CENTER);

        // Petit indicateur de couleur
        JPanel colorBar = new JPanel();
        colorBar.setBackground(color);
        colorBar.setPreferredSize(new Dimension(0, 5));
        card.add(colorBar, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createChartPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Distribution des emprunts"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Barre de progression personnalisée
        JPanel progressPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        progressPanel.setBackground(Color.WHITE);

        progressPanel.add(createProgressBar("En cours", COULEUR_PRINCIPALE, 0));
        progressPanel.add(createProgressBar("En retard", new Color(231, 76, 60), 0));
        progressPanel.add(createProgressBar("Terminés", new Color(46, 204, 113), 0));

        panel.add(progressPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createProgressBar(String label, Color color, int percentage) {
        JPanel panel = new JPanel(new BorderLayout(5, 0));
        panel.setBackground(Color.WHITE);

        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(labelComp, BorderLayout.WEST);

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(percentage);
        bar.setStringPainted(true);
        bar.setForeground(color);
        bar.setBackground(new Color(240, 240, 240));
        bar.setFont(new Font("Segoe UI", Font.BOLD, 10));
        panel.add(bar, BorderLayout.CENTER);

        return panel;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(200, 40));
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor);
            }
        });
        
        return btn;
    }

    private void chargerStatistiques() {
        StatistiqueBean stats = parent.getGestionStatistique().calculerStatistiques();
        
        if (lblEtudiants != null) lblEtudiants.setText(String.valueOf(stats.getTotalEtudiants()));
        if (lblLivres != null) lblLivres.setText(String.valueOf(stats.getTotalLivres()));
        if (lblEmprunts != null) lblEmprunts.setText(String.valueOf(stats.getTotalEmpruntsEnCours()));
        if (lblPenalites != null) lblPenalites.setText(String.valueOf(stats.getTotalPenalitesActives()));

        // Calculs supplémentaires
        int livresDisponibles = (int) parent.getGestionLivre().getListe().stream()
            .filter(LivreBean::isDisponible)
            .count();
        if (lblLivresDisponibles != null) {
            lblLivresDisponibles.setText(String.valueOf(livresDisponibles));
        }

        if (stats.getTotalLivres() > 0) {
            int tauxOccupation = 100 - (livresDisponibles * 100 / stats.getTotalLivres());
            if (lblTauxOccupation != null) {
                lblTauxOccupation.setText(tauxOccupation + "%");
            }
        }

        // Mise à jour des barres de progression
        updateProgressBars();
    }

    private void updateProgressBars() {
        List<EmpruntBean> emprunts = parent.getGestionEmprunt().getListe();
        if (emprunts.isEmpty()) return;

        long total = emprunts.size();
        long enCours = emprunts.stream()
            .filter(e -> e.getDateRetourEffectif() == null && !e.isEstEnRetard())
            .count();
        long enRetard = emprunts.stream()
            .filter(e -> e.getDateRetourEffectif() == null && e.isEstEnRetard())
            .count();
        long termines = emprunts.stream()
            .filter(e -> e.getDateRetourEffectif() != null)
            .count();

        // Mettre à jour les barres (à adapter selon comment vous les récupérez)
        Component[] components = ((JPanel)getComponent(1)).getComponents();
        // Logique de mise à jour des barres...
    }
}