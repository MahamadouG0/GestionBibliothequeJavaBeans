package com.biblio.gui;

import com.biblio.beans.*;
import com.biblio.gestion.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.table.DefaultTableCellRenderer;

public class DashboardPanel extends JPanel {
    private BibliothequeGUI parent;
    private JLabel lblDate;
    private JLabel timeLabel;
    private JPanel statsGrid;
    private JPanel alertPanel;
    private Timer refreshTimer;
    private List<StatCard> statCards = new java.util.ArrayList<>();
    
    // Couleurs
    private final Color COULEUR_PRINCIPALE = new Color(41, 128, 185);
    private final Color COULEUR_PRINCIPALE_FONCE = new Color(31, 97, 144);
    private final Color COULEUR_SECONDAIRE = new Color(52, 73, 94);
    private final Color COULEUR_SUCCES = new Color(46, 204, 113);
    private final Color COULEUR_SUCCES_FONCE = new Color(39, 174, 96);
    private final Color COULEUR_ATTENTION = new Color(241, 196, 15);
    private final Color COULEUR_ATTENTION_FONCE = new Color(243, 156, 18);
    private final Color COULEUR_DANGER = new Color(231, 76, 60);
    private final Color COULEUR_DANGER_FONCE = new Color(192, 57, 43);
    private final Color COULEUR_VIOLET = new Color(155, 89, 182);
    private final Color COULEUR_ORANGE = new Color(230, 126, 34);
    private final Color COULEUR_TURQUOISE = new Color(26, 188, 156);
    private final Color COULEUR_FOND = new Color(245, 245, 245);
    private final Color COULEUR_TEXTE_SOMBRE = new Color(52, 73, 94);
    
    private SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE dd MMMM yyyy");
    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");

    public DashboardPanel(BibliothequeGUI parent) {
        this.parent = parent;
        setLayout(new BorderLayout(15, 15));
        setBackground(COULEUR_FOND);
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        initUI();
        startAutoRefresh();
        rafraichirDonnees();

        // Rafraîchissement initial
        rafraichirDonnees();
    }

    private void initUI() {
        // En-tête avec date et heure
        add(createHeader(), BorderLayout.NORTH);

        // Panneau central avec grille de statistiques
        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setOpaque(false);
        
        centerPanel.setPreferredSize(new Dimension(800, 350)); // Taille minimale
        
        statsGrid = createStatsGrid();
        centerPanel.add(statsGrid, BorderLayout.CENTER);
        
        // Panneau d'alertes à droite
        alertPanel = createAlertPanel();
        JPanel rightPanel = new JPanel(new BorderLayout(0, 15));
        rightPanel.setOpaque(false);
        rightPanel.setPreferredSize(new Dimension(380, 0));
        rightPanel.add(alertPanel, BorderLayout.CENTER);
        rightPanel.add(createQuickStats(), BorderLayout.SOUTH);
        
        centerPanel.add(rightPanel, BorderLayout.EAST);
        add(centerPanel, BorderLayout.CENTER);

        // Panneau du bas avec onglets
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(Color.WHITE);
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabbedPane.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        tabbedPane.addTab("📊 Distribution", createChartPanel());
        tabbedPane.addTab("📈 Tendances", createTrendsPanel());
        tabbedPane.addTab("🏆 Top livres", createPopularBooksPanel());
        tabbedPane.addTab("📅 Performance", createMonthlyPerformance());
        tabbedPane.addTab("⚙️ Statistiques", createAdvancedStats());
        tabbedPane.addTab("⚡ Actions", createQuickActionsPanel());

        add(tabbedPane, BorderLayout.SOUTH);
        

    }
private void startAutoRefresh() {
    // Timer pour l'horloge (chaque seconde)
    Timer clockTimer = new Timer(1000, e -> mettreAJourDate());
    clockTimer.start();

    // Timer pour les données (toutes les 30 secondes)
    refreshTimer = new Timer(30000, e -> rafraichirDonnees());
    refreshTimer.start();
}
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JLabel welcomeLabel = new JLabel("🏠 Tableau de Bord");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcomeLabel.setForeground(COULEUR_TEXTE_SOMBRE);

        JPanel dateTimePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        dateTimePanel.setOpaque(false);
        
        lblDate = new JLabel();
        lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblDate.setForeground(Color.GRAY);
        
        timeLabel = new JLabel();
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        timeLabel.setForeground(COULEUR_PRINCIPALE);
        
        JButton refreshBtn = new JButton("🔄");
        refreshBtn.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        refreshBtn.setBackground(COULEUR_PRINCIPALE);
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setBorderPainted(false);
        refreshBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshBtn.setPreferredSize(new Dimension(40, 40));
        refreshBtn.setToolTipText("Rafraîchir les données");
        refreshBtn.addActionListener(e -> rafraichirComplet());
        
        refreshBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                refreshBtn.setBackground(COULEUR_PRINCIPALE_FONCE);
            }
            public void mouseExited(MouseEvent e) {
                refreshBtn.setBackground(COULEUR_PRINCIPALE);
            }
        });
        
        dateTimePanel.add(lblDate);
        dateTimePanel.add(new JLabel("|"));
        dateTimePanel.add(timeLabel);
        dateTimePanel.add(refreshBtn);

        header.add(welcomeLabel, BorderLayout.WEST);
        header.add(dateTimePanel, BorderLayout.EAST);

        return header;
    }

    private void mettreAJourDate() {
        Date now = new Date();
        lblDate.setText(dateFormat.format(now));
        timeLabel.setText(timeFormat.format(now));
    }

private JPanel createStatsGrid() {
    JPanel grid = new JPanel(new GridLayout(2, 3, 15, 15));
    grid.setOpaque(false);
    statCards.clear();

    // Récupérer les statistiques
    StatistiqueBean stats = parent.getGestionStatistique().calculerStatistiques();
    
    int nbEtudiants = stats.getTotalEtudiants();
    int nbLivres = stats.getTotalLivres();
    long nbEmpruntsEnCours = stats.getTotalEmpruntsEnCours();
    long nbRetards = stats.getEmpruntsEnRetard();
    long nbPenalitesActives = stats.getTotalPenalitesActives();
    long nbLivresDisponibles = stats.getLivresDisponibles();

    // Création des cartes avec les titres complets
    StatCard card1 = createStatCard("👥 Étudiants", nbEtudiants, COULEUR_PRINCIPALE, 
        "Inscrits", "Voir la liste des étudiants", this::afficherListeEtudiants);
    
    StatCard card2 = createStatCard("📚 Livres", nbLivres, COULEUR_VIOLET, 
        "Dans la bibliothèque", "Voir le catalogue", this::afficherListeLivres);
    
    StatCard card3 = createStatCard("📋 Emprunts", nbEmpruntsEnCours, COULEUR_SUCCES, 
        "En cours", "Voir tous les emprunts", this::afficherListeEmprunts);

    StatCard card4 = createStatCard("⚠️ Retards", nbRetards, COULEUR_DANGER, 
        "À traiter", "Voir les retards", this::afficherListeRetards);

    StatCard card5 = createStatCard("⛔ Pénalités", nbPenalitesActives, COULEUR_ATTENTION, 
        "Actives", "Voir les pénalités", this::afficherListePenalites);

    StatCard card6 = createStatCard("✅ Disponibles", nbLivresDisponibles, COULEUR_TURQUOISE, 
        "Livres", "Livres disponibles", this::afficherListeDisponibles);

    // Ajout des cartes à la grille
    grid.add(card1);
    grid.add(card2);
    grid.add(card3);
    grid.add(card4);
    grid.add(card5);
    grid.add(card6);

    // Stocker les cartes pour les mises à jour
    statCards.add(card1);
    statCards.add(card2);
    statCards.add(card3);
    statCards.add(card4);
    statCards.add(card5);
    statCards.add(card6);

    return grid;
}

   private StatCard createStatCard(String titre, long valeur, Color couleur, 
                                String sousTitre, String tooltip, Runnable action) {
    StatCard card = new StatCard(titre, valeur, couleur, sousTitre, tooltip, action);
    
    card.addMouseListener(new MouseAdapter() {
        public void mouseEntered(MouseEvent e) {
            card.setBackground(couleur);
            card.titreLabel.setForeground(Color.WHITE);
            card.valeurLabel.setForeground(Color.WHITE);
            card.sousTitreLabel.setForeground(Color.WHITE);
        }
        public void mouseExited(MouseEvent e) {
            card.setBackground(Color.WHITE);
            card.titreLabel.setForeground(Color.GRAY);
            card.valeurLabel.setForeground(couleur);
            card.sousTitreLabel.setForeground(Color.GRAY);
        }
    });
    
    return card;
}

