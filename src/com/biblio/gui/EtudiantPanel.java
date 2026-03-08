package com.biblio.gui;

import com.biblio.beans.EtudiantBean;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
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
    private static final Color COULEUR_LIGNE_PAIRE = new Color(248, 249, 249);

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

        // Créer le modèle de table
        String[] columns = {"ID", "Nom", "Prénom", "Email", "Emprunts en cours"};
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

        // Panneau de boutons avec design moderne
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

    private void chargerDonnees() {
        tableModel.setRowCount(0);
        List<EtudiantBean> etudiants = parent.getGestionEtudiant().getListe();
        for (EtudiantBean e : etudiants) {
            Object[] row = {
                e.getId(),
                e.getNom(),
                e.getPrenom(),
                e.getEmail(),
                e.getEmpruntsEnCours().size()
            };
            tableModel.addRow(row);
        }
    }

    public void ajouterEtudiant() {
        JTextField nomField = new JTextField();
        JTextField prenomField = new JTextField();
        JTextField emailField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("Nom:"));
        panel.add(nomField);
        panel.add(new JLabel("Prénom:"));
        panel.add(prenomField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);

        int result = JOptionPane.showConfirmDialog(this, panel, "➕ Ajouter un étudiant",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                parent.getGestionEtudiant().ajouterEtudiant(
                        nomField.getText().trim(),
                        prenomField.getText().trim(),
                        emailField.getText().trim()
                );
                chargerDonnees();
                JOptionPane.showMessageDialog(this, "Étudiant ajouté avec succès!", 
                    "Succès", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
public void declencherAjout() {
    // Appeler directement la méthode d'ajout existante
    ajouterEtudiant();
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

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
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