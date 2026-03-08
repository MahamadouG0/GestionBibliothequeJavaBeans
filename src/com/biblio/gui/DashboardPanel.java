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

public class DashboardPanel extends JPanel {
    private BibliothequeGUI parent;
    private JLabel lblDate;
    private JLabel timeLabel;
    private JPanel statsGrid;
    private JPanel alertPanel;
    private JPanel quickActionsPanel;
    private JTabbedPane tabbedPane;
    private Timer refreshTimer;
    private List<StatCard> statCards = new java.util.ArrayList<>();
    
    // Couleurs modernes et professionnelles
    private final Color COULEUR_PRINCIPALE = new Color(41, 128, 185);      // Bleu
    private final Color COULEUR_SECONDAIRE = new Color(52, 73, 94);        // Gris foncé
    private final Color COULEUR_SUCCES = new Color(46, 204, 113);          // Vert
    private final Color COULEUR_ATTENTION = new Color(241, 196, 15);       // Jaune
    private final Color COULEUR_DANGER = new Color(231, 76, 60);           // Rouge
    private final Color COULEUR_VIOLET = new Color(155, 89, 182);          // Violet
    private final Color COULEUR_ORANGE = new Color(230, 126, 34);          // Orange
    private final Color COULEUR_TURQUOISE = new Color(26, 188, 156);       // Turquoise
    private final Color COULEUR_FOND = new Color(245, 245, 245);           // Gris très clair
    private final Color COULEUR_TEXTE_SOMBRE = new Color(44, 62, 80);      // Bleu nuit
    
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");