//    // Classe interne pour les cartes de statistiques
//    private class StatCard extends JPanel {
//        private JLabel titreLabel;
//        private JLabel valeurLabel;
//        private JLabel sousTitreLabel;
//        private Color couleur;
//        private Runnable action;
//
//        public StatCard(String titre, long valeur, Color couleur, String sousTitre, 
//                        String tooltip, Runnable action) {
//            this.couleur = couleur;
//            this.action = action;
//            
//            setLayout(new BorderLayout());
//            setBackground(Color.WHITE);
//            setBorder(BorderFactory.createCompoundBorder(
//                new LineBorder(new Color(230, 230, 230), 1),
//                BorderFactory.createEmptyBorder(15, 15, 15, 15)
//            ));
//            setCursor(new Cursor(Cursor.HAND_CURSOR));
//            setToolTipText(tooltip);
//
//            titreLabel = new JLabel(titre);
//            titreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
//            titreLabel.setForeground(Color.GRAY);
//            add(titreLabel, BorderLayout.NORTH);
//
//            valeurLabel = new JLabel(String.valueOf(valeur));
//            valeurLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
//            valeurLabel.setForeground(couleur);
//            valeurLabel.setHorizontalAlignment(SwingConstants.CENTER);
//            add(valeurLabel, BorderLayout.CENTER);
//
//            sousTitreLabel = new JLabel(sousTitre);
//            sousTitreLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
//            sousTitreLabel.setForeground(Color.GRAY);
//            sousTitreLabel.setHorizontalAlignment(SwingConstants.CENTER);
//            add(sousTitreLabel, BorderLayout.SOUTH);
//
//            JPanel colorBar = new JPanel();
//            colorBar.setBackground(couleur);
//            colorBar.setPreferredSize(new Dimension(0, 5));
//            add(colorBar, BorderLayout.SOUTH);
//
//            if (action != null) {
//                addMouseListener(new MouseAdapter() {
//                    public void mouseClicked(MouseEvent e) {
//                        action.run();
//                    }
//                });
//            }
//        }
//
//        public void updateValue(long nouvelleValeur) {
//            valeurLabel.setText(String.valueOf(nouvelleValeur));
//        }
//    }

    private JPanel createAlertPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel title = new JLabel("🔔 Alertes et notifications");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(COULEUR_TEXTE_SOMBRE);
        panel.add(title, BorderLayout.NORTH);

        JPanel alertList = new JPanel();
        alertList.setLayout(new BoxLayout(alertList, BoxLayout.Y_AXIS));
        alertList.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(alertList);
        scrollPane.setBorder(null);
        scrollPane.setBackground(Color.WHITE);
        scrollPane.setPreferredSize(new Dimension(0, 250));
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton btnVoirTout = new JButton("Voir toutes les alertes");
        btnVoirTout.setBackground(COULEUR_PRINCIPALE);
        btnVoirTout.setForeground(Color.WHITE);
        btnVoirTout.setFocusPainted(false);
        btnVoirTout.setBorderPainted(false);
        btnVoirTout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnVoirTout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVoirTout.addActionListener(e -> afficherToutesAlertes());
        
        btnVoirTout.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btnVoirTout.setBackground(COULEUR_PRINCIPALE_FONCE);
            }
            public void mouseExited(MouseEvent e) {
                btnVoirTout.setBackground(COULEUR_PRINCIPALE);
            }
        });
        
        panel.add(btnVoirTout, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createQuickStats() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        GestionPenalite.PenaliteStats stats = parent.getGestionPenalite().getStatistiques();
        
        panel.add(createQuickStatItem("💰 Amendes", stats.totalAmendes + " FCFA", COULEUR_ORANGE));
        panel.add(createQuickStatItem("💳 Payées", stats.montantRecu + " FCFA", COULEUR_SUCCES));
        panel.add(createQuickStatItem("📊 Total", String.valueOf(stats.total), COULEUR_PRINCIPALE));
        panel.add(createQuickStatItem("⚖️ En cours", String.valueOf(stats.actives), COULEUR_ATTENTION));

        return panel;
    }

    private JPanel createQuickStatItem(String titre, String valeur, Color couleur) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(Color.WHITE);
        
        JLabel titreLabel = new JLabel(titre);
        titreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        titreLabel.setForeground(Color.GRAY);
        item.add(titreLabel, BorderLayout.NORTH);
        
        JLabel valeurLabel = new JLabel(valeur);
        valeurLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        valeurLabel.setForeground(couleur);
        item.add(valeurLabel, BorderLayout.CENTER);
        
        return item;
    }

    private JPanel createChartPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel title = new JLabel("📊 Distribution des emprunts");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(COULEUR_TEXTE_SOMBRE);
        panel.add(title, BorderLayout.NORTH);

        JPanel chart = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int width = getWidth();
                int height = getHeight();
                int size = Math.min(width, height) - 40;
                int x = (width - size) / 2;
                int y = 20;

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

                if (total > 0) {
                    int startAngle = 0;
                    
                    int enCoursAngle = (int) Math.round(360.0 * enCours / total);
                    g2.setColor(COULEUR_SUCCES);
                    g2.fillArc(x, y, size, size, startAngle, enCoursAngle);
                    
                    startAngle += enCoursAngle;
                    int enRetardAngle = (int) Math.round(360.0 * enRetard / total);
                    g2.setColor(COULEUR_DANGER);
                    g2.fillArc(x, y, size, size, startAngle, enRetardAngle);
                    
                    startAngle += enRetardAngle;
                    g2.setColor(COULEUR_PRINCIPALE);
                    g2.fillArc(x, y, size, size, startAngle, 360 - startAngle);

                    int legendY = y + size + 20;
                    drawLegend(g2, x, legendY, "En cours (" + enCours + ")", COULEUR_SUCCES);
                    drawLegend(g2, x + 120, legendY, "En retard (" + enRetard + ")", COULEUR_DANGER);
                    drawLegend(g2, x + 240, legendY, "Terminés (" + termines + ")", COULEUR_PRINCIPALE);
                } else {
                    g2.setColor(Color.GRAY);
                    g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                    g2.drawString("Aucune donnée", x + 40, y + size/2);
                }
            }

            private void drawLegend(Graphics2D g2, int x, int y, String text, Color color) {
                g2.setColor(color);
                g2.fillRect(x, y, 12, 12);
                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g2.drawString(text, x + 18, y + 10);
            }
        };
        chart.setPreferredSize(new Dimension(300, 180));
        chart.setBackground(Color.WHITE);
        panel.add(chart, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createTrendsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel title = new JLabel("📈 Tendances et prévisions");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(COULEUR_TEXTE_SOMBRE);
        panel.add(title, BorderLayout.NORTH);

        List<EmpruntBean> emprunts = parent.getGestionEmprunt().getListe();
        
        int[] empruntsParJour = new int[7];
        for (EmpruntBean e : emprunts) {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.setTime(e.getDateEmprunt());
            int jour = cal.get(java.util.Calendar.DAY_OF_WEEK) - 1;
            if (jour >= 0 && jour < 7) {
                empruntsParJour[jour]++;
            }
        }

        double moyenne = 0;
        int totalEmprunts = 0;
        for (int val : empruntsParJour) {
            totalEmprunts += val;
        }
        if (totalEmprunts > 0) {
            moyenne = (double) totalEmprunts / 7;
        }
        int prevision = (int) Math.round(moyenne * 1.1);

        boolean enHausse = prevision > moyenne;
        JPanel trendsContent = new JPanel(new GridLayout(3, 1, 5, 5));
        trendsContent.setBackground(Color.WHITE);
        trendsContent.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        trendsContent.add(createTrendItem(
            "📊 Moyenne journalière",
            String.format("%.1f emprunts", moyenne),
            enHausse ? COULEUR_SUCCES : COULEUR_DANGER
        ));

        trendsContent.add(createTrendItem(
            "🔮 Prévision semaine prochaine",
            prevision + " emprunts",
            COULEUR_PRINCIPALE
        ));

        double croissance = moyenne > 0 ? ((prevision - moyenne) / moyenne * 100) : 0;
        trendsContent.add(createTrendItem(
            "📈 Croissance estimée",
            String.format("%+.1f%%", croissance),
            croissance >= 0 ? COULEUR_SUCCES : COULEUR_DANGER
        ));

        panel.add(trendsContent, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createTrendItem(String titre, String valeur, Color couleur) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(Color.WHITE);
        
        JLabel titreLabel = new JLabel(titre);
        titreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        titreLabel.setForeground(Color.GRAY);
        item.add(titreLabel, BorderLayout.WEST);
        
        JLabel valeurLabel = new JLabel(valeur);
        valeurLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        valeurLabel.setForeground(couleur);
        item.add(valeurLabel, BorderLayout.EAST);
        
        return item;
    }

    private JPanel createPopularBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel title = new JLabel("🏆 Livres les plus populaires");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(COULEUR_TEXTE_SOMBRE);
        panel.add(title, BorderLayout.NORTH);

        JPanel bookList = new JPanel();
        bookList.setLayout(new BoxLayout(bookList, BoxLayout.Y_AXIS));
        bookList.setBackground(Color.WHITE);

        java.util.Map<Integer, Long> empruntsParLivre = parent.getGestionEmprunt().getListe().stream()
            .collect(Collectors.groupingBy(EmpruntBean::getIdLivre, Collectors.counting()));

        List<java.util.Map.Entry<Integer, Long>> topLivres = empruntsParLivre.entrySet().stream()
            .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
            .limit(5)
            .collect(Collectors.toList());

        if (topLivres.isEmpty()) {
            JLabel emptyLabel = new JLabel("Aucune donnée disponible");
            emptyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            emptyLabel.setForeground(Color.GRAY);
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
            bookList.add(emptyLabel);
        } else {
            for (java.util.Map.Entry<Integer, Long> entry : topLivres) {
                LivreBean livre = parent.getGestionLivre().trouverParId(entry.getKey());
                if (livre != null) {
                    bookList.add(createBookRankItem(
                        livre.getTitre(),
                        entry.getValue().intValue(),
                        livre.isDisponible() ? COULEUR_SUCCES : COULEUR_ATTENTION
                    ));
                }
            }
        }

        panel.add(new JScrollPane(bookList), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createBookRankItem(String titre, int nbEmprunts, Color couleur) {
        JPanel item = new JPanel(new BorderLayout(10, 0));
        item.setBackground(Color.WHITE);
        item.setBorder(BorderFactory.createEmptyBorder(8, 5, 8, 5));

        JLabel iconLabel = new JLabel("📖");
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        item.add(iconLabel, BorderLayout.WEST);

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setBackground(Color.WHITE);
        
        JLabel titreLabel = new JLabel(titre);
        titreLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        textPanel.add(titreLabel);
        
        JLabel statsLabel = new JLabel(nbEmprunts + " emprunts");
        statsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        statsLabel.setForeground(Color.GRAY);
        textPanel.add(statsLabel);
        
        item.add(textPanel, BorderLayout.CENTER);

        return item;
    }

    /**
 * Crée le panneau des statistiques avancées
 */
private JPanel createAdvancedStats() {
    JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
    panel.setBackground(Color.WHITE);
    panel.setBorder(BorderFactory.createCompoundBorder(
        new LineBorder(new Color(230, 230, 230), 1),
        BorderFactory.createEmptyBorder(15, 15, 15, 15)
    ));

    // Récupération des données
    List<EtudiantBean> etudiants = parent.getGestionEtudiant().getListe();
    List<LivreBean> livres = parent.getGestionLivre().getListe();
    List<EmpruntBean> emprunts = parent.getGestionEmprunt().getListe();

    // Calcul des statistiques
    double tauxOccupation = livres.isEmpty() ? 0 : 
        (double) (livres.size() - livres.stream().filter(LivreBean::isDisponible).count()) / livres.size() * 100;

    double moyenneEmprunts = etudiants.isEmpty() ? 0 : 
        (double) emprunts.stream().filter(e -> e.getDateRetourEffectif() != null).count() / etudiants.size();

    double dureeMoyenne = emprunts.stream()
        .filter(e -> e.getDateRetourEffectif() != null)
        .mapToLong(e -> e.getDateRetourEffectif().getTime() - e.getDateEmprunt().getTime())
        .average()
        .orElse(0) / (1000 * 60 * 60 * 24);

    long totalRetours = emprunts.stream().filter(e -> e.getDateRetourEffectif() != null).count();
    long retards = emprunts.stream()
        .filter(e -> e.getDateRetourEffectif() != null && e.isEstEnRetard())
        .count();
    double tauxPonctualite = totalRetours == 0 ? 100 : 
        (double) (totalRetours - retards) / totalRetours * 100;

    // Création des cartes de statistiques
    panel.add(createStatItem("📊 Taux d'occupation", 
        String.format("%.1f%%", tauxOccupation), COULEUR_PRINCIPALE));
    panel.add(createStatItem("📚 Moyenne/étudiant", 
        String.format("%.1f", moyenneEmprunts), COULEUR_VIOLET));
    panel.add(createStatItem("⏱️ Durée moyenne", 
        String.format("%.1f jours", dureeMoyenne), COULEUR_ORANGE));
    panel.add(createStatItem("✅ Ponctualité", 
        String.format("%.1f%%", tauxPonctualite), COULEUR_SUCCES));

    return panel;
}

/**
 * Crée un élément de statistique pour le panneau advancedStats
 */
private JPanel createStatItem(String titre, String valeur, Color couleur) {
    JPanel item = new JPanel(new BorderLayout());
    item.setBackground(Color.WHITE);
    item.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    
    JLabel titreLabel = new JLabel(titre);
    titreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    titreLabel.setForeground(Color.GRAY);
    item.add(titreLabel, BorderLayout.NORTH);
    
    JLabel valeurLabel = new JLabel(valeur);
    valeurLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
    valeurLabel.setForeground(couleur);
    valeurLabel.setHorizontalAlignment(SwingConstants.CENTER);
    item.add(valeurLabel, BorderLayout.CENTER);
    
    // Petite barre de couleur en bas
    JPanel colorBar = new JPanel();
    colorBar.setBackground(couleur);
    colorBar.setPreferredSize(new Dimension(0, 3));
    item.add(colorBar, BorderLayout.SOUTH);
    
    return item;
}
    

/**
 * Crée le panneau des actions rapides avec des boutons mieux espacés
 */

private JPanel createQuickActionsPanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(Color.WHITE);
    panel.setBorder(BorderFactory.createCompoundBorder(
        new LineBorder(new Color(220, 220, 220), 1),
        BorderFactory.createEmptyBorder(15, 15, 15, 15)
    ));

    JLabel title = new JLabel("⚡ Actions rapides");
    title.setFont(new Font("Segoe UI", Font.BOLD, 16));
    title.setForeground(COULEUR_TEXTE_SOMBRE);
    panel.add(title, BorderLayout.NORTH);

    // Grille 2x4 avec espaces généreux
    JPanel gridPanel = new JPanel(new GridLayout(2, 4, 15, 15));
    gridPanel.setBackground(Color.WHITE);
    gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 5, 5, 5));

    // Ajout des boutons
    gridPanel.add(createLargeActionButton("👤+", "Étudiant", COULEUR_PRINCIPALE, 
        "Ajouter un étudiant", e -> afficherDialogueAjoutEtudiant()));
    
    gridPanel.add(createLargeActionButton("📕+", "Livre", COULEUR_VIOLET, 
        "Ajouter un livre", e -> afficherDialogueAjoutLivre()));
    
    gridPanel.add(createLargeActionButton("📋+", "Emprunt", COULEUR_SUCCES, 
        "Nouvel emprunt", e -> afficherDialogueNouvelEmprunt()));
    
    gridPanel.add(createLargeActionButton("⚠️+", "Pénalité", COULEUR_ATTENTION, 
        "Ajouter pénalité", e -> afficherDialogueAjoutPenalite()));
    
    gridPanel.add(createLargeActionButton("👥", "Étudiants", COULEUR_ORANGE, 
        "Liste des étudiants", e -> afficherListeEtudiants()));
    
    gridPanel.add(createLargeActionButton("📚", "Livres", COULEUR_TURQUOISE, 
        "Liste des livres", e -> afficherListeLivres()));
    
    gridPanel.add(createLargeActionButton("📊", "Rapport", COULEUR_PRINCIPALE, 
        "Générer rapport", e -> afficherRapport()));
    
    gridPanel.add(createLargeActionButton("🔄", "Actualiser", COULEUR_SECONDAIRE, 
        "Rafraîchir", e -> rafraichirComplet()));

    panel.add(gridPanel, BorderLayout.CENTER);
    
    return panel;
}

