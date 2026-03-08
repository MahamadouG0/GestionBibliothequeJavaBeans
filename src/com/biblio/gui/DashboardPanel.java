package com.biblio.gui;

import com.biblio.gestion.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import com.biblio.beans.*;

public class DashboardPanel extends JPanel {
    private BibliothequeGUI parent;
    private JLabel lblDate;
    private JPanel statsGrid;
    private JPanel alertPanel;
    private JPanel chartPanel;
    private JPanel quickActionsPanel;
    private Timer refreshTimer;
    
    // Couleurs améliorées avec dégradés
    private final Color COULEUR_PRINCIPALE = new Color(41, 128, 185);
    private final Color COULEUR_PRINCIPALE_FONCE = new Color(31, 97, 144);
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
    
    // Composants pour mise à jour dynamique
    private JLabel timeLabel;
    private List<StatCard> statCards = new java.util.ArrayList<>();

    public DashboardPanel(BibliothequeGUI parent) {
        this.parent = parent;
        setLayout(new BorderLayout(15, 15));
        setBackground(COULEUR_FOND);
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // Initialiser les composants
        initUI();
        
        // Démarrer les mises à jour automatiques
        startAutoRefresh();
        
        // Charger les données initiales
        rafraichirDonnees();
    }

    private void initUI() {
        // En-tête avec date et heure dynamique
        add(createHeader(), BorderLayout.NORTH);

        // Panneau central avec grille de statistiques
        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setOpaque(false);
        
        // Grille de statistiques
        statsGrid = createStatsGrid();
        centerPanel.add(statsGrid, BorderLayout.CENTER);
        
        // Panneau d'alertes à droite
        alertPanel = createAlertPanel();
        JPanel rightPanel = new JPanel(new BorderLayout(0, 15));
        rightPanel.setOpaque(false);
        rightPanel.setPreferredSize(new Dimension(350, 0));
        rightPanel.add(alertPanel, BorderLayout.CENTER);
        rightPanel.add(createQuickStats(), BorderLayout.SOUTH);
        
        centerPanel.add(rightPanel, BorderLayout.EAST);
        
        add(centerPanel, BorderLayout.CENTER);

        // Panneau du bas avec graphiques et actions rapides
        JPanel bottomPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        
        chartPanel = createChartPanel();
        bottomPanel.add(chartPanel);
        
        quickActionsPanel = createQuickActionsPanel();
        bottomPanel.add(quickActionsPanel);
        
        bottomPanel.add(createActivitySummary());
        
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Titre avec icône
        JLabel welcomeLabel = new JLabel("🏠 Tableau de Bord");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcomeLabel.setForeground(COULEUR_TEXTE_SOMBRE);

        // Panneau de date et heure
        JPanel dateTimePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        dateTimePanel.setOpaque(false);
        
        lblDate = new JLabel();
        lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblDate.setForeground(Color.GRAY);
        
        timeLabel = new JLabel();
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        timeLabel.setForeground(COULEUR_PRINCIPALE);
        
        dateTimePanel.add(lblDate);
        dateTimePanel.add(new JLabel("|"));
        dateTimePanel.add(timeLabel);
        
        // Bouton de rafraîchissement
        JButton refreshBtn = new JButton("🔄");
        refreshBtn.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        refreshBtn.setBackground(COULEUR_PRINCIPALE);
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setBorderPainted(false);
        refreshBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshBtn.setPreferredSize(new Dimension(40, 40));
        refreshBtn.setToolTipText("Rafraîchir les données");
        refreshBtn.addActionListener(e -> rafraichirDonnees());
        
        // Effet hover
        refreshBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                refreshBtn.setBackground(COULEUR_PRINCIPALE_FONCE);
            }
            public void mouseExited(MouseEvent e) {
                refreshBtn.setBackground(COULEUR_PRINCIPALE);
            }
        });
        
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

        // Récupérer les statistiques en temps réel
        int nbEtudiants = parent.getGestionEtudiant().getListe().size();
        int nbLivres = parent.getGestionLivre().getListe().size();
        long nbEmpruntsEnCours = parent.getGestionEmprunt().getListe().stream()
            .filter(e -> e.getDateRetourEffectif() == null).count();
        long nbRetards = parent.getGestionEmprunt().getEmpruntsEnRetard().size();
        long nbPenalitesActives = parent.getGestionPenalite().getStatistiques().actives;
        long nbLivresDisponibles = parent.getGestionLivre().getListe().stream()
            .filter(LivreBean::isDisponible).count();

        // Créer les cartes avec des couleurs distinctes
        statCards.add(createStatCard("👥 Étudiants", nbEtudiants, COULEUR_PRINCIPALE, 
            "Inscrits", "Voir la liste des étudiants", this::afficherEtudiants));
        
        statCards.add(createStatCard("📚 Livres", nbLivres, COULEUR_VIOLET, 
            "Dans la bibliothèque", "Voir le catalogue", this::afficherLivres));
        
        statCards.add(createStatCard("📋 Emprunts", nbEmpruntsEnCours, COULEUR_SUCCES, 
            "En cours", "Gérer les emprunts", this::afficherEmprunts));
        
        statCards.add(createStatCard("⚠️ Retards", nbRetards, COULEUR_DANGER, 
            "À traiter", "Voir les retards", this::afficherRetards));
        
        statCards.add(createStatCard("⛔ Pénalités", nbPenalitesActives, COULEUR_ATTENTION, 
            "Actives", "Gérer les pénalités", this::afficherPenalites));
        
        statCards.add(createStatCard("✅ Disponibles", nbLivresDisponibles, COULEUR_TURQUOISE, 
            "Livres", "Livres disponibles", this::afficherLivresDisponibles));

        for (StatCard card : statCards) {
            grid.add(card);
        }

        return grid;
    }

    private StatCard createStatCard(String titre, long valeur, Color couleur, 
                                    String sousTitre, String tooltip, Runnable action) {
        StatCard card = new StatCard(titre, valeur, couleur, sousTitre, tooltip, action);
        
        // Animation au survol
        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                card.setBackground(couleur.brighter());
                card.valeurLabel.setForeground(Color.WHITE);
                card.titreLabel.setForeground(Color.WHITE);
                card.sousTitreLabel.setForeground(Color.WHITE);
            }
            public void mouseExited(MouseEvent e) {
                card.setBackground(Color.WHITE);
                card.valeurLabel.setForeground(couleur);
                card.titreLabel.setForeground(Color.GRAY);
                card.sousTitreLabel.setForeground(Color.GRAY);
            }
        });
        
        return card;
    }

    // Classe interne pour les cartes de statistiques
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
            
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(230, 230, 230), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setToolTipText(tooltip);

            titreLabel = new JLabel(titre);
            titreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            titreLabel.setForeground(Color.GRAY);
            add(titreLabel, BorderLayout.NORTH);

            valeurLabel = new JLabel(String.valueOf(valeur));
            valeurLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
            valeurLabel.setForeground(couleur);
            valeurLabel.setHorizontalAlignment(SwingConstants.CENTER);
            add(valeurLabel, BorderLayout.CENTER);

            sousTitreLabel = new JLabel(sousTitre);
            sousTitreLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            sousTitreLabel.setForeground(Color.GRAY);
            sousTitreLabel.setHorizontalAlignment(SwingConstants.CENTER);
            add(sousTitreLabel, BorderLayout.SOUTH);

            // Barre de couleur
            JPanel colorBar = new JPanel();
            colorBar.setBackground(couleur);
            colorBar.setPreferredSize(new Dimension(0, 5));
            add(colorBar, BorderLayout.SOUTH);

            addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    if (action != null) action.run();
                }
            });
        }

        public void updateValue(long nouvelleValeur) {
            valeurLabel.setText(String.valueOf(nouvelleValeur));
        }
    }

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
        
        // Effet hover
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

        // Graphique circulaire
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
                    
                    // En cours
                    int enCoursAngle = (int) Math.round(360.0 * enCours / total);
                    g2.setColor(COULEUR_SUCCES);
                    g2.fillArc(x, y, size, size, startAngle, enCoursAngle);
                    
                    // En retard
                    startAngle += enCoursAngle;
                    int enRetardAngle = (int) Math.round(360.0 * enRetard / total);
                    g2.setColor(COULEUR_DANGER);
                    g2.fillArc(x, y, size, size, startAngle, enRetardAngle);
                    
                    // Terminés
                    startAngle += enRetardAngle;
                    g2.setColor(COULEUR_PRINCIPALE);
                    g2.fillArc(x, y, size, size, startAngle, 360 - startAngle);

                    // Légende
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

    private JPanel createQuickActionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel title = new JLabel("⚡ Actions rapides");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(COULEUR_TEXTE_SOMBRE);
        panel.add(title, BorderLayout.NORTH);

        JPanel buttonGrid = new JPanel(new GridLayout(3, 2, 10, 10));
        buttonGrid.setOpaque(false);
        buttonGrid.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        ActionButton[] actions = {
            new ActionButton("➕ Étudiant", COULEUR_PRINCIPALE, this::afficherAjoutEtudiant),
            new ActionButton("📕 Livre", COULEUR_VIOLET, this::afficherAjoutLivre),
            new ActionButton("📋 Emprunt", COULEUR_SUCCES, this::afficherNouvelEmprunt),
            new ActionButton("⛔ Pénalité", COULEUR_ATTENTION, this::afficherAjoutPenalite),
            new ActionButton("📊 Rapport", COULEUR_ORANGE, this::afficherRapport),
            new ActionButton("🔄 Actualiser", COULEUR_TURQUOISE, this::rafraichirDonnees)
        };

        for (ActionButton btn : actions) {
            buttonGrid.add(btn);
        }

        panel.add(buttonGrid, BorderLayout.CENTER);
        return panel;
    }

    // Classe interne pour les boutons d'action
    private class ActionButton extends JButton {
        public ActionButton(String text, Color bgColor, Runnable action) {
            super(text);
            setBackground(bgColor);
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(100, 35));
            
            addActionListener(e -> action.run());
            
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    setBackground(bgColor.brighter());
                }
                public void mouseExited(MouseEvent e) {
                    setBackground(bgColor);
                }
            });
        }
    }

    private JPanel createActivitySummary() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel title = new JLabel("📋 Dernières activités");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(COULEUR_TEXTE_SOMBRE);
        panel.add(title, BorderLayout.NORTH);

        JPanel activityList = new JPanel();
        activityList.setLayout(new BoxLayout(activityList, BoxLayout.Y_AXIS));
        activityList.setBackground(Color.WHITE);

        // Récupérer les dernières activités
        parent.getGestionEmprunt().getListe().stream()
            .sorted((e1, e2) -> e2.getDateEmprunt().compareTo(e1.getDateEmprunt()))
            .limit(5)
            .forEach(e -> {
                EtudiantBean etu = parent.getGestionEtudiant().trouverParId(e.getIdEtudiant());
                LivreBean livre = parent.getGestionLivre().trouverParId(e.getIdLivre());
                if (etu != null && livre != null) {
                    activityList.add(createActivityItem(
                        etu.getPrenom() + " " + etu.getNom(),
                        livre.getTitre(),
                        e.getDateEmprunt()
                    ));
                }
            });

        panel.add(new JScrollPane(activityList), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createActivityItem(String etudiant, String livre, Date date) {
        JPanel item = new JPanel(new BorderLayout(10, 0));
        item.setBackground(Color.WHITE);
        item.setBorder(BorderFactory.createEmptyBorder(8, 5, 8, 5));

        JLabel iconLabel = new JLabel("📌");
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        item.add(iconLabel, BorderLayout.WEST);

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setBackground(Color.WHITE);
        
        JLabel etuLabel = new JLabel(etudiant);
        etuLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        textPanel.add(etuLabel);
        
        JLabel livreLabel = new JLabel(livre);
        livreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        livreLabel.setForeground(Color.GRAY);
        textPanel.add(livreLabel);
        
        item.add(textPanel, BorderLayout.CENTER);

        JLabel dateLabel = new JLabel(new SimpleDateFormat("HH:mm").format(date));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        dateLabel.setForeground(Color.GRAY);
        item.add(dateLabel, BorderLayout.EAST);

        return item;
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

    private void startAutoRefresh() {
        // Timer pour l'horloge (seconde)
        Timer clockTimer = new Timer(1000, e -> mettreAJourDate());
        clockTimer.start();

        // Timer pour les données (30 secondes)
        refreshTimer = new Timer(30000, e -> rafraichirDonnees());
        refreshTimer.start();
    }

    private void rafraichirDonnees() {
        // Mettre à jour les statistiques
        int nbEtudiants = parent.getGestionEtudiant().getListe().size();
        int nbLivres = parent.getGestionLivre().getListe().size();
        long nbEmpruntsEnCours = parent.getGestionEmprunt().getListe().stream()
            .filter(e -> e.getDateRetourEffectif() == null).count();
        long nbRetards = parent.getGestionEmprunt().getEmpruntsEnRetard().size();
        long nbPenalitesActives = parent.getGestionPenalite().getStatistiques().actives;
        long nbLivresDisponibles = parent.getGestionLivre().getListe().stream()
            .filter(LivreBean::isDisponible).count();

        // Mettre à jour les cartes
        if (statCards.size() >= 6) {
            statCards.get(0).updateValue(nbEtudiants);
            statCards.get(1).updateValue(nbLivres);
            statCards.get(2).updateValue(nbEmpruntsEnCours);
            statCards.get(3).updateValue(nbRetards);
            statCards.get(4).updateValue(nbPenalitesActives);
            statCards.get(5).updateValue(nbLivresDisponibles);
        }

        // Mettre à jour les alertes
        mettreAJourAlertes();
        
        // Redessiner les composants
        revalidate();
        repaint();
    }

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

    // Actions de navigation
    private void afficherEtudiants() { parent.cardLayout.show(parent.contentPanel, "étudiants"); }
    private void afficherLivres() { parent.cardLayout.show(parent.contentPanel, "livres"); }
    private void afficherEmprunts() { parent.cardLayout.show(parent.contentPanel, "emprunts"); }
    private void afficherRetards() { parent.cardLayout.show(parent.contentPanel, "emprunts"); }
    private void afficherPenalites() { parent.cardLayout.show(parent.contentPanel, "pénalités"); }
    private void afficherLivresDisponibles() { parent.cardLayout.show(parent.contentPanel, "livres"); }
    private void afficherAjoutEtudiant() { parent.cardLayout.show(parent.contentPanel, "étudiants"); }
    private void afficherAjoutLivre() { parent.cardLayout.show(parent.contentPanel, "livres"); }
    private void afficherNouvelEmprunt() { parent.cardLayout.show(parent.contentPanel, "emprunts"); }
    private void afficherAjoutPenalite() { parent.cardLayout.show(parent.contentPanel, "pénalités"); }
    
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
    
    // Ajoutez ces méthodes à la suite de la classe DashboardPanel

/**
 * Panneau de tendances et prévisions
 */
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

    // Calculer les tendances
    List<EmpruntBean> emprunts = parent.getGestionEmprunt().getListe();
    
    // Emprunts par jour de la semaine (simulé)
    int[] empruntsParJour = new int[7];
    for (EmpruntBean e : emprunts) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTime(e.getDateEmprunt());
        int jour = cal.get(java.util.Calendar.DAY_OF_WEEK) - 1;
        if (jour >= 0 && jour < 7) {
            empruntsParJour[jour]++;
        }
    }

    // Prévision pour la semaine prochaine
    double moyenne = 0;
    int totalEmprunts = 0;
    for (int val : empruntsParJour) {
        totalEmprunts += val;
    }
    if (totalEmprunts > 0) {
        moyenne = (double) totalEmprunts / 7;
    }
    int prevision = (int) Math.round(moyenne * 1.1); // +10% de croissance estimée

    JPanel trendsContent = new JPanel(new GridLayout(3, 1, 5, 5));
    trendsContent.setBackground(Color.WHITE);
    trendsContent.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

    // Tendance à la hausse/baissse
    boolean enHausse = prevision > moyenne;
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

    // Taux de croissance
    double croissance = moyenne > 0 ? ((prevision - moyenne) / moyenne * 100) : 0;
    trendsContent.add(createTrendItem(
        "📈 Croissance estimée",
        String.format("%+.1f%%", croissance),
        croissance >= 0 ? COULEUR_SUCCES : COULEUR_DANGER
    ));

    panel.add(trendsContent, BorderLayout.CENTER);

    // Petit graphique en ligne
    JPanel miniChart = new JPanel() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int points = empruntsParJour.length;
            
            if (width <= 20 || height <= 20) return;

            int[] xPoints = new int[points];
            int[] yPoints = new int[points];
            
            int max = 1;
            for (int val : empruntsParJour) {
                if (val > max) max = val;
            }

            for (int i = 0; i < points; i++) {
                xPoints[i] = 20 + i * (width - 40) / (points - 1);
                yPoints[i] = height - 20 - (int)((double)empruntsParJour[i] / max * (height - 40));
            }

            // Dessiner la ligne
            g2.setColor(COULEUR_PRINCIPALE);
            g2.setStroke(new BasicStroke(2));
            g2.drawPolyline(xPoints, yPoints, points);

            // Dessiner les points
            g2.setColor(Color.WHITE);
            for (int i = 0; i < points; i++) {
                g2.fillOval(xPoints[i] - 3, yPoints[i] - 3, 6, 6);
                g2.setColor(COULEUR_PRINCIPALE);
                g2.drawOval(xPoints[i] - 3, yPoints[i] - 3, 6, 6);
                g2.setColor(Color.WHITE);
            }
        }
    };
    miniChart.setPreferredSize(new Dimension(250, 80));
    miniChart.setBackground(Color.WHITE);
    panel.add(miniChart, BorderLayout.SOUTH);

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