    public DashboardPanel(BibliothequeGUI parent) {
        this.parent = parent;
        setLayout(new BorderLayout(10, 10));
        setBackground(COULEUR_FOND);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        initUI();
        startAutoRefresh();
        rafraichirDonnees();
        
        // Ajouter un listener pour la responsivité
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                ajusterPourTaille(getWidth(), getHeight());
            }
        });
    }

    private void initUI() {
        // En-tête
        add(createHeader(), BorderLayout.NORTH);

        // Panneau central avec grille de statistiques et alertes
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setOpaque(false);
        
        // Grille de statistiques responsive
        statsGrid = new JPanel(new GridLayout(2, 3, 10, 10)) {
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                // Ajuster la hauteur en fonction de la largeur disponible
                int width = getParent().getWidth();
                if (width > 0) {
                    int cardHeight = Math.min(120, width / 8);
                    d.height = cardHeight * 2 + 10;
                }
                return d;
            }
        };
        statsGrid.setOpaque(false);
        creerCartesStatistiques();
        centerPanel.add(statsGrid, BorderLayout.CENTER);
        
        // Panneau d'alertes à droite (fixe)
        alertPanel = createAlertPanel();
        JPanel rightPanel = new JPanel(new BorderLayout(0, 10));
        rightPanel.setOpaque(false);
        rightPanel.setPreferredSize(new Dimension(300, 0));
        rightPanel.add(alertPanel, BorderLayout.CENTER);
        rightPanel.add(createQuickStats(), BorderLayout.SOUTH);
        
        centerPanel.add(rightPanel, BorderLayout.EAST);
        add(centerPanel, BorderLayout.CENTER);

        // Panneau du bas avec onglets
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabbedPane.setBackground(Color.WHITE);
        
        tabbedPane.addTab("Distribution", createChartPanel());
        tabbedPane.addTab("Tendances", createTrendsPanel());
        tabbedPane.addTab("Top livres", createPopularBooksPanel());
        tabbedPane.addTab("Performance", createMonthlyPerformance());
        tabbedPane.addTab("Statistiques", createAdvancedStats());
        tabbedPane.addTab("Actions", createQuickActionsPanel());

        add(tabbedPane, BorderLayout.SOUTH);
    }

    private void ajusterPourTaille(int width, int height) {
        // Ajuster le nombre de colonnes dans la grille selon la largeur
        if (width < 800 && statsGrid.getLayout() instanceof GridLayout) {
            GridLayout layout = (GridLayout) statsGrid.getLayout();
            if (layout.getColumns() != 2) {
                statsGrid.setLayout(new GridLayout(3, 2, 10, 10));
                statsGrid.revalidate();
            }
        } else if (width >= 800 && statsGrid.getLayout() instanceof GridLayout) {
            GridLayout layout = (GridLayout) statsGrid.getLayout();
            if (layout.getColumns() != 3) {
                statsGrid.setLayout(new GridLayout(2, 3, 10, 10));
                statsGrid.revalidate();
            }
        }
        
        // Ajuster la visibilité du panneau d'alertes
        if (width < 600 && alertPanel != null) {
            alertPanel.setVisible(false);
        } else if (alertPanel != null) {
            alertPanel.setVisible(true);
        }
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JLabel welcomeLabel = new JLabel("Tableau de Bord");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        welcomeLabel.setForeground(COULEUR_TEXTE_SOMBRE);

        JPanel dateTimePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        dateTimePanel.setOpaque(false);
        
        lblDate = new JLabel();
        lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblDate.setForeground(Color.GRAY);
        
        timeLabel = new JLabel();
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        timeLabel.setForeground(COULEUR_PRINCIPALE);
        
        JButton refreshBtn = new JButton("⟳");
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        refreshBtn.setBackground(COULEUR_PRINCIPALE);
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setBorderPainted(false);
        refreshBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshBtn.setPreferredSize(new Dimension(35, 35));
        refreshBtn.setToolTipText("Rafraîchir");
        refreshBtn.addActionListener(e -> rafraichirDonnees());
        
        refreshBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                refreshBtn.setBackground(COULEUR_PRINCIPALE.darker());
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

    private void creerCartesStatistiques() {
        statsGrid.removeAll();
        statCards.clear();

        int nbEtudiants = parent.getGestionEtudiant().getListe().size();
        int nbLivres = parent.getGestionLivre().getListe().size();
        long nbEmpruntsEnCours = parent.getGestionEmprunt().getListe().stream()
            .filter(e -> e.getDateRetourEffectif() == null).count();
        long nbRetards = parent.getGestionEmprunt().getEmpruntsEnRetard().size();
        long nbPenalitesActives = parent.getGestionPenalite().getStatistiques().actives;
        long nbLivresDisponibles = parent.getGestionLivre().getListe().stream()
            .filter(LivreBean::isDisponible).count();

        statCards.add(createStatCard("👥 Étudiants", nbEtudiants, COULEUR_PRINCIPALE, 
            () -> parent.cardLayout.show(parent.contentPanel, "étudiants")));
        
        statCards.add(createStatCard("📚 Livres", nbLivres, COULEUR_VIOLET, 
            () -> parent.cardLayout.show(parent.contentPanel, "livres")));
        
        statCards.add(createStatCard("📋 Emprunts", nbEmpruntsEnCours, COULEUR_SUCCES, 
            () -> parent.cardLayout.show(parent.contentPanel, "emprunts")));
        
        statCards.add(createStatCard("⚠️ Retards", nbRetards, COULEUR_DANGER, 
            () -> parent.cardLayout.show(parent.contentPanel, "emprunts")));
        
        statCards.add(createStatCard("⛔ Pénalités", nbPenalitesActives, COULEUR_ATTENTION, 
            () -> parent.cardLayout.show(parent.contentPanel, "pénalités")));
        
        statCards.add(createStatCard("✅ Disponibles", nbLivresDisponibles, COULEUR_TURQUOISE, 
            () -> parent.cardLayout.show(parent.contentPanel, "livres")));

        for (StatCard card : statCards) {
            statsGrid.add(card);
        }
    }

    private StatCard createStatCard(String titre, long valeur, Color couleur, Runnable action) {
        StatCard card = new StatCard(titre, valeur, couleur, action);
        
        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                card.setBackground(couleur);
                card.valeurLabel.setForeground(Color.WHITE);
                card.titreLabel.setForeground(Color.WHITE);
            }
            public void mouseExited(MouseEvent e) {
                card.setBackground(Color.WHITE);
                card.valeurLabel.setForeground(couleur);
                card.titreLabel.setForeground(Color.GRAY);
            }
        });
        
        return card;
    }

    // Classe interne pour les cartes de statistiques
    private class StatCard extends JPanel {
        private JLabel titreLabel;
        private JLabel valeurLabel;
        private Color couleur;
        private Runnable action;

        public StatCard(String titre, long valeur, Color couleur, Runnable action) {
            this.couleur = couleur;
            this.action = action;
            
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
            ));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            titreLabel = new JLabel(titre);
            titreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            titreLabel.setForeground(Color.GRAY);
            add(titreLabel, BorderLayout.NORTH);

            valeurLabel = new JLabel(String.valueOf(valeur));
            valeurLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
            valeurLabel.setForeground(couleur);
            valeurLabel.setHorizontalAlignment(SwingConstants.CENTER);
            add(valeurLabel, BorderLayout.CENTER);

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

    private JPanel createAlertPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel title = new JLabel("Alertes");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(COULEUR_TEXTE_SOMBRE);
        panel.add(title, BorderLayout.NORTH);

        JPanel alertList = new JPanel();
        alertList.setLayout(new BoxLayout(alertList, BoxLayout.Y_AXIS));
        alertList.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(alertList);
        scrollPane.setBorder(null);
        scrollPane.setPreferredSize(new Dimension(0, 200));
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton btnVoirTout = new JButton("Voir tout");
        btnVoirTout.setBackground(COULEUR_PRINCIPALE);
        btnVoirTout.setForeground(Color.WHITE);
        btnVoirTout.setFocusPainted(false);
        btnVoirTout.setBorderPainted(false);
        btnVoirTout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnVoirTout.addActionListener(e -> afficherToutesAlertes());
        panel.add(btnVoirTout, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createQuickStats() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        GestionPenalite.PenaliteStats stats = parent.getGestionPenalite().getStatistiques();
        
        panel.add(createQuickStatItem("Amendes", stats.totalAmendes + " F", COULEUR_ORANGE));
        panel.add(createQuickStatItem("Payées", stats.montantRecu + " F", COULEUR_SUCCES));
        panel.add(createQuickStatItem("Total", String.valueOf(stats.total), COULEUR_PRINCIPALE));
        panel.add(createQuickStatItem("Actives", String.valueOf(stats.actives), COULEUR_ATTENTION));

        return panel;
    }

    private JPanel createQuickStatItem(String titre, String valeur, Color couleur) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(Color.WHITE);
        
        JLabel titreLabel = new JLabel(titre);
        titreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        titreLabel.setForeground(Color.GRAY);
        item.add(titreLabel, BorderLayout.NORTH);
        
        JLabel valeurLabel = new JLabel(valeur);
        valeurLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        valeurLabel.setForeground(couleur);
        item.add(valeurLabel, BorderLayout.CENTER);
        
        return item;
    }

    private JPanel createChartPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Distribution des emprunts");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(title, BorderLayout.NORTH);

        JPanel chart = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight() - 30;
                
                List<EmpruntBean> emprunts = parent.getGestionEmprunt().getListe();
                long enCours = emprunts.stream()
                    .filter(e -> e.getDateRetourEffectif() == null && !e.isEstEnRetard())
                    .count();
                long enRetard = emprunts.stream()
                    .filter(e -> e.getDateRetourEffectif() == null && e.isEstEnRetard())
                    .count();
                long total = enCours + enRetard;

                if (total > 0) {
                    int y = 20;
                    int barHeight = 25;
                    
                    // Barre pour "En cours"
                    int widthEnCours = (int) ((double) enCours / total * (w - 100));
                    g2.setColor(COULEUR_SUCCES);
                    g2.fillRect(50, y, widthEnCours, barHeight);
                    g2.setColor(Color.BLACK);
                    g2.drawString("En cours: " + enCours, 50, y - 5);
                    
                    // Barre pour "En retard"
                    int widthEnRetard = (int) ((double) enRetard / total * (w - 100));
                    g2.setColor(COULEUR_DANGER);
                    g2.fillRect(50, y + barHeight + 10, widthEnRetard, barHeight);
                    g2.setColor(Color.BLACK);
                    g2.drawString("En retard: " + enRetard, 50, y + barHeight + 5);
                }
            }
        };
        chart.setPreferredSize(new Dimension(300, 120));
        panel.add(chart, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createTrendsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Tendances");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(3, 1, 5, 5));
        content.setBackground(Color.WHITE);
        
        content.add(new JLabel("📈 Activité en hausse"));
        content.add(new JLabel("📊 Moyenne: 15 emprunts/jour"));
        content.add(new JLabel("🔮 Prévision: 18 emprunts"));

        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createPopularBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Top livres");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(title, BorderLayout.NORTH);

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Color.WHITE);

        List<LivreBean> livres = parent.getGestionLivre().getListe().stream()
            .limit(3)
            .collect(Collectors.toList());

        for (LivreBean l : livres) {
            JPanel item = new JPanel(new BorderLayout());
            item.setBackground(Color.WHITE);
            item.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
            
            JLabel nameLabel = new JLabel("📖 " + l.getTitre());
            nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            item.add(nameLabel, BorderLayout.CENTER);
            
            JLabel dispoLabel = new JLabel(l.isDisponible() ? "✓" : "✗");
            dispoLabel.setForeground(l.isDisponible() ? COULEUR_SUCCES : COULEUR_DANGER);
            item.add(dispoLabel, BorderLayout.EAST);
            
            listPanel.add(item);
        }

        panel.add(new JScrollPane(listPanel), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMonthlyPerformance() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Performance");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(2, 2, 5, 5));
        content.setBackground(Color.WHITE);
        
        content.add(createPerfItem("Ce mois", "45", COULEUR_SUCCES));
        content.add(createPerfItem("Mois dernier", "38", COULEUR_PRINCIPALE));
        content.add(createPerfItem("Variation", "+18%", COULEUR_SUCCES));
        content.add(createPerfItem("Objectif", "50", COULEUR_ATTENTION));

        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createPerfItem(String label, String valeur, Color couleur) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        
        JLabel labelLabel = new JLabel(label);
        labelLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        labelLabel.setForeground(Color.GRAY);
        panel.add(labelLabel, BorderLayout.NORTH);
        
        JLabel valeurLabel = new JLabel(valeur);
        valeurLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        valeurLabel.setForeground(couleur);
        panel.add(valeurLabel, BorderLayout.CENTER);
        
        return panel;
    }

    private JPanel createAdvancedStats() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(createStatItem("Taux occup.", "65%", COULEUR_PRINCIPALE));
        panel.add(createStatItem("Moy./étu.", "2.3", COULEUR_VIOLET));
        panel.add(createStatItem("Durée moy.", "12j", COULEUR_ORANGE));
        panel.add(createStatItem("Ponctualité", "78%", COULEUR_SUCCES));

        return panel;
    }

    private JPanel createStatItem(String titre, String valeur, Color couleur) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(Color.WHITE);
        
        JLabel titreLabel = new JLabel(titre);
        titreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        titreLabel.setForeground(Color.GRAY);
        item.add(titreLabel, BorderLayout.NORTH);
        
        JLabel valeurLabel = new JLabel(valeur);
        valeurLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        valeurLabel.setForeground(couleur);
        item.add(valeurLabel, BorderLayout.CENTER);
        
        return item;
    }