private JButton createLargeActionButton(String icon, String text, Color bgColor, 
                                        String tooltip, ActionListener action) {
    String buttonText = "<html><center><span style='font-size:16px;'>" + icon + 
                       "</span><br><b>" + text + "</b></center></html>";
    
    JButton btn = new JButton(buttonText);
    btn.setBackground(bgColor);
    btn.setForeground(Color.WHITE);
    btn.setFocusPainted(false);
    btn.setBorderPainted(false);
    btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    btn.setToolTipText(tooltip);
    
    // Taille généreuse
    btn.setPreferredSize(new Dimension(130, 80));
    
    // Bordure arrondie
    btn.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(bgColor.darker(), 1, true),
        BorderFactory.createEmptyBorder(10, 5, 10, 5)
    ));
    
    // Effet de survol
    btn.addMouseListener(new MouseAdapter() {
        public void mouseEntered(MouseEvent evt) {
            btn.setBackground(bgColor.brighter());
        }
        public void mouseExited(MouseEvent evt) {
            btn.setBackground(bgColor);
        }
    });
    
    btn.addActionListener(action);
    
    return btn;
}
/**
 * Crée un bouton d'action rapide amélioré avec plus d'espace
 */
private JButton createEnhancedActionButton(String icon, String text, Color bgColor, 
                                           String tooltip, ActionListener action) {
    // Utiliser HTML pour un meilleur formatage
    String buttonText = "<html><center>" + icon + "<br><b>" + text + "</b></center></html>";
    
    JButton btn = new JButton(buttonText);
    btn.setBackground(bgColor);
    btn.setForeground(Color.WHITE);
    btn.setFocusPainted(false);
    btn.setBorderPainted(false);
    btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    btn.setToolTipText(tooltip);
    
    // Taille fixe plus grande pour plus de lisibilité
    btn.setPreferredSize(new Dimension(120, 70));
    btn.setMinimumSize(new Dimension(100, 60));
    btn.setMaximumSize(new Dimension(140, 80));
    
    // Ajouter une bordure arrondie
    btn.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(bgColor.darker(), 1, true),
        BorderFactory.createEmptyBorder(8, 5, 8, 5)
    ));
    
    // Effet de survol
    btn.addMouseListener(new MouseAdapter() {
        public void mouseEntered(MouseEvent evt) {
            btn.setBackground(bgColor.brighter());
            btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker().darker(), 2, true),
                BorderFactory.createEmptyBorder(7, 4, 7, 4)
            ));
        }
        public void mouseExited(MouseEvent evt) {
            btn.setBackground(bgColor);
            btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1, true),
                BorderFactory.createEmptyBorder(8, 5, 8, 5)
            ));
        }
    });
    
    btn.addActionListener(action);
    
    return btn;
}

/**
 * Version alternative avec texte normal (non HTML) si vous préférez
 */
