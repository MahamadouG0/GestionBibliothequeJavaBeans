package com.biblio.gui;

import com.biblio.auth.AuthentificationManager;
import com.biblio.gestion.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.io.IOException;

public class BibliothequeGUI extends JFrame {
    // Couleurs personnalisées
    private static final Color COULEUR_PRINCIPALE = new Color(41, 128, 185);    // Bleu
    private static final Color COULEUR_SECONDAIRE = new Color(52, 73, 94);      // Gris foncé
    private static final Color COULEUR_ACCENT = new Color(46, 204, 113);        // Vert
    private static final Color COULEUR_DANGER = new Color(231, 76, 60);         // Rouge
    private static final Color COULEUR_FOND = new Color(236, 240, 241);         // Gris très clair
    private static final Color COULEUR_TEXTE_SUR_FONCE = Color.WHITE;
    private static final Color COULEUR_TEXTE_SUR_CLAIR = new Color(44, 62, 80); // Bleu très foncé

    private GestionEtudiant gestionEtudiant;
    private GestionLivre gestionLivre;
    private GestionPenalite gestionPenalite;
    private GestionEmprunt gestionEmprunt;
    private GestionRecommendation gestionRecommendation;
    private GestionStatistique gestionStatistique;

    CardLayout cardLayout;
    JPanel contentPanel;
    private JPanel sidebar;
    private final AuthentificationManager authManager;

    public BibliothequeGUI() {
        gestionEtudiant = new GestionEtudiant();
        gestionLivre = new GestionLivre();
        gestionPenalite = new GestionPenalite();
        gestionEmprunt = new GestionEmprunt(gestionEtudiant, gestionLivre, gestionPenalite);
        gestionRecommendation = new GestionRecommendation(gestionEmprunt, gestionLivre);
        gestionStatistique = new GestionStatistique(gestionEtudiant, gestionLivre, gestionEmprunt, gestionPenalite);

        setTitle("📚 Gestion de Bibliothèque Universitaire");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        
        // Appliquer les styles personnalisés
        appliquerStylesGlobaux();
        
        initUI();
        
        // ... initialisation existante ...
    
    // Ajouter l'authentification
    this.authManager = new AuthentificationManager();
    
    // Afficher la boîte de dialogue de connexion
    LoginDialog loginDialog = new LoginDialog(this, authManager);
    loginDialog.setVisible(true);
    
    if (!loginDialog.estConnecte()) {
        System.exit(0);
    }
    
    // ... reste de l'initialisation ...
    }

    private void appliquerStylesGlobaux() {
        UIManager.put("Panel.background", COULEUR_FOND);
        UIManager.put("OptionPane.background", COULEUR_FOND);
        UIManager.put("Button.background", COULEUR_PRINCIPALE);
        UIManager.put("Button.foreground", COULEUR_TEXTE_SUR_FONCE);
        UIManager.put("Button.font", new Font("Segoe UI", Font.PLAIN, 12));
        UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 12));
        UIManager.put("Table.font", new Font("Segoe UI", Font.PLAIN, 12));
        UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 12));
        UIManager.put("TableHeader.background", COULEUR_SECONDAIRE);
        UIManager.put("TableHeader.foreground", COULEUR_TEXTE_SUR_FONCE);
    }

    
    // Ajouter la gestion des rôles pour masquer certaines fonctionnalités