//    private JPanel createQuickActionsPanel() {
//        quickActionsPanel = new JPanel(new GridLayout(2, 4, 5, 5));
//        quickActionsPanel.setBackground(Color.WHITE);
//        quickActionsPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
//
////        String[][] actions = {
////            {"➕", "Ajouter étudiant", COULEUR_PRINCIPALE, "étudiants"},
////            {"📕", "Ajouter livre", COULEUR_VIOLET, "livres"},
////            {"📋", "Nouvel emprunt", COULEUR_SUCCES, "emprunts"},
////            {"⛔", "Ajouter pénalité", COULEUR_ATTENTION, "pénalités"},
////            {"👥", "Liste étudiants", COULEUR_ORANGE, "étudiants"},
////            {"📚", "Liste livres", COULEUR_TURQUOISE, "livres"},
////            {"📊", "Rapport", COULEUR_PRINCIPALE, null},
////            {"⟳", "Actualiser", COULEUR_SECONDAIRE, null}
////        };
//// Remplacer ces lignes (vers la ligne 545-552)
//String[][] actions = {
//    {"➕", "Ajouter étudiant", "#3498db", "étudiants"},
//    {"📕", "Ajouter livre", "#9b59b6", "livres"},
//    {"📋", "Nouvel emprunt", "#2ecc71", "emprunts"},
//    {"⛔", "Ajouter pénalité", "#f39c12", "pénalités"},
//    {"👥", "Liste étudiants", "#e67e22", "étudiants"},
//    {"📚", "Liste livres", "#1abc9c", "livres"},
//    {"📊", "Rapport", "#3498db", null},
//    {"🔄", "Actualiser", "#34495e", null}
//};
//        for (String[] action : actions) {
//            JButton btn = createQuickActionButton(action[0], action[1], Color.decode(action[2]));
//            String targetPanel = action[3];
//            
//            if (targetPanel != null) {
//                if (action[1].contains("Ajouter") || action[1].contains("Nouvel")) {
//                    // Pour les actions d'ajout, on navigue puis on déclenche l'ajout
//                    btn.addActionListener(e -> {
//                        parent.cardLayout.show(parent.contentPanel, targetPanel);
//                        Timer timer = new Timer(100, ev -> {
//                            Component[] components = parent.contentPanel.getComponents();
//                            for (Component comp : components) {
//                                if (targetPanel.equals("étudiants") && comp instanceof EtudiantPanel) {
//                                    ((EtudiantPanel) comp).ajouterEtudiant();
//                                    break;
//                                } else if (targetPanel.equals("livres") && comp instanceof LivrePanel) {
//                                    ((LivrePanel) comp).ajouterLivre();
//                                    break;
//                                } else if (targetPanel.equals("emprunts") && comp instanceof EmpruntPanel) {
//                                    ((EmpruntPanel) comp).nouvelEmprunt();
//                                    break;
//                                } else if (targetPanel.equals("pénalités") && comp instanceof PenalitePanel) {
//                                    ((PenalitePanel) comp).ajouterSuspension();
//                                    break;
//                                }
//                            }
//                        });
//                        timer.setRepeats(false);
//                        timer.start();
//                    });
//                } else {
//                    // Pour la navigation simple
//                    btn.addActionListener(e -> parent.cardLayout.show(parent.contentPanel, targetPanel));
//                }
//            } else {
//                // Actions spéciales
//                if (action[1].equals("Rapport")) {
//                    btn.addActionListener(e -> afficherRapport());
//                } else if (action[1].equals("Actualiser")) {
//                    btn.addActionListener(e -> rafraichirDonnees());
//                }
//            }
//            
//            quickActionsPanel.add(btn);
//        }
//
//        return quickActionsPanel;
//    }

    private JPanel createQuickActionsPanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(Color.WHITE);
    panel.setBorder(BorderFactory.createCompoundBorder(
        new LineBorder(new Color(220, 220, 220), 1),
        BorderFactory.createEmptyBorder(10, 10, 10, 10)
    ));

    JLabel title = new JLabel("⚡ Actions rapides");
    title.setFont(new Font("Segoe UI", Font.BOLD, 14));
    title.setForeground(COULEUR_TEXTE_SOMBRE);
    panel.add(title, BorderLayout.NORTH);

    // Panneau avec 2 rangées de 4 boutons
    JPanel buttonGrid = new JPanel(new GridLayout(2, 4, 8, 8));
    buttonGrid.setOpaque(false);
    buttonGrid.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

    // Bouton Ajouter étudiant
    JButton btnAjoutEtudiant = createQuickActionButton("👤+", "Ajouter étudiant", COULEUR_PRINCIPALE);
    btnAjoutEtudiant.addActionListener(e -> afficherDialogueAjoutEtudiant());

    // Bouton Ajouter livre
    JButton btnAjoutLivre = createQuickActionButton("📕+", "Ajouter livre", COULEUR_VIOLET);
    btnAjoutLivre.addActionListener(e -> afficherDialogueAjoutLivre());

    // Bouton Nouvel emprunt
    JButton btnNouvelEmprunt = createQuickActionButton("📋+", "Nouvel emprunt", COULEUR_SUCCES);
    btnNouvelEmprunt.addActionListener(e -> afficherDialogueNouvelEmprunt());

    // Bouton Ajouter pénalité
    JButton btnAjoutPenalite = createQuickActionButton("⚠️+", "Ajouter pénalité", COULEUR_ATTENTION);
    btnAjoutPenalite.addActionListener(e -> afficherDialogueAjoutPenalite());

    // Bouton Voir étudiants
    JButton btnListeEtudiants = createQuickActionButton("👥", "Voir étudiants", COULEUR_ORANGE);
    btnListeEtudiants.addActionListener(e -> afficherDialogueListeEtudiants());

    // Bouton Voir livres
    JButton btnListeLivres = createQuickActionButton("📚", "Voir livres", COULEUR_TURQUOISE);
    btnListeLivres.addActionListener(e -> afficherDialogueListeLivres());

    // Bouton Voir emprunts
    JButton btnListeEmprunts = createQuickActionButton("📋", "Voir emprunts", COULEUR_PRINCIPALE);
    btnListeEmprunts.addActionListener(e -> afficherDialogueListeEmprunts());

    // Bouton Actualiser
    JButton btnRefresh = createQuickActionButton("🔄", "Actualiser", COULEUR_SECONDAIRE);
    btnRefresh.addActionListener(e -> rafraichirDonnees());

    buttonGrid.add(btnAjoutEtudiant);
    buttonGrid.add(btnAjoutLivre);
    buttonGrid.add(btnNouvelEmprunt);
    buttonGrid.add(btnAjoutPenalite);
    buttonGrid.add(btnListeEtudiants);
    buttonGrid.add(btnListeLivres);
    buttonGrid.add(btnListeEmprunts);
    buttonGrid.add(btnRefresh);

    panel.add(buttonGrid, BorderLayout.CENTER);
    
    return panel;
}
//    private JButton createQuickActionButton(String icon, String text, Color bgColor) {
//        JButton btn = new JButton(icon + " " + text);
//        btn.setBackground(bgColor);
//        btn.setForeground(Color.WHITE);
//        btn.setFocusPainted(false);
//        btn.setBorderPainted(false);
//        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
//        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
//        
//        btn.addMouseListener(new MouseAdapter() {
//            public void mouseEntered(MouseEvent evt) {
//                btn.setBackground(bgColor.brighter());
//            }
//            public void mouseExited(MouseEvent evt) {
//                btn.setBackground(bgColor);
//            }
//        });
//        
//        return btn;
//    }
    
    
    
    private JButton createQuickActionButton(String icon, String text, Color bgColor) {
    JButton btn = new JButton(icon + " " + text);
    btn.setBackground(bgColor);
    btn.setForeground(Color.WHITE);
    btn.setFocusPainted(false);
    btn.setBorderPainted(false);
    btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    btn.setToolTipText(text);
    btn.setPreferredSize(new Dimension(110, 40));
    
    btn.addMouseListener( new MouseAdapter() {
        public void mouseEntered(MouseEvent evt) {
            btn.setBackground(bgColor.brighter());
        }
        public void mouseExited(MouseEvent evt) {
            btn.setBackground(bgColor);
        }
    });
    
    return btn;
}
    

    
    
    
    
    
    
    
    private void afficherDialogueAjoutEtudiant() {
    JTextField nomField = new JTextField(15);
    JTextField prenomField = new JTextField(15);
    JTextField emailField = new JTextField(15);

    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    JLabel titleLabel = new JLabel("➕ Ajouter un nouvel étudiant");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
    titleLabel.setForeground(COULEUR_PRINCIPALE);
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.gridwidth = 2;
    panel.add(titleLabel, gbc);

    gbc.gridy = 1;
    gbc.gridwidth = 1;
    gbc.gridx = 0;
    panel.add(new JLabel("Nom:"), gbc);
    gbc.gridx = 1;
    panel.add(nomField, gbc);

    gbc.gridy = 2;
    gbc.gridx = 0;
    panel.add(new JLabel("Prénom:"), gbc);
    gbc.gridx = 1;
    panel.add(prenomField, gbc);

    gbc.gridy = 3;
    gbc.gridx = 0;
    panel.add(new JLabel("Email:"), gbc);
    gbc.gridx = 1;
    panel.add(emailField, gbc);

    int result = JOptionPane.showConfirmDialog(this, panel, 
        "Nouvel étudiant", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
    if (result == JOptionPane.OK_OPTION) {
        String nom = nomField.getText().trim();
        String prenom = prenomField.getText().trim();
        String email = emailField.getText().trim();
        
        if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Tous les champs doivent être remplis.", 
                "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
//        try {
//            parent.getGestionEtudiant().ajouterEtudiant(nom, prenom, email);
//            rafraichirDonnees();
//            showToast("Étudiant ajouté avec succès !", COULEUR_SUCCES);
//        } catch (IOException ex) {
//            showToast("Erreur: " + ex.getMessage(), COULEUR_DANGER);
//        }
    }
}

private void afficherDialogueAjoutLivre() {
    JTextField titreField = new JTextField(15);
    JTextField auteurField = new JTextField(15);
    JTextField isbnField = new JTextField(15);

    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    JLabel titleLabel = new JLabel("📕 Ajouter un nouveau livre");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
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

    int result = JOptionPane.showConfirmDialog(this, panel, 
        "Nouveau livre", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
    if (result == JOptionPane.OK_OPTION) {
        String titre = titreField.getText().trim();
        String auteur = auteurField.getText().trim();
        String isbn = isbnField.getText().trim();
        
        if (titre.isEmpty() || auteur.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Le titre et l'auteur sont obligatoires.", 
                "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
//        try {
//            parent.getGestionLivre().ajouterLivre(titre, auteur, isbn);
//            rafraichirDonnees();
//            showToast("Livre ajouté avec succès !", COULEUR_SUCCES);
//        } catch (IOException ex) {
//            showToast("Erreur: " + ex.getMessage(), COULEUR_DANGER);
//        }
    }
}

private void afficherDialogueNouvelEmprunt() {
    List<EtudiantBean> etudiants = parent.getGestionEtudiant().getListe();
    List<LivreBean> livresDispo = parent.getGestionLivre().getListe().stream()
        .filter(LivreBean::isDisponible)
        .collect(Collectors.toList());

//    if (etudiants.isEmpty()) {
//        showToast("Aucun étudiant enregistré !", COULEUR_ATTENTION);
//        return;
//    }
//    if (livresDispo.isEmpty()) {
//        showToast("Aucun livre disponible !", COULEUR_ATTENTION);
//        return;
//    }

    JComboBox<EtudiantBean> comboEtudiant = new JComboBox<>(etudiants.toArray(new EtudiantBean[0]));
    JComboBox<LivreBean> comboLivre = new JComboBox<>(livresDispo.toArray(new LivreBean[0]));
    JSpinner spinnerDuree = new JSpinner(new SpinnerNumberModel(15, 1, 30, 1));

    // Personnaliser l'affichage
    comboEtudiant.setRenderer(new DefaultListCellRenderer() {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, 
                int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof EtudiantBean) {
                EtudiantBean e = (EtudiantBean) value;
                setText(e.getPrenom() + " " + e.getNom() + " (" + e.getEmail() + ")");
            }
            return this;
        }
    });

    comboLivre.setRenderer(new DefaultListCellRenderer() {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, 
                int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof LivreBean) {
                LivreBean l = (LivreBean) value;
                setText(l.getTitre() + " - " + l.getAuteur());
            }
            return this;
        }
    });

    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    JLabel titleLabel = new JLabel("📋 Nouvel emprunt");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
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