private JButton createSimpleActionButton(String icon, String text, Color bgColor, 
                                         String tooltip, ActionListener action) {
    JButton btn = new JButton(icon + " " + text);
    btn.setBackground(bgColor);
    btn.setForeground(Color.WHITE);
    btn.setFocusPainted(false);
    btn.setBorderPainted(false);
    btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    btn.setToolTipText(tooltip);
    
    // Taille fixe
    btn.setPreferredSize(new Dimension(130, 50));
    btn.setMinimumSize(new Dimension(120, 45));
    
    // Bordure
    btn.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(bgColor.darker(), 1, true),
        BorderFactory.createEmptyBorder(8, 10, 8, 10)
    ));
    
    // Effet de survol
    btn.addMouseListener(new MouseAdapter() {
        public void mouseEntered(MouseEvent evt) {
            btn.setBackground(bgColor.brighter());
        }
        public void mouseExited(MouseEvent evt) {
            btn.setBackground(bgColor);
        }
    });
    
    btn.addActionListener(action);
    
    return btn;
}
    
    private JPanel createMonthlyPerformance() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(Color.WHITE);
    panel.setBorder(BorderFactory.createCompoundBorder(
        new LineBorder(new Color(230, 230, 230), 1),
        BorderFactory.createEmptyBorder(15, 15, 15, 15)
    ));

    JLabel title = new JLabel("📅 Performance mensuelle");
    title.setFont(new Font("Segoe UI", Font.BOLD, 14));
    title.setForeground(COULEUR_TEXTE_SOMBRE);
    panel.add(title, BorderLayout.NORTH);

    // Conteneur pour le graphique et la légende
    JPanel chartContainer = new JPanel(new BorderLayout());
    chartContainer.setBackground(Color.WHITE);

    // Données des 6 derniers mois
    String[] mois = {"Jan", "Fév", "Mar", "Avr", "Mai", "Juin"};
    int[] empruntsMois = new int[6];
    int[] retardsMois = new int[6];

    java.util.Calendar cal = java.util.Calendar.getInstance();
    int moisActuel = cal.get(java.util.Calendar.MONTH);

    for (EmpruntBean e : parent.getGestionEmprunt().getListe()) {
        cal.setTime(e.getDateEmprunt());
        int moisEmprunt = cal.get(java.util.Calendar.MONTH);
        int index = (moisEmprunt + 12 - moisActuel) % 12;
        if (index >= 0 && index < 6) {
            empruntsMois[5 - index]++;
            if (e.isEstEnRetard()) {
                retardsMois[5 - index]++;
            }
        }
    }

    // Panneau du graphique
    JPanel chartPanel = new JPanel() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight() - 30; // Réserver de l'espace pour la légende
            int barWidth = (width - 80) / 12; // Largeur de chaque barre

            // Trouver le maximum pour l'échelle
            int max = 1;
            for (int val : empruntsMois) {
                if (val > max) max = val;
            }
            for (int val : retardsMois) {
                if (val > max) max = val;
            }

            // Dessiner l'axe horizontal
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(40, height - 20, width - 20, height - 20);

            // Dessiner les barres pour chaque mois
            for (int i = 0; i < 6; i++) {
                int x = 45 + i * (barWidth * 2 + 5);
                
                // Barre des emprunts
                int barHeight = (int) ((double) empruntsMois[i] / max * (height - 50));
                if (barHeight > 0) {
                    g2.setColor(COULEUR_PRINCIPALE);
                    g2.fillRect(x, height - 20 - barHeight, barWidth - 2, barHeight);
                    
                    // Valeur au-dessus de la barre
                    g2.setColor(Color.BLACK);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    g2.drawString(String.valueOf(empruntsMois[i]), x + 5, height - 25 - barHeight);
                }
                
                // Barre des retards
                barHeight = (int) ((double) retardsMois[i] / max * (height - 50));
                if (barHeight > 0) {
                    g2.setColor(COULEUR_DANGER);
                    g2.fillRect(x + barWidth + 2, height - 20 - barHeight, barWidth - 2, barHeight);
                    
                    // Valeur au-dessus de la barre
                    g2.setColor(Color.BLACK);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    g2.drawString(String.valueOf(retardsMois[i]), x + barWidth + 7, height - 25 - barHeight);
                }
                
                // Libellé du mois
                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g2.drawString(mois[i], x + barWidth - 5, height - 5);
            }
        }
    };
    chartPanel.setPreferredSize(new Dimension(350, 180));
    chartPanel.setBackground(Color.WHITE);
    
    // Panneau de légende séparé
    JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
    legendPanel.setBackground(Color.WHITE);
    legendPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));

    // Légende pour les emprunts
    JPanel legendEmprunts = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
    legendEmprunts.setBackground(Color.WHITE);
    JLabel colorEmprunts = new JLabel("██");
    colorEmprunts.setForeground(COULEUR_PRINCIPALE);
    colorEmprunts.setFont(new Font("Segoe UI", Font.BOLD, 12));
    JLabel textEmprunts = new JLabel("Emprunts");
    textEmprunts.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    legendEmprunts.add(colorEmprunts);
    legendEmprunts.add(textEmprunts);

    // Légende pour les retards
    JPanel legendRetards = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
    legendRetards.setBackground(Color.WHITE);
    JLabel colorRetards = new JLabel("██");
    colorRetards.setForeground(COULEUR_DANGER);
    colorRetards.setFont(new Font("Segoe UI", Font.BOLD, 12));
    JLabel textRetards = new JLabel("Retards");
    textRetards.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    legendRetards.add(colorRetards);
    legendRetards.add(textRetards);

    legendPanel.add(legendEmprunts);
    legendPanel.add(legendRetards);

    // Assemblage
    chartContainer.add(chartPanel, BorderLayout.CENTER);
    chartContainer.add(legendPanel, BorderLayout.SOUTH);

    panel.add(chartContainer, BorderLayout.CENTER);
    
    // Statistiques supplémentaires en bas
    JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
    statsPanel.setBackground(Color.WHITE);
    statsPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));

    // Calculer les totaux
    int totalEmprunts = 0;
    int totalRetards = 0;
    for (int i = 0; i < 6; i++) {
        totalEmprunts += empruntsMois[i];
        totalRetards += retardsMois[i];
    }

    JLabel totalEmpruntsLabel = new JLabel("📊 Total: " + totalEmprunts);
    totalEmpruntsLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
    totalEmpruntsLabel.setForeground(COULEUR_PRINCIPALE);
    
    JLabel totalRetardsLabel = new JLabel("⚠️ Retards: " + totalRetards);
    totalRetardsLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
    totalRetardsLabel.setForeground(COULEUR_DANGER);
    
    if (totalEmprunts > 0) {
        double tauxRetard = (totalRetards * 100.0 / totalEmprunts);
        JLabel tauxLabel = new JLabel(String.format("📈 Taux: %.1f%%", tauxRetard));
        tauxLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        tauxLabel.setForeground(COULEUR_ATTENTION);
        statsPanel.add(tauxLabel);
    }

    statsPanel.add(totalEmpruntsLabel);
    statsPanel.add(totalRetardsLabel);
    
    panel.add(statsPanel, BorderLayout.SOUTH);

    return panel;
}

    private JButton createQuickActionButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 35));
        
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                btn.setBackground(bgColor.brighter());
            }
            public void mouseExited(MouseEvent evt) {
                btn.setBackground(bgColor);
            }
        });
        
        return btn;
    }

    // Dialogues d'ajout
   private void afficherDialogueAjoutEtudiant() {
    JTextField matriculeField = new JTextField(15);
    JTextField nomField = new JTextField(15);
    JTextField prenomField = new JTextField(15);
    JTextField emailField = new JTextField(15);

    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    JLabel titleLabel = new JLabel("➕ Ajouter un nouvel étudiant");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
    titleLabel.setForeground(COULEUR_PRINCIPALE);
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.gridwidth = 2;
    panel.add(titleLabel, gbc);

    // Matricule
    gbc.gridy = 1;
    gbc.gridwidth = 1;
    gbc.gridx = 0;
    panel.add(new JLabel("Matricule:"), gbc);
    gbc.gridx = 1;
    panel.add(matriculeField, gbc);

    // Nom
    gbc.gridy = 2;
    gbc.gridx = 0;
    panel.add(new JLabel("Nom:"), gbc);
    gbc.gridx = 1;
    panel.add(nomField, gbc);

    // Prénom
    gbc.gridy = 3;
    gbc.gridx = 0;
    panel.add(new JLabel("Prénom:"), gbc);
    gbc.gridx = 1;
    panel.add(prenomField, gbc);

    // Email
    gbc.gridy = 4;
    gbc.gridx = 0;
    panel.add(new JLabel("Email:"), gbc);
    gbc.gridx = 1;
    panel.add(emailField, gbc);

    int result = JOptionPane.showConfirmDialog(this, panel, 
        "Nouvel étudiant", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
    if (result == JOptionPane.OK_OPTION) {
        String matricule = matriculeField.getText().trim();
        String nom = nomField.getText().trim();
        String prenom = prenomField.getText().trim();
        String email = emailField.getText().trim();
        
        if (matricule.isEmpty() || nom.isEmpty() || prenom.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Tous les champs doivent être remplis.", 
                "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            // Vérifier si le matricule existe déjà
            if (parent.getGestionEtudiant().matriculeExiste(matricule)) {
                JOptionPane.showMessageDialog(this, 
                    "Ce matricule existe déjà. Veuillez en choisir un autre.", 
                    "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            boolean ajoute = parent.getGestionEtudiant().ajouterEtudiant(matricule, nom, prenom, email);
            if (ajoute) {
                rafraichirDonnees();
                showToast("Étudiant ajouté avec succès !", COULEUR_SUCCES);
            } else {
                showToast("Erreur lors de l'ajout de l'étudiant.", COULEUR_DANGER);
            }
        } catch (IOException ex) {
            showToast("Erreur: " + ex.getMessage(), COULEUR_DANGER);
        }
    }
}
    private void afficherDialogueAjoutLivre() {
        JTextField titreField = new JTextField(15);
        JTextField auteurField = new JTextField(15);
        JTextField isbnField = new JTextField(15);
        JCheckBox dispoCheck = new JCheckBox("Disponible immédiatement", true);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("📕 Ajouter un nouveau livre");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(COULEUR_VIOLET);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("Titre:"), gbc);
        gbc.gridx = 1;
        panel.add(titreField, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("Auteur:"), gbc);
        gbc.gridx = 1;
        panel.add(auteurField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        panel.add(new JLabel("ISBN:"), gbc);
        gbc.gridx = 1;
        panel.add(isbnField, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(dispoCheck, gbc);

        int result = JOptionPane.showConfirmDialog(this, panel, 
            "Nouveau livre", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
        if (result == JOptionPane.OK_OPTION) {
            try {
                parent.getGestionLivre().ajouterLivre(
                    titreField.getText().trim(),
                    auteurField.getText().trim(),
                    isbnField.getText().trim()
                );
                rafraichirDonnees();
                showToast("Livre ajouté avec succès !", COULEUR_SUCCES);
            } catch (IOException ex) {
                showToast("Erreur: " + ex.getMessage(), COULEUR_DANGER);
            }
        }
    }

   // MODIFICATION 1: Dans la méthode afficherDialogueNouvelEmprunt() - Ajouter la vérification des doublons

private void afficherDialogueNouvelEmprunt() {
    List<EtudiantBean> etudiants = parent.getGestionEtudiant().getListe();
    List<LivreBean> livresDispo = parent.getGestionLivre().getListe().stream()
        .filter(LivreBean::isDisponible)
        .collect(Collectors.toList());

    if (etudiants.isEmpty()) {
        showToast("Aucun étudiant enregistré !", COULEUR_ATTENTION);
        return;
    }
    if (livresDispo.isEmpty()) {
        showToast("Aucun livre disponible !", COULEUR_ATTENTION);
        return;
    }

    JComboBox<EtudiantBean> comboEtudiant = new JComboBox<>(etudiants.toArray(new EtudiantBean[0]));
    JComboBox<LivreBean> comboLivre = new JComboBox<>(livresDispo.toArray(new LivreBean[0]));
    JSpinner spinnerDuree = new JSpinner(new SpinnerNumberModel(15, 1, 30, 1));

    // Afficher le matricule dans la liste des étudiants
    comboEtudiant.setRenderer(new DefaultListCellRenderer() {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, 
                int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof EtudiantBean) {
                EtudiantBean e = (EtudiantBean) value;
                setText(e.getMatricule() + " - " + e.getPrenom() + " " + e.getNom());
            }
            return this;
        }
    });

    // Afficher le nombre d'exemplaires disponibles
    comboLivre.setRenderer(new DefaultListCellRenderer() {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, 
                int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof LivreBean) {
                LivreBean l = (LivreBean) value;
                setText(l.getTitre() + " - " + l.getAuteur() + 
                       " (" + l.getExemplairesDisponibles() + "/" + l.getExemplairesTotal() + " dispo)");
            }
            return this;
        }
    });

    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    JLabel titleLabel = new JLabel("📋 Nouvel emprunt");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
    titleLabel.setForeground(COULEUR_SUCCES);
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.gridwidth = 2;
    panel.add(titleLabel, gbc);

    gbc.gridy = 1;
    gbc.gridwidth = 1;
    gbc.gridx = 0;
    panel.add(new JLabel("Étudiant:"), gbc);
    gbc.gridx = 1;
    panel.add(comboEtudiant, gbc);

    gbc.gridy = 2;
    gbc.gridx = 0;
    panel.add(new JLabel("Livre:"), gbc);
    gbc.gridx = 1;
    panel.add(comboLivre, gbc);

    gbc.gridy = 3;
    gbc.gridx = 0;
    panel.add(new JLabel("Durée (jours):"), gbc);
    gbc.gridx = 1;
    panel.add(spinnerDuree, gbc);

    int result = JOptionPane.showConfirmDialog(this, panel, 
        "Nouvel emprunt", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
    if (result == JOptionPane.OK_OPTION) {
        EtudiantBean etu = (EtudiantBean) comboEtudiant.getSelectedItem();
        LivreBean livre = (LivreBean) comboLivre.getSelectedItem();
        int duree = (int) spinnerDuree.getValue();

        try {
            // Vérifier si l'étudiant a déjà emprunté ce livre
            boolean dejaEmprunte = false;
            for (int idEmprunt : etu.getEmpruntsEnCours()) {
                EmpruntBean empruntExistant = parent.getGestionEmprunt().trouverParId(idEmprunt);
                if (empruntExistant != null && empruntExistant.getIdLivre() == livre.getId()) {
                    dejaEmprunte = true;
                    break;
                }
            }
            
            if (dejaEmprunte) {
                showToast("❌ Vous avez déjà emprunté ce livre !", COULEUR_DANGER);
                return;
            }
            
            boolean ok = parent.getGestionEmprunt().emprunter(etu.getId(), livre.getId(), duree);
            if (ok) {
                rafraichirDonnees();
                showToast("✅ Emprunt enregistré avec succès !", COULEUR_SUCCES);
            } else {
                showToast("❌ Échec de l'emprunt (étudiant pénalisé)", COULEUR_ATTENTION);
            }
        } catch (IOException ex) {
            showToast("❌ Erreur: " + ex.getMessage(), COULEUR_DANGER);
        }
    }
}

    private void afficherDialogueAjoutPenalite() {
        List<EtudiantBean> etudiants = parent.getGestionEtudiant().getListe();
        
        if (etudiants.isEmpty()) {
            showToast("Aucun étudiant enregistré !", COULEUR_ATTENTION);
            return;
        }

        JComboBox<EtudiantBean> comboEtudiant = new JComboBox<>(etudiants.toArray(new EtudiantBean[0]));
        JComboBox<String> comboType = new JComboBox<>(new String[]{
            "Suspension", "Amende", "Suspension + Amende"
        });
        JSpinner spinnerDuree = new JSpinner(new SpinnerNumberModel(7, 1, 30, 1));
        JSpinner spinnerMontant = new JSpinner(new SpinnerNumberModel(5000, 1000, 50000, 1000));
        JTextField txtRaison = new JTextField(15);

        comboEtudiant.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, 
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof EtudiantBean) {
                    EtudiantBean e = (EtudiantBean) value;
                    setText(e.getPrenom() + " " + e.getNom());
                }
                return this;
            }
        });

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("⛔ Ajouter une pénalité");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(COULEUR_ATTENTION);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("Étudiant:"), gbc);
        gbc.gridx = 1;
        panel.add(comboEtudiant, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("Type:"), gbc);
        gbc.gridx = 1;
        panel.add(comboType, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        panel.add(new JLabel("Durée (jours):"), gbc);
        gbc.gridx = 1;
        panel.add(spinnerDuree, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        panel.add(new JLabel("Montant (FCFA):"), gbc);
        gbc.gridx = 1;
        panel.add(spinnerMontant, gbc);

        gbc.gridy = 5;
        gbc.gridx = 0;
        panel.add(new JLabel("Raison:"), gbc);
        gbc.gridx = 1;
        panel.add(txtRaison, gbc);

        int result = JOptionPane.showConfirmDialog(this, panel, 
            "Nouvelle pénalité", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
        if (result == JOptionPane.OK_OPTION) {
            EtudiantBean etu = (EtudiantBean) comboEtudiant.getSelectedItem();
            String type = (String) comboType.getSelectedItem();
            int duree = (int) spinnerDuree.getValue();
            double montant = (int) spinnerMontant.getValue();
            String raison = txtRaison.getText().trim();

            try {
                if (type.contains("Suspension")) {
                    parent.getGestionPenalite().ajouterPenalite(etu.getId(), duree, raison);
                }
                if (type.contains("Amende")) {
                    parent.getGestionPenalite().ajouterAmende(etu.getId(), montant, raison);
                }
                rafraichirDonnees();
                showToast("Pénalité ajoutée avec succès !", COULEUR_SUCCES);
            } catch (IOException ex) {
                showToast("Erreur: " + ex.getMessage(), COULEUR_DANGER);
            }
        }
    }

    private void afficherListeEtudiants() {
    List<EtudiantBean> etudiants = parent.getGestionEtudiant().getListe();
    
    String[] colonnes = {"ID", "Matricule", "Nom", "Prénom", "Email", "Emprunts"};
    Object[][] donnees = new Object[etudiants.size()][6];
    
    for (int i = 0; i < etudiants.size(); i++) {
        EtudiantBean e = etudiants.get(i);
        donnees[i][0] = e.getId();
        donnees[i][1] = e.getMatricule() != null ? e.getMatricule() : "NON_DEFINI";
        donnees[i][2] = e.getNom();
        donnees[i][3] = e.getPrenom();
        donnees[i][4] = e.getEmail();
        donnees[i][5] = e.getEmpruntsEnCours().size();
    }
    
    JTable table = new JTable(donnees, colonnes);
    table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    table.setRowHeight(25);
    table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
    
    // Ajuster la largeur des colonnes
    table.getColumnModel().getColumn(0).setPreferredWidth(50);
    table.getColumnModel().getColumn(1).setPreferredWidth(100);
    table.getColumnModel().getColumn(2).setPreferredWidth(120);
    table.getColumnModel().getColumn(3).setPreferredWidth(120);
    table.getColumnModel().getColumn(4).setPreferredWidth(200);
    table.getColumnModel().getColumn(5).setPreferredWidth(80);
    
    JScrollPane scrollPane = new JScrollPane(table);
    scrollPane.setPreferredSize(new Dimension(750, 400));
    
    JOptionPane.showMessageDialog(this, scrollPane, 
        "👥 Liste des étudiants", JOptionPane.PLAIN_MESSAGE);
}

   private void afficherListeLivres() {
    List<LivreBean> livres = parent.getGestionLivre().getListe();
    
    String[] colonnes = {"ID", "Titre", "Auteur", "ISBN", "Disponibles", "Total", "Emprunts"};
    Object[][] donnees = new Object[livres.size()][7];
    
    for (int i = 0; i < livres.size(); i++) {
        LivreBean l = livres.get(i);
        donnees[i][0] = l.getId();
        donnees[i][1] = l.getTitre();
        donnees[i][2] = l.getAuteur();
        donnees[i][3] = l.getIsbn();
        donnees[i][4] = l.getExemplairesDisponibles();
        donnees[i][5] = l.getExemplairesTotal();
        donnees[i][6] = l.getNbEmprunts();
    }
    
    JTable table = new JTable(donnees, colonnes);
    table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    table.setRowHeight(25);
    table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
    
    // Colorier les lignes selon la disponibilité
    table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected) {
                int disponibles = (int) table.getValueAt(row, 4);
                if (disponibles == 0) {
                    c.setBackground(new Color(255, 220, 220)); // Rouge clair
                } else if (disponibles < 3) {
                    c.setBackground(new Color(255, 255, 200)); // Jaune clair
                } else {
                    c.setBackground(new Color(220, 255, 220)); // Vert clair
                }
            }
            return c;
        }
    });
    
    JScrollPane scrollPane = new JScrollPane(table);
    scrollPane.setPreferredSize(new Dimension(900, 400));
    
    JOptionPane.showMessageDialog(this, scrollPane, 
        "📚 Liste des livres", JOptionPane.PLAIN_MESSAGE);
}

    private void afficherRapport() {
        com.biblio.export.ExportateurDonnees export = 
            new com.biblio.export.ExportateurDonnees(
                parent.getGestionEtudiant(),
                parent.getGestionLivre(),
                parent.getGestionEmprunt(),
                parent.getGestionPenalite()
            );
        
        String rapport = export.genererRapportComplet();
        
        JTextArea textArea = new JTextArea(rapport);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 400));
        
        JOptionPane.showMessageDialog(this, scrollPane, 
            "Rapport de la bibliothèque", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showToast(String message, Color couleur) {
        JWindow toast = new JWindow();
        toast.setLayout(new BorderLayout());
        toast.setBackground(new Color(0, 0, 0, 0));

        JPanel content = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 200));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            }
        };
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel msgLabel = new JLabel(message);
        msgLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        msgLabel.setForeground(Color.WHITE);
        content.add(msgLabel, BorderLayout.CENTER);

        toast.add(content);
        toast.setSize(toast.getPreferredSize());
        toast.setLocationRelativeTo(this);
        toast.setVisible(true);

        Timer timer = new Timer(2000, e -> toast.dispose());
        timer.setRepeats(false);
        timer.start();
    }
