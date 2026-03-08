package com.biblio.gui;

import com.biblio.auth.AuthentificationManager;
import javax.swing.*;
import java.awt.*;

public class LoginDialog extends JDialog {
    private JTextField txtIdentifiant;
    private JPasswordField txtMotDePasse;
    private JButton btnConnexion;
    private JButton btnAnnuler;
    private boolean connexionReussie = false;
    private AuthentificationManager authManager;

    public LoginDialog(JFrame parent, AuthentificationManager authManager) {
        super(parent, "Connexion - Bibliothèque", true);
        this.authManager = authManager;
        
        setSize(400, 300);
        setLocationRelativeTo(parent);
        setResizable(false);
        
        initUI();
    }

    private void initUI() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(255, 255, 255));

        // En-tête
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(41, 128, 185));
        headerPanel.setPreferredSize(new Dimension(400, 80));
        
        JLabel lblTitre = new JLabel("📚 Bibliothèque Universitaire");
        lblTitre.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitre.setForeground(Color.WHITE);
        headerPanel.add(lblTitre);
        
        add(headerPanel, BorderLayout.NORTH);

        // Formulaire
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Identifiant
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Identifiant:"), gbc);
        
        gbc.gridx = 1;
        txtIdentifiant = new JTextField(15);
        txtIdentifiant.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(txtIdentifiant, gbc);

        // Mot de passe
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Mot de passe:"), gbc);
        
        gbc.gridx = 1;
        txtMotDePasse = new JPasswordField(15);
        txtMotDePasse.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(txtMotDePasse, gbc);

        // Message d'erreur
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        JLabel lblErreur = new JLabel(" ");
        lblErreur.setForeground(Color.RED);
        lblErreur.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        formPanel.add(lblErreur, gbc);

        add(formPanel, BorderLayout.CENTER);

        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);

        btnConnexion = new JButton("Se connecter");
        btnConnexion.setBackground(new Color(41, 128, 185));
        btnConnexion.setForeground(Color.WHITE);
        btnConnexion.setFocusPainted(false);
        btnConnexion.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnConnexion.setPreferredSize(new Dimension(120, 35));
        
        btnAnnuler = new JButton("Annuler");
        btnAnnuler.setBackground(new Color(149, 165, 166));
        btnAnnuler.setForeground(Color.WHITE);
        btnAnnuler.setFocusPainted(false);
        btnAnnuler.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAnnuler.setPreferredSize(new Dimension(120, 35));

        buttonPanel.add(btnConnexion);
        buttonPanel.add(btnAnnuler);

        add(buttonPanel, BorderLayout.SOUTH);

        // Actions
        btnConnexion.addActionListener(e -> {
            String identifiant = txtIdentifiant.getText();
            String motDePasse = new String(txtMotDePasse.getPassword());
            
            if (authManager.connexion(identifiant, motDePasse)) {
                connexionReussie = true;
                dispose();
            } else {
                lblErreur.setText("Identifiant ou mot de passe incorrect");
                txtMotDePasse.setText("");
            }
        });

        btnAnnuler.addActionListener(e -> {
            connexionReussie = false;
            dispose();
        });

        // Touche Entrée pour se connecter
        getRootPane().setDefaultButton(btnConnexion);
    }

    public boolean estConnecte() {
        return connexionReussie;
    }
}   