//        try {
//            boolean ok = parent.getGestionEmprunt().emprunter(etu.getId(), livre.getId(), duree);
//            if (ok) {
//                rafraichirDonnees();
//                showToast("Emprunt enregistré avec succès !", COULEUR_SUCCES);
//            } else {
//                showToast("Échec de l'emprunt (étudiant pénalisé)", COULEUR_ATTENTION);
//            }
//        } catch (IOException ex) {
//            showToast("Erreur: " + ex.getMessage(), COULEUR_DANGER);
//        }
    }
}

private void afficherDialogueAjoutPenalite() {
    List<EtudiantBean> etudiants = parent.getGestionEtudiant().getListe();
    
    if (etudiants.isEmpty()) {
//        showToast("Aucun étudiant enregistré !", COULEUR_ATTENTION);
        return;
    }

    JComboBox<EtudiantBean> comboEtudiant = new JComboBox<>(etudiants.toArray(new EtudiantBean[0]));
    JComboBox<String> comboType = new JComboBox<>(new String[]{
        "Suspension", "Amende"
    });
    JSpinner spinnerDuree = new JSpinner(new SpinnerNumberModel(7, 1, 30, 1));
    JSpinner spinnerMontant = new JSpinner(new SpinnerNumberModel(5000, 1000, 100000, 1000));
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
    panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    JLabel titleLabel = new JLabel("⚠️ Ajouter une pénalité");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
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
        String raison = txtRaison.getText().trim();
        
        if (raison.isEmpty()) {
            raison = "Pénalité manuelle";
        }
        
        try {
            if ("Suspension".equals(type)) {
                int duree = (int) spinnerDuree.getValue();
                parent.getGestionPenalite().ajouterPenalite(etu.getId(), duree, raison);
//                showToast("Suspension ajoutée avec succès !", COULEUR_SUCCES);
            } else {
                double montant = (int) spinnerMontant.getValue();
                parent.getGestionPenalite().ajouterAmende(etu.getId(), montant, raison);
//                showToast("Amende ajoutée avec succès !", COULEUR_SUCCES);
            }
            rafraichirDonnees();
        } catch (IOException ex) {
//            showToast("Erreur: " + ex.getMessage(), COULEUR_DANGER);
        }
    }
}