/**
 * Affiche la liste des emprunts dans une boîte de dialogue
 */
private void afficherListeEmprunts() {
    List<EmpruntBean> emprunts = parent.getGestionEmprunt().getListe();
    
    String[] colonnes = {"ID", "Étudiant", "Livre", "Date emprunt", "Retour prévu", "Statut"};
    Object[][] donnees = new Object[emprunts.size()][6];
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
    
    for (int i = 0; i < emprunts.size(); i++) {
        EmpruntBean e = emprunts.get(i);
        EtudiantBean etu = parent.getGestionEtudiant().trouverParId(e.getIdEtudiant());
        LivreBean livre = parent.getGestionLivre().trouverParId(e.getIdLivre());
        
        String nomEtudiant = (etu != null) ? etu.getPrenom() + " " + etu.getNom() : "Inconnu";
        String titreLivre = (livre != null) ? livre.getTitre() : "Inconnu";
        
        String statut;
        if (e.getDateRetourEffectif() != null) {
            statut = "Terminé";
        } else if (e.isEstEnRetard()) {
            statut = "En retard (" + e.getJoursRetard() + "j)";
        } else {
            statut = "En cours";
        }
        
        donnees[i][0] = e.getId();
        donnees[i][1] = nomEtudiant;
        donnees[i][2] = titreLivre;
        donnees[i][3] = sdf.format(e.getDateEmprunt());
        donnees[i][4] = sdf.format(e.getDateRetourPrevu());
        donnees[i][5] = statut;
    }
    
    JTable table = new JTable(donnees, colonnes);
    table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    table.setRowHeight(25);
    table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    
    // Colorier les lignes selon le statut
    table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected) {
                String statut = (String) table.getValueAt(row, 5);
                if (statut.contains("retard")) {
                    c.setBackground(new Color(255, 235, 235)); // Rouge clair
                } else if (statut.contains("Terminé")) {
                    c.setBackground(new Color(235, 255, 235)); // Vert clair
                } else {
                    c.setBackground(Color.WHITE);
                }
            }
            return c;
        }
    });
    
    JScrollPane scrollPane = new JScrollPane(table);
    scrollPane.setPreferredSize(new Dimension(800, 400));
    scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
    
    // Ajouter un panneau avec des statistiques
    JPanel panel = new JPanel(new BorderLayout());
    panel.add(scrollPane, BorderLayout.CENTER);
    
    // Statistiques
    long enCours = emprunts.stream().filter(e -> e.getDateRetourEffectif() == null && !e.isEstEnRetard()).count();
    long enRetard = emprunts.stream().filter(e -> e.getDateRetourEffectif() == null && e.isEstEnRetard()).count();
    long termines = emprunts.stream().filter(e -> e.getDateRetourEffectif() != null).count();
    
    JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
    statsPanel.setBackground(new Color(245, 245, 245));
    statsPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
    
    statsPanel.add(createStatLabel("📊 Total: " + emprunts.size(), COULEUR_PRINCIPALE));
    statsPanel.add(createStatLabel("✅ En cours: " + enCours, COULEUR_SUCCES));
    statsPanel.add(createStatLabel("⚠️ En retard: " + enRetard, COULEUR_DANGER));
    statsPanel.add(createStatLabel("✓ Terminés: " + termines, COULEUR_SECONDAIRE));
    
    panel.add(statsPanel, BorderLayout.NORTH);
    
    JButton btnFermer = new JButton("Fermer");
    btnFermer.setBackground(COULEUR_PRINCIPALE);
    btnFermer.setForeground(Color.WHITE);
    btnFermer.setFocusPainted(false);
    btnFermer.setFont(new Font("Segoe UI", Font.BOLD, 12));
    btnFermer.addActionListener(e -> {
        Window window = SwingUtilities.getWindowAncestor(btnFermer);
        if (window != null) window.dispose();
    });
    
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    buttonPanel.setBackground(Color.WHITE);
    buttonPanel.add(btnFermer);
    panel.add(buttonPanel, BorderLayout.SOUTH);
    
    JDialog dialog = new JDialog();
    dialog.setTitle("📋 Liste des emprunts");
    dialog.setContentPane(panel);
    dialog.pack();
    dialog.setLocationRelativeTo(this);
    dialog.setModal(true);
    dialog.setVisible(true);
}