/**
 * Panneau des livres les plus populaires
 */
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

    // Compter les emprunts par livre
    java.util.Map<Integer, Long> empruntsParLivre = parent.getGestionEmprunt().getListe().stream()
        .collect(Collectors.groupingBy(EmpruntBean::getIdLivre, Collectors.counting()));

    // Trier et prendre les 5 premiers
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

//    JLabel dispoLabel = new JLabel(livre.isDisponible() ? "✓" : "✗");
//    dispoLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
//    dispoLabel.setForeground(livre.isDisponible() ? COULEUR_SUCCES : COULEUR_ATTENTION);
//    item.add(dispoLabel, BorderLayout.EAST);

    return item;
}

/**
 * Panneau des statistiques avancées
 */
private JPanel createAdvancedStats() {
    JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
    panel.setBackground(Color.WHITE);
    panel.setBorder(BorderFactory.createCompoundBorder(
        new LineBorder(new Color(230, 230, 230), 1),
        BorderFactory.createEmptyBorder(15, 15, 15, 15)
    ));

    // Calcul des statistiques
    List<EtudiantBean> etudiants = parent.getGestionEtudiant().getListe();
    List<LivreBean> livres = parent.getGestionLivre().getListe();
    List<EmpruntBean> emprunts = parent.getGestionEmprunt().getListe();
    GestionPenalite.PenaliteStats penaliteStats = parent.getGestionPenalite().getStatistiques();

    // Taux d'occupation
    double tauxOccupation = livres.isEmpty() ? 0 : 
        (double) (livres.size() - livres.stream().filter(LivreBean::isDisponible).count()) / livres.size() * 100;

    // Moyenne d'emprunts par étudiant
    double moyenneEmprunts = etudiants.isEmpty() ? 0 : 
        (double) emprunts.stream().filter(e -> e.getDateRetourEffectif() != null).count() / etudiants.size();

    // Durée moyenne d'emprunt
    double dureeMoyenne = emprunts.stream()
        .filter(e -> e.getDateRetourEffectif() != null)
        .mapToLong(e -> e.getDateRetourEffectif().getTime() - e.getDateEmprunt().getTime())
        .average()
        .orElse(0) / (1000 * 60 * 60 * 24);

    // Taux de retour à l'heure
    long totalRetours = emprunts.stream().filter(e -> e.getDateRetourEffectif() != null).count();
    long retards = emprunts.stream()
        .filter(e -> e.getDateRetourEffectif() != null && e.isEstEnRetard())
        .count();
    double tauxPonctualite = totalRetours == 0 ? 100 : 
        (double) (totalRetours - retards) / totalRetours * 100;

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

private JPanel createStatItem(String titre, String valeur, Color couleur) {
    JPanel item = new JPanel(new BorderLayout());
    item.setBackground(Color.WHITE);
    item.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    
    JLabel titreLabel = new JLabel(titre);
    titreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
    titreLabel.setForeground(Color.GRAY);
    item.add(titreLabel, BorderLayout.NORTH);
    
    JLabel valeurLabel = new JLabel(valeur);
    valeurLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
    valeurLabel.setForeground(couleur);
    item.add(valeurLabel, BorderLayout.CENTER);
    
    return item;
}

/**
 * Panneau des performances par mois
 */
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

    JPanel chartPanel = new JPanel() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight() - 30;
            int barWidth = (width - 60) / 12;

            // Trouver le maximum pour l'échelle
            int max = 1;
            for (int val : empruntsMois) {
                if (val > max) max = val;
            }

            // Dessiner les barres
            for (int i = 0; i < 6; i++) {
                int x = 30 + i * (barWidth * 2);
                
                // Emprunts
                int barHeight = (int) ((double) empruntsMois[i] / max * (height - 30));
                g2.setColor(COULEUR_PRINCIPALE);
                g2.fillRect(x, height - barHeight, barWidth - 2, barHeight);
                
                // Retards
                barHeight = (int) ((double) retardsMois[i] / max * (height - 30));
                g2.setColor(COULEUR_DANGER);
                g2.fillRect(x + barWidth, height - barHeight, barWidth - 2, barHeight);
                
                // Libellé du mois
                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g2.drawString(mois[i], x + 5, height + 15);
            }

            // Légende
            g2.setColor(COULEUR_PRINCIPALE);
            g2.fillRect(30, height + 25, 12, 12);
            g2.setColor(Color.BLACK);
            g2.drawString("Emprunts", 50, height + 35);
            
            g2.setColor(COULEUR_DANGER);
            g2.fillRect(120, height + 25, 12, 12);
            g2.setColor(Color.BLACK);
            g2.drawString("Retards", 140, height + 35);
        }
    };
    chartPanel.setPreferredSize(new Dimension(350, 200));
    chartPanel.setBackground(Color.WHITE);
    panel.add(chartPanel, BorderLayout.CENTER);

    return panel;
}