private void afficherDialogueListeEtudiants() {
    List<EtudiantBean> etudiants = parent.getGestionEtudiant().getListe();
    
    String[] colonnes = {"ID", "Nom", "Prénom", "Email", "Emprunts"};
    Object[][] donnees = new Object[etudiants.size()][5];
    
    for (int i = 0; i < etudiants.size(); i++) {
        EtudiantBean e = etudiants.get(i);
        donnees[i][0] = e.getId();
        donnees[i][1] = e.getNom();
        donnees[i][2] = e.getPrenom();
        donnees[i][3] = e.getEmail();
        donnees[i][4] = e.getEmpruntsEnCours().size();
    }
    
    JTable table = new JTable(donnees, colonnes);
    table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    table.setRowHeight(25);
    table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    
    JScrollPane scrollPane = new JScrollPane(table);
    scrollPane.setPreferredSize(new Dimension(600, 300));
    scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
    
    // Ajouter un bouton de fermeture
    JPanel panel = new JPanel(new BorderLayout());
    panel.add(scrollPane, BorderLayout.CENTER);
    
    JButton btnFermer = new JButton("Fermer");
    btnFermer.addActionListener(e -> {
        Window window = SwingUtilities.getWindowAncestor(btnFermer);
        if (window != null) window.dispose();
    });
    
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    buttonPanel.add(btnFermer);
    panel.add(buttonPanel, BorderLayout.SOUTH);
    
    JDialog dialog = new JDialog();
    dialog.setTitle("👥 Liste des étudiants");
    dialog.setContentPane(panel);
    dialog.pack();
    dialog.setLocationRelativeTo(this);
    dialog.setModal(true);
    dialog.setVisible(true);
}