/**
 * Crée un label de statistique
 */
private JLabel createStatLabel(String text, Color color) {
    JLabel label = new JLabel(text);
    label.setFont(new Font("Segoe UI", Font.BOLD, 12));
    label.setForeground(color);
    return label;
}

/**
 * Affiche la liste des retards dans une boîte de dialogue
 */
private void afficherListeRetards() {
    List<EmpruntBean> retards = parent.getGestionEmprunt().getEmpruntsEnRetard();
    
    String[] colonnes = {"ID", "Étudiant", "Livre", "Date emprunt", "Retour prévu", "Jours retard"};
    Object[][] donnees = new Object[retards.size()][6];
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
    
    for (int i = 0; i < retards.size(); i++) {
        EmpruntBean e = retards.get(i);
        EtudiantBean etu = parent.getGestionEtudiant().trouverParId(e.getIdEtudiant());
        LivreBean livre = parent.getGestionLivre().trouverParId(e.getIdLivre());
        
        String nomEtudiant = (etu != null) ? etu.getPrenom() + " " + etu.getNom() : "Inconnu";
        String titreLivre = (livre != null) ? livre.getTitre() : "Inconnu";
        
        donnees[i][0] = e.getId();
        donnees[i][1] = nomEtudiant;
        donnees[i][2] = titreLivre;
        donnees[i][3] = sdf.format(e.getDateEmprunt());
        donnees[i][4] = sdf.format(e.getDateRetourPrevu());
        donnees[i][5] = e.getJoursRetard() + " jours";
    }
    
    JTable table = new JTable(donnees, colonnes);
    table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    table.setRowHeight(25);
    table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    
    // Colorier les lignes selon l'importance du retard
    table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected) {
                String joursStr = table.getValueAt(row, 5).toString().split(" ")[0];
                int jours = Integer.parseInt(joursStr);
                if (jours > 15) {
                    c.setBackground(new Color(255, 200, 200)); // Rouge
                } else if (jours > 7) {
                    c.setBackground(new Color(255, 235, 200)); // Orange clair
                } else {
                    c.setBackground(new Color(255, 255, 200)); // Jaune clair
                }
            }
            return c;
        }
    });
    
    JScrollPane scrollPane = new JScrollPane(table);
    scrollPane.setPreferredSize(new Dimension(800, 400));
    scrollPane.setBorder(BorderFactory.createLineBorder(COULEUR_DANGER, 2));
    
    JPanel panel = new JPanel(new BorderLayout());
    
    // En-tête avec titre et compteur
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setBackground(new Color(255, 240, 240));
    headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    
    JLabel titleLabel = new JLabel("⚠️ EMPRUNTS EN RETARD - " + retards.size() + " au total");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
    titleLabel.setForeground(COULEUR_DANGER);
    headerPanel.add(titleLabel, BorderLayout.WEST);
    
    panel.add(headerPanel, BorderLayout.NORTH);
    panel.add(scrollPane, BorderLayout.CENTER);
    
    JButton btnFermer = new JButton("Fermer");
    btnFermer.setBackground(COULEUR_PRINCIPALE);
    btnFermer.setForeground(Color.WHITE);
    btnFermer.setFocusPainted(false);
    btnFermer.setFont(new Font("Segoe UI", Font.BOLD, 12));
    btnFermer.addActionListener(e -> {
        Window window = SwingUtilities.getWindowAncestor(btnFermer);
        if (window != null) window.dispose();
    });
    
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    buttonPanel.setBackground(Color.WHITE);
    buttonPanel.add(btnFermer);
    panel.add(buttonPanel, BorderLayout.SOUTH);
    
    JDialog dialog = new JDialog();
    dialog.setTitle("⚠️ Liste des retards");
    dialog.setContentPane(panel);
    dialog.pack();
    dialog.setLocationRelativeTo(this);
    dialog.setModal(true);
    dialog.setVisible(true);
}