public boolean aRoleAdministrateur() {
    return authManager.aRole(AuthentificationManager.Role.ADMIN);
}
public boolean aRoleBibliothecaire() {
    return authManager.aRole(AuthentificationManager.Role.BIBLIOTHECAIRE);
}

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(COULEUR_FOND);

        
        // Ajouter la barre de menu
         setJMenuBar(MenuManager.creerMenuBar(this));
         
        // Sidebar améliorée
        sidebar = createSidebar();
        mainPanel.add(sidebar, BorderLayout.WEST);

        // Header
        JPanel headerPanel = createHeader();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Content panel avec CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(COULEUR_FOND);
        contentPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        createContentPanels();
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // Status bar
        JPanel statusBar = createStatusBar();
        mainPanel.add(statusBar, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COULEUR_SECONDAIRE);
        header.setPreferredSize(new Dimension(getWidth(), 60));
        header.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel titleLabel = new JLabel("📖 Système de Gestion de Bibliothèque");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(COULEUR_TEXTE_SUR_FONCE);

        JLabel dateLabel = new JLabel(new java.text.SimpleDateFormat("dd/MM/yyyy").format(new java.util.Date()));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dateLabel.setForeground(COULEUR_TEXTE_SUR_FONCE);

        header.add(titleLabel, BorderLayout.WEST);
        header.add(dateLabel, BorderLayout.EAST);

        return header;
    }

    private JPanel createSidebar() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COULEUR_SECONDAIRE);
        panel.setPreferredSize(new Dimension(250, getHeight()));
        panel.setBorder(new EmptyBorder(20, 10, 20, 10));

        // Logo / Titre
        JLabel logoLabel = new JLabel("📚 MENU");
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        logoLabel.setForeground(COULEUR_TEXTE_SUR_FONCE);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(logoLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Items du menu avec couleurs d'accentuation
//        String[][] items = {
//            {"👥", "Étudiants", "#3498db"},
//            {"📕", "Livres", "#2ecc71"},
//            {"📋", "Emprunts", "#f39c12"},
//            {"⚠️", "Pénalités", "#e74c3c"},
//            {"⭐", "Recommandations", "#9b59b6"},
//            {"📊", "Statistiques", "#1abc9c"}
//        };
        String[][] items = {
            {"🏠", "Accueil", "#3498db"},
            {"👥", "Étudiants", "#e74c3c"},
            {"📕", "Livres", "#2ecc71"},
            {"📋", "Emprunts", "#f39c12"},
            {"⚠️", "Pénalités", "#e67e22"},
            {"⭐", "Recommandations", "#9b59b6"},
            {"📊", "Statistiques", "#1abc9c"}
        };
        for (String[] item : items) {
            JButton btn = createMenuButton(item[0] + "  " + item[1], Color.decode(item[2]));
            final String panelName = item[1].toLowerCase();
            btn.addActionListener(e -> {
                cardLayout.show(contentPanel, panelName);
                updateSidebarSelection(btn);
            });
            panel.add(btn);
            panel.add(Box.createRigidArea(new Dimension(0, 5)));
        }

        panel.add(Box.createVerticalGlue());

        // Bouton Quitter
        JButton quitBtn = createMenuButton("❌  Quitter", COULEUR_DANGER);
        quitBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Voulez-vous vraiment quitter ?", 
                "Confirmation", 
                JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
        panel.add(quitBtn);

        return panel;
    }

    private JButton createMenuButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btn.setBackground(bgColor);
        btn.setForeground(COULEUR_TEXTE_SUR_FONCE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Effet hover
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

    private void updateSidebarSelection(JButton selectedBtn) {
        for (Component comp : sidebar.getComponents()) {
            if (comp instanceof JButton) {
                JButton btn = (JButton) comp;
                if (btn == selectedBtn) {
                    btn.setBackground(btn.getBackground().darker());
                } else {
                    // Réinitialiser la couleur (conservée dans le client property)
                    Color originalColor = (Color) btn.getClientProperty("originalColor");
                    if (originalColor != null) {
                        btn.setBackground(originalColor);
                    }
                }
            }
        }
    }

    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBackground(COULEUR_SECONDAIRE.darker());
        statusBar.setPreferredSize(new Dimension(getWidth(), 25));

        JLabel statusLabel = new JLabel("✓ Système prêt | " + 
            gestionEtudiant.getListe().size() + " étudiants | " +
            gestionLivre.getListe().size() + " livres");
        statusLabel.setForeground(COULEUR_TEXTE_SUR_FONCE);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        statusBar.add(statusLabel);
        return statusBar;
    }

//    private void createContentPanels() {
//        contentPanel.add(new EtudiantPanel(this), "étudiants");
//        contentPanel.add(new LivrePanel(this), "livres");
//        contentPanel.add(new EmpruntPanel(this), "emprunts");
//        contentPanel.add(new PenalitePanel(this), "pénalités");
//        contentPanel.add(new RecommandationPanel(this), "recommandations");
//        contentPanel.add(new StatistiquePanel(this), "statistiques");
//    }
    private void createContentPanels() {
    contentPanel.add(new DashboardPanel(this), "accueil");
    contentPanel.add(new EtudiantPanel(this), "étudiants");
    contentPanel.add(new LivrePanel(this), "livres");
    contentPanel.add(new EmpruntPanel(this), "emprunts");
    contentPanel.add(new PenalitePanel(this), "pénalités");
    contentPanel.add(new RecommandationPanel(this), "recommandations");
    contentPanel.add(new StatistiquePanel(this), "statistiques");
}

    // Getters pour les gestionnaires
    public GestionEtudiant getGestionEtudiant() { return gestionEtudiant; }
    public GestionLivre getGestionLivre() { return gestionLivre; }
    public GestionEmprunt getGestionEmprunt() { return gestionEmprunt; }
    public GestionPenalite getGestionPenalite() { return gestionPenalite; }
    public GestionRecommendation getGestionRecommendation() { return gestionRecommendation; }
    public GestionStatistique getGestionStatistique() { return gestionStatistique; }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Configuration supplémentaire pour un look plus moderne
                JFrame.setDefaultLookAndFeelDecorated(true);
                JDialog.setDefaultLookAndFeelDecorated(true);
                
                new BibliothequeGUI().setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}