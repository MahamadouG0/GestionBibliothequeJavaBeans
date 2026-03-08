//package com.biblio.gui;
//private JPanel createQuickActionsPanel() {
//    JPanel panel = new JPanel(new BorderLayout());
//    panel.setBackground(Color.WHITE);
//    panel.setBorder(BorderFactory.createCompoundBorder(
//        new LineBorder(new Color(220, 220, 220), 1),
//        BorderFactory.createEmptyBorder(10, 10, 10, 10)
//    ));
//
//    JLabel title = new JLabel("⚡ Actions rapides");
//    title.setFont(new Font("Segoe UI", Font.BOLD, 14));
//    title.setForeground(COULEUR_TEXTE_SOMBRE);
//    panel.add(title, BorderLayout.NORTH);
//
//    // Panneau avec 2 rangées de 4 boutons
//    JPanel buttonGrid = new JPanel(new GridLayout(2, 4, 8, 8));
//    buttonGrid.setOpaque(false);
//    buttonGrid.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
//
//    // Bouton Ajouter étudiant
//    JButton btnAjoutEtudiant = createQuickActionButton("👤+", "Ajouter étudiant", COULEUR_PRINCIPALE);
//    btnAjoutEtudiant.addActionListener(e -> afficherDialogueAjoutEtudiant());
//
//    // Bouton Ajouter livre
//    JButton btnAjoutLivre = createQuickActionButton("📕+", "Ajouter livre", COULEUR_VIOLET);
//    btnAjoutLivre.addActionListener(e -> afficherDialogueAjoutLivre());
//
//    // Bouton Nouvel emprunt
//    JButton btnNouvelEmprunt = createQuickActionButton("📋+", "Nouvel emprunt", COULEUR_SUCCES);
//    btnNouvelEmprunt.addActionListener(e -> afficherDialogueNouvelEmprunt());
//
//    // Bouton Ajouter pénalité
//    JButton btnAjoutPenalite = createQuickActionButton("⚠️+", "Ajouter pénalité", COULEUR_ATTENTION);
//    btnAjoutPenalite.addActionListener(e -> afficherDialogueAjoutPenalite());
//
//    // Bouton Voir étudiants
//    JButton btnListeEtudiants = createQuickActionButton("👥", "Voir étudiants", COULEUR_ORANGE);
//    btnListeEtudiants.addActionListener(e -> afficherDialogueListeEtudiants());
//
//    // Bouton Voir livres
//    JButton btnListeLivres = createQuickActionButton("📚", "Voir livres", COULEUR_TURQUOISE);
//    btnListeLivres.addActionListener(e -> afficherDialogueListeLivres());
//
//    // Bouton Voir emprunts
//    JButton btnListeEmprunts = createQuickActionButton("📋", "Voir emprunts", COULEUR_PRINCIPALE);
//    btnListeEmprunts.addActionListener(e -> afficherDialogueListeEmprunts());
//
//    // Bouton Actualiser
//    JButton btnRefresh = createQuickActionButton("🔄", "Actualiser", COULEUR_SECONDAIRE);
//    btnRefresh.addActionListener(e -> rafraichirDonnees());
//
//    buttonGrid.add(btnAjoutEtudiant);
//    buttonGrid.add(btnAjoutLivre);
//    buttonGrid.add(btnNouvelEmprunt);
//    buttonGrid.add(btnAjoutPenalite);
//    buttonGrid.add(btnListeEtudiants);
//    buttonGrid.add(btnListeLivres);
//    buttonGrid.add(btnListeEmprunts);
//    buttonGrid.add(btnRefresh);
//
//    panel.add(buttonGrid, BorderLayout.CENTER);
//    
//    return panel;
//}
//
//private JButton createQuickActionButton(String icon, String text, Color bgColor) {
//    JButton btn = new JButton(icon + " " + text);
//    btn.setBackground(bgColor);
//    btn.setForeground(Color.WHITE);
//    btn.setFocusPainted(false);
//    btn.setBorderPainted(false);
//    btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
//    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
//    btn.setToolTipText(text);
//    btn.setPreferredSize(new Dimension(110, 40));
//    
//    btn.addMouseListener new MouseAdapter() {
//        public void mouseEntered(MouseEvent evt) {
//            btn.setBackground(bgColor.brighter());
//        }
//        public void mouseExited(MouseEvent evt) {
//            btn.setBackground(bgColor);
//        }
//    });
//    
//    return btn;
//}