/**
 * Affiche la liste des pénalités dans une boîte de dialogue
 */
private void afficherListePenalites() {
    List<PenaliteBean> penalites = parent.getGestionPenalite().getListe();
    
    String[] colonnes = {"ID", "Étudiant", "Type", "Date début", "Date fin", "Statut", "Montant"};
    Object[][] donnees = new Object[penalites.size()][7];
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
    
    for (int i = 0; i < penalites.size(); i++) {
        PenaliteBean p = penalites.get(i);
        EtudiantBean etu = parent.getGestionEtudiant().trouverParId(p.getIdEtudiant());
        
        String nomEtudiant = (etu != null) ? etu.getPrenom() + " " + etu.getNom() : "Inconnu";
        
        donnees[i][0] = p.getId();
        donnees[i][1] = nomEtudiant;
        donnees[i][2] = p.getLibelleType();
        donnees[i][3] = sdf.format(p.getDateDebut());
        donnees[i][4] = sdf.format(p.getDateFin());
        donnees[i][5] = p.getStatut();
        donnees[i][6] = (p.getMontant() > 0) ? String.format("%,.0f FCFA", p.getMontant()) : "-";
    }
    
    JTable table = new JTable(donnees, colonnes);
    table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    table.setRowHeight(25);
    table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    
    // Colorier les lignes selon le statut
    table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected) {
                String statut = (String) table.getValueAt(row, 5);
                if (statut.contains("Active") || statut.contains("attente")) {
                    c.setBackground(new Color(255, 240, 240));
                } else if (statut.contains("Payée")) {
                    c.setBackground(new Color(240, 255, 240));
                } else {
                    c.setBackground(new Color(240, 240, 240));
                }
            }
            return c;
        }
    });
    
    JScrollPane scrollPane = new JScrollPane(table);
    scrollPane.setPreferredSize(new Dimension(900, 400));
    scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
    
    JPanel panel = new JPanel(new BorderLayout());
    panel.add(scrollPane, BorderLayout.CENTER);
    
    // Statistiques
    GestionPenalite.PenaliteStats stats = parent.getGestionPenalite().getStatistiques();
    
    JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
    statsPanel.setBackground(new Color(245, 245, 245));
    statsPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
    
    statsPanel.add(createStatLabel("📊 Total: " + stats.total, COULEUR_PRINCIPALE));
    statsPanel.add(createStatLabel("⚠️ Actives: " + stats.actives, COULEUR_ATTENTION));
    statsPanel.add(createStatLabel("💰 Amendes: " + String.format("%,.0f FCFA", stats.totalAmendes), COULEUR_ORANGE));
    statsPanel.add(createStatLabel("💳 Payées: " + String.format("%,.0f FCFA", stats.montantRecu), COULEUR_SUCCES));
    
    panel.add(statsPanel, BorderLayout.NORTH);
    
    JButton btnFermer = new JButton("Fermer");
    btnFermer.setBackground(COULEUR_PRINCIPALE);
    btnFermer.setForeground(Color.WHITE);
    btnFermer.setFocusPainted(false);
    btnFermer.setFont(new Font("Segoe UI", Font.BOLD, 12));
    btnFermer.addActionListener(e -> {
        Window window = SwingUtilities.getWindowAncestor(btnFermer);
        if (window != null) window.dispose();
    });
    
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    buttonPanel.setBackground(Color.WHITE);
    buttonPanel.add(btnFermer);
    panel.add(buttonPanel, BorderLayout.SOUTH);
    
    JDialog dialog = new JDialog();
    dialog.setTitle("⛔ Liste des pénalités");
    dialog.setContentPane(panel);
    dialog.pack();
    dialog.setLocationRelativeTo(this);
    dialog.setModal(true);
    dialog.setVisible(true);
}

/**
 * Affiche la liste des livres disponibles dans une boîte de dialogue
 */
private void afficherListeDisponibles() {
    List<LivreBean> disponibles = parent.getGestionLivre().getListe().stream()
        .filter(LivreBean::isDisponible)
        .collect(Collectors.toList());
    
    String[] colonnes = {"ID", "Titre", "Auteur", "ISBN"};
    Object[][] donnees = new Object[disponibles.size()][4];
    
    for (int i = 0; i < disponibles.size(); i++) {
        LivreBean l = disponibles.get(i);
        donnees[i][0] = l.getId();
        donnees[i][1] = l.getTitre();
        donnees[i][2] = l.getAuteur();
        donnees[i][3] = l.getIsbn();
    }
    
    JTable table = new JTable(donnees, colonnes);
    table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    table.setRowHeight(25);
    table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    
    // Alterner les couleurs des lignes
    table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected) {
                if (row % 2 == 0) {
                    c.setBackground(new Color(245, 255, 245));
                } else {
                    c.setBackground(Color.WHITE);
                }
            }
            return c;
        }
    });
    
    JScrollPane scrollPane = new JScrollPane(table);
    scrollPane.setPreferredSize(new Dimension(700, 400));
    scrollPane.setBorder(BorderFactory.createLineBorder(COULEUR_SUCCES, 2));
    
    JPanel panel = new JPanel(new BorderLayout());
    
    // En-tête
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setBackground(new Color(240, 255, 240));
    headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    
    JLabel titleLabel = new JLabel("✅ LIVRES DISPONIBLES - " + disponibles.size() + " titres");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
    titleLabel.setForeground(COULEUR_SUCCES);
    headerPanel.add(titleLabel, BorderLayout.WEST);
    
    panel.add(headerPanel, BorderLayout.NORTH);
    panel.add(scrollPane, BorderLayout.CENTER);
    
    JButton btnFermer = new JButton("Fermer");
    btnFermer.setBackground(COULEUR_PRINCIPALE);
    btnFermer.setForeground(Color.WHITE);
    btnFermer.setFocusPainted(false);
    btnFermer.setFont(new Font("Segoe UI", Font.BOLD, 12));
    btnFermer.addActionListener(e -> {
        Window window = SwingUtilities.getWindowAncestor(btnFermer);
        if (window != null) window.dispose();
    });
    
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    buttonPanel.setBackground(Color.WHITE);
    buttonPanel.add(btnFermer);
    panel.add(buttonPanel, BorderLayout.SOUTH);
    
    JDialog dialog = new JDialog();
    dialog.setTitle("✅ Livres disponibles");
    dialog.setContentPane(panel);
    dialog.pack();
    dialog.setLocationRelativeTo(this);
    dialog.setModal(true);
    dialog.setVisible(true);
}

/**
 * Met à jour les actions rapides pour inclure les nouvelles listes
 */
private void mettreAJourActionsRapides() {
    // Cette méthode peut être appelée pour rafraîchir le panneau des actions rapides
    // si vous voulez ajouter des boutons supplémentaires
}
/**
 * Démarre les timers pour l'actualisation automatique
 */
