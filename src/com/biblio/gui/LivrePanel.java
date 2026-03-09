package com.biblio.gui;

import com.biblio.beans.LivreBean;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.io.IOException;
import java.util.List;

public class LivrePanel extends JPanel {
    private BibliothequeGUI parent;
    private JTable table;
    private DefaultTableModel tableModel;
    
    private static final Color COULEUR_PRINCIPALE = new Color(46, 204, 113);    // Vert
    private static final Color COULEUR_SECONDAIRE = new Color(52, 73, 94);
    private static final Color COULEUR_FOND_TABLEAU = Color.WHITE;
    private static final Color COULEUR_LIGNE_PAIRE = new Color(248, 249, 249);

    public LivrePanel(BibliothequeGUI parent) {
        this.parent = parent;
        setLayout(new BorderLayout());
        setBackground(new Color(236, 240, 241));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Titre du panneau
        JLabel titleLabel = new JLabel("📕 Gestion des Livres");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(COULEUR_SECONDAIRE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Créer le modèle de table
        String[] columns = {"ID", "Titre", "Auteur", "ISBN", "Disponible"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 4) return Boolean.class;
                return String.class;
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

        // Renderer pour la colonne Disponible
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    if (value instanceof Boolean) {
                        boolean disponible = (Boolean) value;
                        if (disponible) {
                            setBackground(new Color(212, 237, 218)); // Vert clair
                            setForeground(new Color(21, 87, 36));
                            setText("✓ Disponible");
                        } else {
                            setBackground(new Color(248, 215, 218)); // Rouge clair
                            setForeground(new Color(114, 28, 36));
                            setText("✗ Emprunté");
                        }
                    }
                }
                return c;
            }
        });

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
        JButton btnModifier = createStyledButton("✏️ Modifier", new Color(241, 196, 15));
        JButton btnSupprimer = createStyledButton("🗑️ Supprimer", new Color(231, 76, 60));
        JButton btnActualiser = createStyledButton("🔄 Actualiser", COULEUR_SECONDAIRE);

        btnAjouter.addActionListener(e -> ajouterLivre());
        btnModifier.addActionListener(e -> modifierLivre());
        btnSupprimer.addActionListener(e -> supprimerLivre());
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
        String[] columns = {"ID", "Titre", "Auteur", "ISBN", "Disponibles", "Total", "Emprunts"};
        tableModel.setRowCount(0);
        List<LivreBean> livres = parent.getGestionLivre().getListe();
        for (LivreBean l : livres) {
            Object[] row = {
                l.getId(),
                l.getTitre(),
                l.getAuteur(),
                l.getIsbn(),
                l.getExemplairesDisponibles(),
                l.getExemplairesTotal(),
                l.getNbEmprunts()
            };
            tableModel.addRow(row);
        }
    }

//    public void ajouterLivre() {
//        JTextField titreField = new JTextField();
//        JTextField auteurField = new JTextField();
//        JTextField isbnField = new JTextField();
//
//        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
//        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
//        panel.add(new JLabel("Titre:"));
//        panel.add(titreField);
//        panel.add(new JLabel("Auteur:"));
//        panel.add(auteurField);
//        panel.add(new JLabel("ISBN:"));
//        panel.add(isbnField);
//
//        int result = JOptionPane.showConfirmDialog(this, panel, "➕ Ajouter un livre",
//                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
//        if (result == JOptionPane.OK_OPTION) {
//            try {
//                parent.getGestionLivre().ajouterLivre(
//                        titreField.getText().trim(),
//                        auteurField.getText().trim(),
//                        isbnField.getText().trim()
//                );
//                chargerDonnees();
//                JOptionPane.showMessageDialog(this, "Livre ajouté avec succès!", 
//                    "Succès", JOptionPane.INFORMATION_MESSAGE);
//            } catch (IOException ex) {
//                JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(),
//                        "Erreur", JOptionPane.ERROR_MESSAGE);
//            }
//        }
//    }
//    public void declencherAjout() {
//    ajouterLivre();
//}
    
    private void ajouterLivre() {
    JTextField titreField = new JTextField(15);
    JTextField auteurField = new JTextField(15);
    JTextField isbnField = new JTextField(15);
    JSpinner spinnerExemplaires = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));

    JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
    panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    panel.add(new JLabel("Titre:"));
    panel.add(titreField);
    panel.add(new JLabel("Auteur:"));
    panel.add(auteurField);
    panel.add(new JLabel("ISBN:"));
    panel.add(isbnField);
    panel.add(new JLabel("Nombre d'exemplaires:"));
    panel.add(spinnerExemplaires);

    int result = JOptionPane.showConfirmDialog(this, panel, "➕ Ajouter un livre",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (result == JOptionPane.OK_OPTION) {
        try {
            parent.getGestionLivre().ajouterLivre(
                titreField.getText().trim(),
                auteurField.getText().trim(),
                isbnField.getText().trim(),
                (int) spinnerExemplaires.getValue()
            );
            chargerDonnees();
            JOptionPane.showMessageDialog(this, "Livre ajouté avec succès !", 
                "Succès", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}

    private void modifierLivre() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un livre.",
                    "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        LivreBean livre = parent.getGestionLivre().trouverParId(id);
        if (livre == null) return;

        JTextField titreField = new JTextField(livre.getTitre());
        JTextField auteurField = new JTextField(livre.getAuteur());
        JTextField isbnField = new JTextField(livre.getIsbn());

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("Titre:"));
        panel.add(titreField);
        panel.add(new JLabel("Auteur:"));
        panel.add(auteurField);
        panel.add(new JLabel("ISBN:"));
        panel.add(isbnField);

        int result = JOptionPane.showConfirmDialog(this, panel, "✏️ Modifier le livre",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            livre.setTitre(titreField.getText().trim());
            livre.setAuteur(auteurField.getText().trim());
            livre.setIsbn(isbnField.getText().trim());
            try {
                parent.getGestionLivre().persister();
                chargerDonnees();
                JOptionPane.showMessageDialog(this, "Livre modifié avec succès!", 
                    "Succès", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void supprimerLivre() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un livre.",
                    "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        LivreBean livre = parent.getGestionLivre().trouverParId(id);
        if (livre == null) return;

        if (!livre.isDisponible()) {
            JOptionPane.showMessageDialog(this, 
                "Impossible de supprimer : le livre est actuellement emprunté.",
                "Suppression impossible", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Voulez-vous vraiment supprimer le livre \"" + livre.getTitre() + "\" ?",
                "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                
        if (confirm == JOptionPane.YES_OPTION) {
            parent.getGestionLivre().getListe().remove(livre);
            try {
                parent.getGestionLivre().persister();
                chargerDonnees();
                JOptionPane.showMessageDialog(this, "Livre supprimé avec succès!", 
                    "Succès", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}