private void afficherDialogueListeLivres() {
    List<LivreBean> livres = parent.getGestionLivre().getListe();
    
    String[] colonnes = {"ID", "Titre", "Auteur", "ISBN", "Disponible"};
    Object[][] donnees = new Object[livres.size()][5];
    
    for (int i = 0; i < livres.size(); i++) {
        LivreBean l = livres.get(i);
        donnees[i][0] = l.getId();
        donnees[i][1] = l.getTitre();
        donnees[i][2] = l.getAuteur();
        donnees[i][3] = l.getIsbn();
        donnees[i][4] = l.isDisponible() ? "✓ Oui" : "✗ Non";
    }
    
    JTable table = new JTable(donnees, colonnes);
    table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    table.setRowHeight(25);
    table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    
    JScrollPane scrollPane = new JScrollPane(table);
    scrollPane.setPreferredSize(new Dimension(700, 300));
    scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
    
    JPanel panel = new JPanel(new BorderLayout());
    panel.add(scrollPane, BorderLayout.CENTER);
    
    JButton btnFermer = new JButton("Fermer");
    btnFermer.addActionListener(e -> {
        Window window = SwingUtilities.getWindowAncestor(btnFermer);
        if (window != null) window.dispose();
    });
    
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    buttonPanel.add(btnFermer);
    panel.add(buttonPanel, BorderLayout.SOUTH);
    
    JDialog dialog = new JDialog();
    dialog.setTitle("📚 Liste des livres");
    dialog.setContentPane(panel);
    dialog.pack();
    dialog.setLocationRelativeTo(this);
    dialog.setModal(true);
    dialog.setVisible(true);
}