/**
 * Ajoutez ceci dans la méthode initUI() après la création du panneau du bas
 */

// Remplacer la section du bas par une disposition plus riche
private void initUIV2() {
    // ... code existant jusqu'au panneau central ...

    // Nouveau panneau du bas avec plusieurs onglets ou sections
    JTabbedPane tabbedPane = new JTabbedPane();
    tabbedPane.setBackground(Color.WHITE);
    tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 12));

    tabbedPane.addTab("📊 Distribution", createChartPanel());
    tabbedPane.addTab("📈 Tendances", createTrendsPanel());
    tabbedPane.addTab("🏆 Top livres", createPopularBooksPanel());
    tabbedPane.addTab("📅 Performance", createMonthlyPerformance());
    tabbedPane.addTab("⚙️ Statistiques", createAdvancedStats());
    tabbedPane.addTab("⚡ Actions", createQuickActionsPanel());

    add(tabbedPane, BorderLayout.SOUTH);
}

/**
 * Export des données du tableau de bord
 */
public void exporterDashboard(String chemin) {
    try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(chemin))) {
        writer.println("RAPPORT DU TABLEAU DE BORD");
        writer.println("=".repeat(50));
        writer.println("Généré le: " + dateFormat.format(new Date()) + " " + timeFormat.format(new Date()));
        writer.println();
        
        // Statistiques générales
        writer.println("STATISTIQUES GÉNÉRALES");
        writer.println("-".repeat(30));
        writer.println("Étudiants: " + parent.getGestionEtudiant().getListe().size());
        writer.println("Livres: " + parent.getGestionLivre().getListe().size());
        
        long empruntsEnCours = parent.getGestionEmprunt().getListe().stream()
            .filter(e -> e.getDateRetourEffectif() == null).count();
        writer.println("Emprunts en cours: " + empruntsEnCours);
        
        long retards = parent.getGestionEmprunt().getEmpruntsEnRetard().size();
        writer.println("Emprunts en retard: " + retards);
        
        GestionPenalite.PenaliteStats stats = parent.getGestionPenalite().getStatistiques();
        writer.println("Pénalités actives: " + stats.actives);
        writer.println("Total amendes: " + stats.totalAmendes + " FCFA");
        writer.println("Montant reçu: " + stats.montantRecu + " FCFA");
        writer.println();
        
        // Alertes
        writer.println("ALERTES ACTUELLES");
        writer.println("-".repeat(30));
        List<EmpruntBean> retardsList = parent.getGestionEmprunt().getEmpruntsEnRetard();
        for (EmpruntBean e : retardsList) {
            EtudiantBean etu = parent.getGestionEtudiant().trouverParId(e.getIdEtudiant());
            LivreBean livre = parent.getGestionLivre().trouverParId(e.getIdLivre());
            if (etu != null && livre != null) {
                writer.println("• " + etu.getPrenom() + " " + etu.getNom() + 
                    " - " + livre.getTitre() + " (" + e.getJoursRetard() + "j)");
            }
        }
        
        writer.flush();
        
        JOptionPane.showMessageDialog(this, 
            "Rapport exporté avec succès vers:\n" + chemin,
            "Export réussi", JOptionPane.INFORMATION_MESSAGE);
        
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, 
            "Erreur lors de l'export: " + e.getMessage(),
            "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}

/**
 * Rafraîchissement complet avec animation
 */
public void rafraichirComplet() {
    // Animation de fondu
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
                
                // Rafraîchir les données
                rafraichirDonnees();
                
                // Animation de réapparition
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

/**
 * Afficher une notification toast
 */
public void showToast(String message, Color couleur) {
    JWindow toast = new JWindow();
    toast.setLayout(new BorderLayout());
    toast.setBackground(new Color(0, 0, 0, 0));

    JPanel content = new JPanel() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0, 0, 0, 180));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
        }
    };
    content.setOpaque(false);
    content.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

    JLabel msgLabel = new JLabel(message);
    msgLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
    msgLabel.setForeground(Color.WHITE);
    content.add(msgLabel, BorderLayout.CENTER);

    toast.add(content);
    toast.setSize(toast.getPreferredSize());
    toast.setLocationRelativeTo(this);
    toast.setVisible(true);

    // Disparition après 2 secondes
    Timer timer = new Timer(2000, e -> toast.dispose());
    timer.setRepeats(false);
    timer.start();
}
}