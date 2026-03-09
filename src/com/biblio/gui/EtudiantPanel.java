package com.biblio.gui;

import com.biblio.beans.EtudiantBean;
import com.biblio.gestion.GestionEtudiant;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.List;

public class EtudiantPanel extends JPanel {
    private BibliothequeGUI parent;
    private JTable table;
    private DefaultTableModel tableModel;
    
    // Couleurs personnalisées
    private static final Color COULEUR_PRINCIPALE = new Color(41, 128, 185);
    private static final Color COULEUR_SECONDAIRE = new Color(52, 73, 94);
    private static final Color COULEUR_ACCENT = new Color(46, 204, 113);
    private static final Color COULEUR_FOND_TABLEAU = Color.WHITE;

    public EtudiantPanel(BibliothequeGUI parent) {
        this.parent = parent;
        setLayout(new BorderLayout());
        setBackground(new Color(236, 240, 241));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Titre du panneau
        JLabel titleLabel = new JLabel("👥 Gestion des Étudiants");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(COULEUR_SECONDAIRE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Créer le modèle de table avec la colonne Matricule
        String[] columns = {"ID", "Matricule", "Nom", "Prénom", "Email", "Emprunts"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setBackground(COULEUR_FOND_TABLEAU);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setSelectionBackground(COULEUR_PRINCIPALE.brighter());
        table.setSelectionForeground(Color.WHITE);
        table.setShowGrid(true);
        table.setGridColor(new Color(230, 230, 230));

        // Style de l'en-tête
        JTableHeader header = table.getTableHeader();
        header.setBackground(COULEUR_SECONDAIRE);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setPreferredSize(new Dimension(header.getWidth(), 35));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        scrollPane.getViewport().setBackground(COULEUR_FOND_TABLEAU);
        add(scrollPane, BorderLayout.CENTER);

        // Panneau de boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(new Color(236, 240, 241));

        JButton btnAjouter = createStyledButton("➕ Ajouter", COULEUR_PRINCIPALE);
        JButton btnModifier = createStyledButton("✏️ Modifier", COULEUR_ACCENT);
        JButton btnSupprimer = createStyledButton("🗑️ Supprimer", new Color(231, 76, 60));
        JButton btnActualiser = createStyledButton("🔄 Actualiser", COULEUR_SECONDAIRE);

        btnAjouter.addActionListener(e -> ajouterEtudiant());
        btnModifier.addActionListener(e -> modifierEtudiant());
        btnSupprimer.addActionListener(e -> supprimerEtudiant());
        btnActualiser.addActionListener(e -> chargerDonnees());

        buttonPanel.add(btnAjouter);
        buttonPanel.add(btnModifier);
        buttonPanel.add(btnSupprimer);
        buttonPanel.add(btnActualiser);

        add(buttonPanel, BorderLayout.SOUTH);

        chargerDonnees();
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 35));
        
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

//    private void chargerDonnees() {
//        tableModel.setRowCount(0);
//        List<EtudiantBean> etudiants = parent.getGestionEtudiant().getListe();
//        
//        // Trier par matricule
//        etudiants.sort((e1, e2) -> e1.getMatricule().compareTo(e2.getMatricule()));
//        
//        for (EtudiantBean e : etudiants) {
//            Object[] row = {
//                e.getId(),
//                e.getMatricule(),
//                e.getNom(),
//                e.getPrenom(),
//                e.getEmail(),
//                e.getEmpruntsEnCours().size()
//            };
//            tableModel.addRow(row);
//        }
//    }
    private void chargerDonnees() {
    tableModel.setRowCount(0);
    List<EtudiantBean> etudiants = parent.getGestionEtudiant().getListe();
    
    // Trier par matricule en gérant les valeurs null
    etudiants.sort((e1, e2) -> {
        String m1 = e1.getMatricule();
        String m2 = e2.getMatricule();
        
        if (m1 == null && m2 == null) return 0;
        if (m1 == null) return -1;  // Les null en premier
        if (m2 == null) return 1;
        return m1.compareTo(m2);
    });
    
    for (EtudiantBean e : etudiants) {
        String matricule = e.getMatricule();
        if (matricule == null) {
            matricule = "NON_DEFINI";
        }
        
        Object[] row = {
            e.getId(),
            matricule,
            e.getNom(),
            e.getPrenom(),
            e.getEmail(),
            e.getEmpruntsEnCours().size()
        };
        tableModel.addRow(row);
    }
}

    public void ajouterEtudiant() {
        JTextField matriculeField = new JTextField(15);
        JTextField nomField = new JTextField(15);
        JTextField prenomField = new JTextField(15);
        JTextField emailField = new JTextField(15);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Titre
        JLabel titleLabel = new JLabel("➕ Ajouter un étudiant");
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

        int result = JOptionPane.showConfirmDialog(this, panel, "➕ Ajouter un étudiant",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                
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
                if (parent.getGestionEtudiant().matriculeExiste(matricule)) {
                    JOptionPane.showMessageDialog(this, 
                        "Ce matricule existe déjà. Veuillez en choisir un autre.", 
                        "Erreur", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                boolean ajoute = parent.getGestionEtudiant().ajouterEtudiant(matricule, nom, prenom, email);
                if (ajoute) {
                    chargerDonnees();
                    JOptionPane.showMessageDialog(this, "Étudiant ajouté avec succès!", 
                        "Succès", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Erreur lors de l'ajout de l'étudiant.", 
                        "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void modifierEtudiant() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un étudiant.",
                    "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        EtudiantBean etu = parent.getGestionEtudiant().trouverParId(id);
        if (etu == null) return;

        JTextField nomField = new JTextField(etu.getNom());
        JTextField prenomField = new JTextField(etu.getPrenom());
        JTextField emailField = new JTextField(etu.getEmail());

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Afficher le matricule (non modifiable)
        panel.add(new JLabel("Matricule:"));
        JLabel matriculeLabel = new JLabel(etu.getMatricule());
        matriculeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(matriculeLabel);
        
        panel.add(new JLabel("Nom:"));
        panel.add(nomField);
        panel.add(new JLabel("Prénom:"));
        panel.add(prenomField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);

        int result = JOptionPane.showConfirmDialog(this, panel, "✏️ Modifier l'étudiant",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            etu.setNom(nomField.getText().trim());
            etu.setPrenom(prenomField.getText().trim());
            etu.setEmail(emailField.getText().trim());
            try {
                parent.getGestionEtudiant().persister();
                chargerDonnees();
                JOptionPane.showMessageDialog(this, "Étudiant modifié avec succès!", 
                    "Succès", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void supprimerEtudiant() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un étudiant.",
                    "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        EtudiantBean etu = parent.getGestionEtudiant().trouverParId(id);
        if (etu == null) return;

        if (!etu.getEmpruntsEnCours().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Impossible de supprimer : l'étudiant a des emprunts en cours.",
                "Suppression impossible", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Voulez-vous vraiment supprimer " + etu.getPrenom() + " " + etu.getNom() + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                
        if (confirm == JOptionPane.YES_OPTION) {
            parent.getGestionEtudiant().getListe().remove(etu);
            try {
                parent.getGestionEtudiant().persister();
                chargerDonnees();
                JOptionPane.showMessageDialog(this, "Étudiant supprimé avec succès!", 
                    "Succès", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}