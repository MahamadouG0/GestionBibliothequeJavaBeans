package com.biblio.gui;

import com.biblio.beans.*;
import com.biblio.gestion.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class StatistiquePanel extends JPanel {
    private BibliothequeGUI parent;
    
    // Composants pour les statistiques
    private JLabel lblTotalEtudiants;
    private JLabel lblTotalLivres;
    private JLabel lblEmpruntsEnCours;
    private JLabel lblEmpruntsRetard;
    private JLabel lblPenalitesActives;
    private JLabel lblLivresDisponibles;
    
    // Statistiques avancées
    private JLabel lblTauxOccupation;
    private JLabel lblMoyenneEmprunts;
    private JLabel lblDureeMoyenne;
    private JLabel lblTauxPonctualite;
    
    // Graphique simple
    private JPanel chartPanel;
    
    // Couleurs
    private final Color COULEUR_PRINCIPALE = new Color(41, 128, 185);
    private final Color COULEUR_SECONDAIRE = new Color(52, 73, 94);
    private final Color COULEUR_SUCCES = new Color(46, 204, 113);
    private final Color COULEUR_ATTENTION = new Color(241, 196, 15);
    private final Color COULEUR_DANGER = new Color(231, 76, 60);
    private final Color COULEUR_VIOLET = new Color(155, 89, 182);
    private final Color COULEUR_ORANGE = new Color(230, 126, 34);
    private final Color COULEUR_TURQUOISE = new Color(26, 188, 156);
    
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    public StatistiquePanel(BibliothequeGUI parent) {
        this.parent = parent;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 245));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // En-tête avec titre et date
        add(createHeader(), BorderLayout.NORTH);

        // Panneau central avec les statistiques
        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 0, 15));
        centerPanel.setOpaque(false);
        
        // Cartes de statistiques principales
        centerPanel.add(createMainStatsPanel());
        
        // Statistiques avancées
        centerPanel.add(createAdvancedStatsPanel());
        
        add(centerPanel, BorderLayout.CENTER);
        
        // Panneau du bas avec graphique
        add(createBottomPanel(), BorderLayout.SOUTH);
        
        // Charger les données initiales
        rafraichirStatistiques();
        startAutoRefresh();
    }

    
    
    /**
     * Crée l'en-tête du panneau
     */
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JLabel titleLabel = new JLabel("📊 Statistiques de la bibliothèque");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(COULEUR_SECONDAIRE);

        JLabel dateLabel = new JLabel(dateFormat.format(new Date()));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateLabel.setForeground(Color.GRAY);

        header.add(titleLabel, BorderLayout.WEST);
        header.add(dateLabel, BorderLayout.EAST);

        return header;
    }

    
    private void startAutoRefresh() {
        // Rafraîchir toutes les 30 secondes
        Timer timer = new Timer(30000, e -> rafraichirStatistiques());
        timer.start();
    }
    
    /**
     * Crée le panneau des statistiques principales
     */
    private JPanel createMainStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 15, 15));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Statistiques générales",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 12),
            COULEUR_SECONDAIRE
        ));

        // Création des cartes
        panel.add(createStatCard("👥 Étudiants", "0", COULEUR_PRINCIPALE, 
            "Nombre total d'étudiants inscrits"));
        panel.add(createStatCard("📚 Livres", "0", COULEUR_VIOLET, 
            "Nombre total de livres dans la bibliothèque"));
        panel.add(createStatCard("📋 Emprunts en cours", "0", COULEUR_SUCCES, 
            "Emprunts non retournés"));
        panel.add(createStatCard("⚠️ Emprunts en retard", "0", COULEUR_DANGER, 
            "Emprunts dépassant la date de retour"));
        panel.add(createStatCard("⛔ Pénalités actives", "0", COULEUR_ATTENTION, 
            "Étudiants actuellement pénalisés"));
        panel.add(createStatCard("✅ Livres disponibles", "0", COULEUR_TURQUOISE, 
            "Exemplaires disponibles à l'emprunt"));

        // Récupérer les références des labels
        Component[] components = panel.getComponents();
        int index = 0;
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                JPanel card = (JPanel) comp;
                Component[] cardComponents = card.getComponents();
                for (Component c : cardComponents) {
                    if (c instanceof JLabel && ((JLabel) c).getFont().getSize() == 24) {
                        switch (index) {
                            case 0: lblTotalEtudiants = (JLabel) c; break;
                            case 1: lblTotalLivres = (JLabel) c; break;
                            case 2: lblEmpruntsEnCours = (JLabel) c; break;
                            case 3: lblEmpruntsRetard = (JLabel) c; break;
                            case 4: lblPenalitesActives = (JLabel) c; break;
                            case 5: lblLivresDisponibles = (JLabel) c; break;
                        }
                        index++;
                    }
                }
            }
        }

        return panel;
    }

    /**
     * Crée une carte de statistique
     */
    private JPanel createStatCard(String titre, String valeur, Color couleur, String tooltip) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        card.setToolTipText(tooltip);

        JLabel titreLabel = new JLabel(titre);
        titreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titreLabel.setForeground(Color.GRAY);
        card.add(titreLabel, BorderLayout.NORTH);

        JLabel valeurLabel = new JLabel(valeur);
        valeurLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valeurLabel.setForeground(couleur);
        valeurLabel.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(valeurLabel, BorderLayout.CENTER);

        return card;
    }

    /**
     * Crée le panneau des statistiques avancées
     */
    private JPanel createAdvancedStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 15, 15));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Statistiques avancées",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 12),
            COULEUR_SECONDAIRE
        ));

        panel.add(createAdvancedStatCard("📊 Taux d'occupation", "0%", COULEUR_PRINCIPALE));
        panel.add(createAdvancedStatCard("📚 Moyenne/étudiant", "0", COULEUR_VIOLET));
        panel.add(createAdvancedStatCard("⏱️ Durée moyenne", "0 jours", COULEUR_ORANGE));
        panel.add(createAdvancedStatCard("✅ Taux de ponctualité", "0%", COULEUR_SUCCES));

        // Récupérer les références
        Component[] components = panel.getComponents();
        int index = 0;
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                JPanel card = (JPanel) comp;
                Component[] cardComponents = card.getComponents();
                for (Component c : cardComponents) {
                    if (c instanceof JLabel && ((JLabel) c).getFont().getSize() == 18) {
                        switch (index) {
                            case 0: lblTauxOccupation = (JLabel) c; break;
                            case 1: lblMoyenneEmprunts = (JLabel) c; break;
                            case 2: lblDureeMoyenne = (JLabel) c; break;
                            case 3: lblTauxPonctualite = (JLabel) c; break;
                        }
                        index++;
                    }
                }
            }
        }

        return panel;
    }

    /**
     * Crée une carte de statistique avancée
     */
    private JPanel createAdvancedStatCard(String titre, String valeur, Color couleur) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        JLabel titreLabel = new JLabel(titre);
        titreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        titreLabel.setForeground(Color.GRAY);
        card.add(titreLabel, BorderLayout.NORTH);

        JLabel valeurLabel = new JLabel(valeur);
        valeurLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valeurLabel.setForeground(couleur);
        valeurLabel.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(valeurLabel, BorderLayout.CENTER);

        return card;
    }

    /**
     * Crée le panneau du bas avec le graphique
     */
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                "Distribution des emprunts",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                COULEUR_SECONDAIRE
            ),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        chartPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                dessinerGraphique(g);
            }
        };
        chartPanel.setPreferredSize(new Dimension(600, 150));
        chartPanel.setBackground(Color.WHITE);
        panel.add(chartPanel, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Dessine le graphique de distribution
     */
    private void dessinerGraphique(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        List<EmpruntBean> emprunts = parent.getGestionEmprunt().getListe();
        long enCours = emprunts.stream()
            .filter(e -> e.getDateRetourEffectif() == null && !e.isEstEnRetard())
            .count();
        long enRetard = emprunts.stream()
            .filter(e -> e.getDateRetourEffectif() == null && e.isEstEnRetard())
            .count();
        long termines = emprunts.stream()
            .filter(e -> e.getDateRetourEffectif() != null)
            .count();
        long total = enCours + enRetard + termines;

        if (total == 0) {
            g2.setColor(Color.GRAY);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.drawString("Aucune donnée disponible", 250, 75);
            return;
        }

        int width = getWidth() - 40;
        int height = 80;
        int y = 30;
        int x = 20;

        // Barre pour "En cours"
        int enCoursWidth = (int) ((double) enCours / total * width);
        g2.setColor(COULEUR_SUCCES);
        g2.fillRect(x, y, enCoursWidth, height);
        g2.setColor(Color.BLACK);
        g2.drawString("En cours: " + enCours, x + 5, y + 15);

        // Barre pour "En retard"
        int enRetardWidth = (int) ((double) enRetard / total * width);
        g2.setColor(COULEUR_DANGER);
        g2.fillRect(x + enCoursWidth, y, enRetardWidth, height);
        g2.setColor(Color.BLACK);
        g2.drawString("En retard: " + enRetard, x + enCoursWidth + 5, y + 15);

        // Barre pour "Terminés"
        int terminesWidth = (int) ((double) termines / total * width);
        g2.setColor(COULEUR_PRINCIPALE);
        g2.fillRect(x + enCoursWidth + enRetardWidth, y, terminesWidth, height);
        g2.setColor(Color.BLACK);
        g2.drawString("Terminés: " + termines, x + enCoursWidth + enRetardWidth + 5, y + 15);

        // Légende
        int legendY = y + height + 20;
        g2.setColor(COULEUR_SUCCES);
        g2.fillRect(x, legendY, 15, 15);
        g2.setColor(Color.BLACK);
        g2.drawString("En cours", x + 20, legendY + 12);

        g2.setColor(COULEUR_DANGER);
        g2.fillRect(x + 100, legendY, 15, 15);
        g2.setColor(Color.BLACK);
        g2.drawString("En retard", x + 120, legendY + 12);

        g2.setColor(COULEUR_PRINCIPALE);
        g2.fillRect(x + 200, legendY, 15, 15);
        g2.setColor(Color.BLACK);
        g2.drawString("Terminés", x + 220, legendY + 12);
    }

    /**
     * Rafraîchit toutes les statistiques
     */
    public void rafraichirStatistiques() {
        // Récupérer les données
        List<EtudiantBean> etudiants = parent.getGestionEtudiant().getListe();
        List<LivreBean> livres = parent.getGestionLivre().getListe();
        List<EmpruntBean> emprunts = parent.getGestionEmprunt().getListe();

        // Statistiques de base
        if (lblTotalEtudiants != null) {
            lblTotalEtudiants.setText(String.valueOf(etudiants.size()));
        }
        if (lblTotalLivres != null) {
            lblTotalLivres.setText(String.valueOf(livres.size()));
        }

        // Emprunts en cours
        long empruntsEnCours = emprunts.stream()
            .filter(e -> e.getDateRetourEffectif() == null)
            .count();
        if (lblEmpruntsEnCours != null) {
            lblEmpruntsEnCours.setText(String.valueOf(empruntsEnCours));
        }

        // Emprunts en retard
        long empruntsEnRetard = emprunts.stream()
            .filter(e -> e.getDateRetourEffectif() == null && e.isEstEnRetard())
            .count();
        if (lblEmpruntsRetard != null) {
            lblEmpruntsRetard.setText(String.valueOf(empruntsEnRetard));
        }

        // Pénalités actives
        long penalitesActives = parent.getGestionPenalite().getListe().stream()
            .filter(PenaliteBean::estEnCours)
            .count();
        if (lblPenalitesActives != null) {
            lblPenalitesActives.setText(String.valueOf(penalitesActives));
        }

        // Livres disponibles
        long livresDisponibles = livres.stream()
            .filter(LivreBean::isDisponible)
            .count();
        if (lblLivresDisponibles != null) {
            lblLivresDisponibles.setText(String.valueOf(livresDisponibles));
        }

        // Statistiques avancées
        if (lblTauxOccupation != null) {
            double tauxOccupation = livres.isEmpty() ? 0 : 
                (double) (livres.size() - livresDisponibles) / livres.size() * 100;
            lblTauxOccupation.setText(String.format("%.1f%%", tauxOccupation));
        }

        if (lblMoyenneEmprunts != null) {
            double moyenne = etudiants.isEmpty() ? 0 : 
                (double) emprunts.stream().filter(e -> e.getDateRetourEffectif() != null).count() / etudiants.size();
            lblMoyenneEmprunts.setText(String.format("%.2f", moyenne));
        }

        if (lblDureeMoyenne != null) {
            double dureeMoyenne = emprunts.stream()
                .filter(e -> e.getDateRetourEffectif() != null)
                .mapToLong(e -> e.getDateRetourEffectif().getTime() - e.getDateEmprunt().getTime())
                .average()
                .orElse(0) / (1000 * 60 * 60 * 24);
            lblDureeMoyenne.setText(String.format("%.1f jours", dureeMoyenne));
        }

        if (lblTauxPonctualite != null) {
            long totalRetours = emprunts.stream().filter(e -> e.getDateRetourEffectif() != null).count();
            long retards = emprunts.stream()
                .filter(e -> e.getDateRetourEffectif() != null && e.isEstEnRetard())
                .count();
            double tauxPonctualite = totalRetours == 0 ? 100 : 
                (double) (totalRetours - retards) / totalRetours * 100;
            lblTauxPonctualite.setText(String.format("%.1f%%", tauxPonctualite));
        }

        // Redessiner le graphique
        if (chartPanel != null) {
            chartPanel.repaint();
        }
    }

    /**
     * Met à jour l'en-tête avec la date courante
     */
    public void mettreAJourDate() {
        Component[] components = getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                JPanel header = (JPanel) comp;
                Component[] headerComponents = header.getComponents();
                for (Component c : headerComponents) {
                    if (c instanceof JLabel && ((JLabel) c).getText().contains(":")) {
                        ((JLabel) c).setText(dateFormat.format(new Date()));
                    }
                }
            }
        }
    }
}