//private void startAutoRefresh() {
//    // Timer pour l'horloge (chaque seconde)
//    Timer clockTimer = new Timer(1000, e -> mettreAJourDate());
//    clockTimer.start();
//
//    // Timer pour les données (toutes les 30 secondes)
//    refreshTimer = new Timer(30000, e -> rafraichirDonnees());
//    refreshTimer.start();
//}

/**
 * Rafraîchit toutes les données du tableau de bord
 */

private void rafraichirDonnees() {
    // Récupérer les statistiques à jour
    StatistiqueBean stats = parent.getGestionStatistique().calculerStatistiques();
    
    int nbEtudiants = stats.getTotalEtudiants();
    int nbLivres = stats.getTotalLivres();
    long nbEmpruntsEnCours = stats.getTotalEmpruntsEnCours();
    long nbRetards = stats.getEmpruntsEnRetard();
    long nbPenalitesActives = stats.getTotalPenalitesActives();
    long nbLivresDisponibles = stats.getLivresDisponibles();

    if (statCards.size() >= 6) {
        statCards.get(0).updateValue(nbEtudiants);
        statCards.get(1).updateValue(nbLivres);
        statCards.get(2).updateValue(nbEmpruntsEnCours);
        statCards.get(3).updateValue(nbRetards);
        statCards.get(4).updateValue(nbPenalitesActives);
        statCards.get(5).updateValue(nbLivresDisponibles);
    }

    mettreAJourAlertes();
    revalidate();
    repaint();
}

/**
 * Met à jour la liste des alertes
 */
private void mettreAJourAlertes() {
    if (alertPanel == null) return;

    JPanel alertList = (JPanel) ((JScrollPane) alertPanel.getComponent(1)).getViewport().getView();
    alertList.removeAll();

    List<EmpruntBean> retards = parent.getGestionEmprunt().getEmpruntsEnRetard();
    List<PenaliteBean> penalites = parent.getGestionPenalite().getListe().stream()
        .filter(PenaliteBean::estEnCours)
        .limit(5)
        .collect(Collectors.toList());

    if (retards.isEmpty() && penalites.isEmpty()) {
        JLabel noAlert = new JLabel("✅ Aucune alerte pour le moment");
        noAlert.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        noAlert.setForeground(COULEUR_SUCCES);
        noAlert.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        alertList.add(noAlert);
    } else {
        for (EmpruntBean e : retards.stream().limit(3).collect(Collectors.toList())) {
            EtudiantBean etu = parent.getGestionEtudiant().trouverParId(e.getIdEtudiant());
            if (etu != null) {
                alertList.add(createAlertItem(
                    "⚠️ Retard",
                    etu.getPrenom() + " - " + e.getJoursRetard() + "j",
                    COULEUR_DANGER
                ));
            }
        }
        for (PenaliteBean p : penalites) {
            EtudiantBean etu = parent.getGestionEtudiant().trouverParId(p.getIdEtudiant());
            if (etu != null) {
                alertList.add(createAlertItem(
                    "⛔ Pénalité",
                    etu.getPrenom() + " - " + p.getJoursRestants() + "j restants",
                    COULEUR_ATTENTION
                ));
            }
        }
    }

    alertList.revalidate();
    alertList.repaint();
}

    private JPanel createAlertItem(String titre, String detail, Color couleur) {
        JPanel item = new JPanel(new BorderLayout(10, 0));
        item.setBackground(Color.WHITE);
        item.setBorder(BorderFactory.createEmptyBorder(8, 5, 8, 5));

        JLabel iconLabel = new JLabel("●");
        iconLabel.setForeground(couleur);
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        item.add(iconLabel, BorderLayout.WEST);

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setBackground(Color.WHITE);
        
        JLabel titreLabel = new JLabel(titre);
        titreLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        textPanel.add(titreLabel);
        
        JLabel detailLabel = new JLabel(detail);
        detailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        detailLabel.setForeground(Color.GRAY);
        textPanel.add(detailLabel);
        
        item.add(textPanel, BorderLayout.CENTER);

        return item;
    }

    private void afficherToutesAlertes() {
        List<EmpruntBean> retards = parent.getGestionEmprunt().getEmpruntsEnRetard();
        List<PenaliteBean> penalites = parent.getGestionPenalite().getListe().stream()
            .filter(PenaliteBean::estEnCours)
            .collect(Collectors.toList());

        StringBuilder sb = new StringBuilder();
        sb.append("📋 TOUTES LES ALERTES\n");
        sb.append("=".repeat(50)).append("\n\n");

        if (!retards.isEmpty()) {
            sb.append("⚠️ EMPRUNTS EN RETARD (").append(retards.size()).append(")\n");
            sb.append("-".repeat(30)).append("\n");
            for (EmpruntBean e : retards) {
                EtudiantBean etu = parent.getGestionEtudiant().trouverParId(e.getIdEtudiant());
                LivreBean livre = parent.getGestionLivre().trouverParId(e.getIdLivre());
                sb.append(String.format("• %s %s - %s (%d jours)\n",
                    etu != null ? etu.getPrenom() : "?", 
                    etu != null ? etu.getNom() : "?",
                    livre != null ? livre.getTitre() : "?",
                    e.getJoursRetard()));
            }
            sb.append("\n");
        }

        if (!penalites.isEmpty()) {
            sb.append("⛔ PÉNALITÉS ACTIVES (").append(penalites.size()).append(")\n");
            sb.append("-".repeat(30)).append("\n");
            for (PenaliteBean p : penalites) {
                EtudiantBean etu = parent.getGestionEtudiant().trouverParId(p.getIdEtudiant());
                sb.append(String.format("• %s %s - %s (%d jours restants)\n",
                    etu != null ? etu.getPrenom() : "?",
                    etu != null ? etu.getNom() : "?",
                    p.getRaison(),
                    p.getJoursRestants()));
            }
        }

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));

        JOptionPane.showMessageDialog(this, scrollPane, 
            "Toutes les alertes", JOptionPane.INFORMATION_MESSAGE);
    }

    public void rafraichirComplet() {
        Timer fadeTimer = new Timer(50, null);
        final float[] opacity = {1.0f};
        
        fadeTimer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                opacity[0] -= 0.1f;
                setBackground(new Color(COULEUR_FOND.getRed(), 
                    COULEUR_FOND.getGreen(), 
                    COULEUR_FOND.getBlue(), 
                    (int) (opacity[0] * 255)));
                
                if (opacity[0] <= 0) {
                    fadeTimer.stop();
                    rafraichirDonnees();
                    
                    Timer appearTimer = new Timer(50, null);
                    appearTimer.addActionListener(new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e2) {
                            opacity[0] += 0.1f;
                            setBackground(new Color(COULEUR_FOND.getRed(), 
                                COULEUR_FOND.getGreen(), 
                                COULEUR_FOND.getBlue(), 
                                (int) (opacity[0] * 255)));
                            
                            if (opacity[0] >= 1.0) {
                                appearTimer.stop();
                                setBackground(COULEUR_FOND);
                            }
                            repaint();
                        }
                    });
                    appearTimer.start();
                }
                repaint();
            }
        });
        
        fadeTimer.start();
    }
    
    // Classe interne pour les cartes de statistiques (version améliorée)
private class StatCard extends JPanel {
    private JLabel titreLabel;
    private JLabel valeurLabel;
    private JLabel sousTitreLabel;
    private Color couleur;
    private Runnable action;

    public StatCard(String titre, long valeur, Color couleur, String sousTitre, 
                    String tooltip, Runnable action) {
        this.couleur = couleur;
        this.action = action;
        
        setLayout(new BorderLayout(5, 5));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setToolTipText(tooltip);
        
        // Taille préférée pour garantir la visibilité
        setPreferredSize(new Dimension(200, 140));
        setMinimumSize(new Dimension(180, 120));
        setMaximumSize(new Dimension(250, 160));

        // Extraire l'icône et le texte
        String icone = titre.length() >= 2 ? titre.substring(0, 2) : "📌";
        String texte = titre.length() > 2 ? titre.substring(2).trim() : titre;

        // Panneau pour le titre avec icône
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        titlePanel.setOpaque(false);
        
        JLabel iconLabel = new JLabel(icone);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        iconLabel.setForeground(couleur);
        
        titreLabel = new JLabel(texte);
        titreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titreLabel.setForeground(Color.DARK_GRAY);
        
        titlePanel.add(iconLabel);
        titlePanel.add(titreLabel);
        add(titlePanel, BorderLayout.NORTH);

        // Valeur centrale bien visible
        valeurLabel = new JLabel(String.valueOf(valeur));
        valeurLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valeurLabel.setForeground(couleur);
        valeurLabel.setHorizontalAlignment(SwingConstants.CENTER);
        valeurLabel.setVerticalAlignment(SwingConstants.CENTER);
        add(valeurLabel, BorderLayout.CENTER);

        // Sous-titre
        sousTitreLabel = new JLabel(sousTitre);
        sousTitreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sousTitreLabel.setForeground(Color.GRAY);
        sousTitreLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(sousTitreLabel, BorderLayout.SOUTH);

        // Barre de couleur en bas
        JPanel colorBar = new JPanel();
        colorBar.setBackground(couleur);
        colorBar.setPreferredSize(new Dimension(0, 5));
        add(colorBar, BorderLayout.SOUTH);

        if (action != null) {
            addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    action.run();
                }
            });
        }
    }

    public void updateValue(long nouvelleValeur) {
        valeurLabel.setText(String.valueOf(nouvelleValeur));
    }
}
}

