package com.biblio.gui;

import com.biblio.auth.AuthentificationManager;
import com.biblio.beans.StatistiqueBean;
import com.biblio.gestion.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
    JPanel sidebar = new JPanel();
    sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
    sidebar.setBackground(new Color(30, 30, 35)); // Fond sombre élégant
    sidebar.setPreferredSize(new Dimension(260, getHeight()));
    sidebar.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

    // Logo / En-tête de la sidebar
    JPanel logoPanel = new JPanel();
    logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));
    logoPanel.setBackground(new Color(30, 30, 35));
    logoPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 25, 15));
    
    JLabel logoIcon = new JLabel("📚");
    logoIcon.setFont(new Font("Segoe UI", Font.PLAIN, 40));
    logoIcon.setForeground(new Color(255, 255, 255));
    logoIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
    logoPanel.add(logoIcon);
    
    JLabel logoText = new JLabel("BIBLIOTHÈQUE");
    logoText.setFont(new Font("Segoe UI", Font.BOLD, 14));
    logoText.setForeground(new Color(180, 180, 180));
    logoText.setAlignmentX(Component.CENTER_ALIGNMENT);
    logoPanel.add(logoText);
    
    sidebar.add(logoPanel);
    
    // Séparateur élégant
    sidebar.add(createSidebarSeparator());
    
    // Menu items avec icônes et titres
    Object[][] menuItems = {
        {"🏠", "Tableau de Bord", new Color(52, 152, 219), "accueil"},
        {"👥", "Étudiants", new Color(231, 76, 60), "étudiants"},
        {"📕", "Livres", new Color(155, 89, 182), "livres"},
        {"📋", "Emprunts", new Color(46, 204, 113), "emprunts"},
        {"⚠️", "Pénalités", new Color(241, 196, 15), "pénalités"},
        {"⭐", "Recommandations", new Color(26, 188, 156), "recommandations"},
        {"📊", "Statistiques", new Color(52, 152, 219), "statistiques"}
    };

    for (Object[] item : menuItems) {
        String icon = (String) item[0];
        String text = (String) item[1];
        Color color = (Color) item[2];
        final String panelName = (String) item[3];

        JButton menuButton = createModernSidebarButton(icon, text, color);

        menuButton.addActionListener(e -> {
            cardLayout.show(contentPanel, panelName);
            updateSidebarSelection(menuButton);
        });

        sidebar.add(menuButton);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
    }

    sidebar.add(Box.createVerticalGlue());

    // Séparateur avant la section utilisateur
    sidebar.add(createSidebarSeparator());

    // Profil utilisateur
    JPanel userPanel = createUserProfilePanel();
    sidebar.add(userPanel);
    
    // Bouton de déconnexion / quitter
//    JButton logoutBtn = createModernSidebarButton("🚪", "Quitter", "#e74c3c");
JButton logoutBtn = createModernSidebarButton("🚪", "Quitter", new Color(231, 76, 60));
    logoutBtn.addActionListener(e -> {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Voulez-vous vraiment quitter ?", 
            "Confirmation", 
            JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    });
    sidebar.add(logoutBtn);

    return sidebar;
}
  
  /**
 * Crée un bouton de sidebar moderne
 */
private JButton createModernSidebarButton(String icon, String text, Color accentColor) {
    // Formatage HTML pour un affichage élégant
    String buttonText = String.format(
        "<html><div style='display: flex; align-items: center; padding: 8px 15px;'>" +
        "<span style='font-size: 18px; margin-right: 12px; color: %s;'>%s</span>" +
        "<span style='font-size: 13px; font-weight: 500; color: #ECF0F1;'>%s</span>" +
        "</div></html>",
        colorToHex(accentColor), icon, text
    );

    JButton btn = new JButton(buttonText);
    btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
    btn.setBackground(new Color(30, 30, 35));
    btn.setForeground(Color.WHITE);
    btn.setFocusPainted(false);
    btn.setBorderPainted(false);
    btn.setHorizontalAlignment(SwingConstants.LEFT);
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    
    // Bordure gauche colorée (cachée par défaut)
    btn.setBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, new Color(30, 30, 35)));
    
    // Stocker la couleur d'accent pour le hover
    btn.putClientProperty("accentColor", accentColor);
    
    // Effet de survol élégant
    btn.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent e) {
            btn.setBackground(new Color(40, 40, 45));
            btn.setBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, accentColor));
        }
        
        @Override
        public void mouseExited(MouseEvent e) {
            if (!isButtonSelected(btn)) {
                btn.setBackground(new Color(30, 30, 35));
                btn.setBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, new Color(30, 30, 35)));
            }
        }
    });
    
    return btn;
}
/**
 * Vérifie si un bouton est sélectionné
 */
private boolean isButtonSelected(JButton button) {
    // Compare la couleur de fond au lieu de la bordure
    return button.getBackground().equals(new Color(40, 40, 45));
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
                btn.setBackground(new Color(40, 40, 45));
                Color accentColor = (Color) btn.getClientProperty("accentColor");
                if (accentColor != null) {
                    btn.setBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, accentColor));
                }
            } else {
                btn.setBackground(new Color(30, 30, 35));
                btn.setBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, new Color(30, 30, 35)));
            }
        }
    }
}
 
 
  /**
 * Crée un séparateur élégant pour la sidebar
 */
private JPanel createSidebarSeparator() {
    JPanel separatorPanel = new JPanel(new BorderLayout());
    separatorPanel.setBackground(new Color(30, 30, 35));
    separatorPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
    
    JSeparator separator = new JSeparator();
    separator.setForeground(new Color(60, 60, 65));
    separator.setBackground(new Color(60, 60, 65));
    
    separatorPanel.add(separator, BorderLayout.CENTER);
    return separatorPanel;
}

/**
 * Crée le panneau de profil utilisateur
 */
private JPanel createUserProfilePanel() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBackground(new Color(30, 30, 35));
    panel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
    
    // Avatar
    JLabel avatarLabel = new JLabel("👤");
    avatarLabel.setFont(new Font("Segoe UI", Font.PLAIN, 30));
    avatarLabel.setForeground(new Color(200, 200, 200));
    avatarLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    panel.add(avatarLabel);
    
    // Nom d'utilisateur
    JLabel nameLabel = new JLabel("Administrateur");
    nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
    nameLabel.setForeground(Color.WHITE);
    nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    panel.add(nameLabel);
    
    // Email
    JLabel emailLabel = new JLabel("admin@bibliotheque.fr");
    emailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
    emailLabel.setForeground(new Color(150, 150, 150));
    emailLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    panel.add(emailLabel);
    
    return panel;
}

/**
 * Convertit une couleur en code hexadécimal
 */
private String colorToHex(Color color) {
    return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
}

private JPanel createStatusBar() {
    JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
    statusBar.setBackground(COULEUR_SECONDAIRE.darker());
    statusBar.setPreferredSize(new Dimension(getWidth(), 25));

    // Récupérer les statistiques à jour
    StatistiqueBean stats = gestionStatistique.calculerStatistiques();
    
    JLabel statusLabel = new JLabel(
        "✓ Système prêt | " + 
        stats.getTotalEtudiants() + " étudiants | " +
        stats.getTotalLivres() + " livres | " +
        stats.getTotalEmpruntsEnCours() + " emprunts en cours | " +
        stats.getEmpruntsEnRetard() + " retards"
    );
    statusLabel.setForeground(COULEUR_TEXTE_SUR_FONCE);
    statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));

    statusBar.add(statusLabel);
    return statusBar;
}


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