private void afficherDialogueListeEmprunts() {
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
    
    JScrollPane scrollPane = new JScrollPane(table);
    scrollPane.setPreferredSize(new Dimension(800, 300));
    scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
    
    JPanel panel = new JPanel(new BorderLayout());
    panel.add(scrollPane, BorderLayout.CENTER);
    
    JButton btnFermer = new JButton("Fermer");
    btnFermer.addActionListener(e -> {
        Window window = SwingUtilities.getWindowAncestor(btnFermer);
        if (window != null) window.dispose();
    });
    
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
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
    private void afficherRapport() {
        try {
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
            scrollPane.setPreferredSize(new Dimension(500, 400));
            
            JOptionPane.showMessageDialog(this, scrollPane, 
                "Rapport", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Erreur: " + e.getMessage(), 
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void startAutoRefresh() {
        Timer clockTimer = new Timer(1000, e -> mettreAJourDate());
        clockTimer.start();

        refreshTimer = new Timer(30000, e -> rafraichirDonnees());
        refreshTimer.start();
    }

    private void rafraichirDonnees() {
        creerCartesStatistiques();
        mettreAJourAlertes();
        revalidate();
        repaint();
    }

    private void mettreAJourAlertes() {
        if (alertPanel == null) return;

        JPanel alertList = (JPanel) ((JScrollPane) alertPanel.getComponent(1)).getViewport().getView();
        alertList.removeAll();

        List<EmpruntBean> retards = parent.getGestionEmprunt().getEmpruntsEnRetard();

        if (retards.isEmpty()) {
            JLabel noAlert = new JLabel("Aucune alerte");
            noAlert.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            noAlert.setForeground(COULEUR_SUCCES);
            alertList.add(noAlert);
        } else {
            for (EmpruntBean e : retards.stream().limit(3).collect(Collectors.toList())) {
                EtudiantBean etu = parent.getGestionEtudiant().trouverParId(e.getIdEtudiant());
                if (etu != null) {
                    alertList.add(createAlertItem(
                        "⚠️ Retard",
                        etu.getPrenom() + " - " + e.getJoursRetard() + "j"
                    ));
                }
            }
        }

        alertList.revalidate();
        alertList.repaint();
    }

    private JPanel createAlertItem(String titre, String detail) {
        JPanel item = new JPanel(new BorderLayout(5, 0));
        item.setBackground(Color.WHITE);
        item.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JLabel titreLabel = new JLabel(titre);
        titreLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        item.add(titreLabel, BorderLayout.WEST);

        JLabel detailLabel = new JLabel(detail);
        detailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        detailLabel.setForeground(Color.GRAY);
        item.add(detailLabel, BorderLayout.CENTER);

        return item;
    }

    private void afficherToutesAlertes() {
        List<EmpruntBean> retards = parent.getGestionEmprunt().getEmpruntsEnRetard();

        StringBuilder sb = new StringBuilder();
        sb.append("LISTE DES RETARDS\n");
        sb.append("================\n\n");

        if (retards.isEmpty()) {
            sb.append("Aucun retard");
        } else {
            for (EmpruntBean e : retards) {
                EtudiantBean etu = parent.getGestionEtudiant().trouverParId(e.getIdEtudiant());
                LivreBean livre = parent.getGestionLivre().trouverParId(e.getIdLivre());
                sb.append(String.format("• %s - %s (%d jours)\n",
                    etu != null ? etu.getPrenom() + " " + etu.getNom() : "?",
                    livre != null ? livre.getTitre() : "?",
                    e.getJoursRetard()));
            }
        }

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(textArea), 
            "Alertes", JOptionPane.INFORMATION_MESSAGE);
    }
}