package com.biblio.gui;

import com.biblio.beans.EmpruntBean;
import com.biblio.beans.EtudiantBean;
import com.biblio.beans.LivreBean;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.stream.Collectors;

public class EmpruntPanel extends JPanel {
    private BibliothequeGUI parent;
    private JTable table;
    private DefaultTableModel tableModel;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    
    private static final Color COULEUR_PRINCIPALE = new Color(243, 156, 18);    // Orange
    private static final Color COULEUR_SECONDAIRE = new Color(52, 73, 94);
    private static final Color COULEUR_RETARD = new Color(231, 76, 60);
    private static final Color COULEUR_EN_COURS = new Color(46, 204, 113);

    public EmpruntPanel(BibliothequeGUI parent) {
        this.parent = parent;
        setLayout(new BorderLayout());
        setBackground(new Color(236, 240, 241));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("📋 Gestion des Emprunts");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(COULEUR_SECONDAIRE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"ID", "Étudiant", "Livre", "Date emprunt", "Retour prévu", "Retour effectif", "Statut"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setBackground(Color.WHITE);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setSelectionBackground(COULEUR_PRINCIPALE.brighter());
        table.setSelectionForeground(Color.WHITE);
        table.setShowGrid(true);
        table.setGridColor(new Color(230, 230, 230));

        // Renderer personnalisé pour la colonne statut
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected && value instanceof String) {
                    String statut = (String) value;
                    switch (statut) {
                        case "En retard":
                            setBackground(new Color(253, 237, 237));
                            setForeground(COULEUR_RETARD);
                            break;
                        case "En cours":
                            setBackground(new Color(232, 245, 233));
                            setForeground(COULEUR_EN_COURS);
                            break;
                        case "Terminé":
                            setBackground(new Color(235, 235, 235));
                            setForeground(Color.GRAY);
                            break;
                    }
                }
                return c;
            }
        });

        JTableHeader header = table.getTableHeader();
        header.setBackground(COULEUR_SECONDAIRE);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setPreferredSize(new Dimension(header.getWidth(), 35));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(new Color(236, 240, 241));

        JButton btnNouvelEmprunt = createStyledButton("➕ Nouvel emprunt", COULEUR_PRINCIPALE);
        JButton btnRetour = createStyledButton("↩️ Retour", COULEUR_EN_COURS);
        JButton btnActualiser = createStyledButton("🔄 Actualiser", COULEUR_SECONDAIRE);
        JButton btnVoirRetards = createStyledButton("⚠️ Voir retards", COULEUR_RETARD);

        btnNouvelEmprunt.addActionListener(e -> nouvelEmprunt());
        btnRetour.addActionListener(e -> retourEmprunt());
        btnActualiser.addActionListener(e -> chargerDonnees());
        btnVoirRetards.addActionListener(e -> voirRetards());

        buttonPanel.add(btnNouvelEmprunt);
        buttonPanel.add(btnRetour);
        buttonPanel.add(btnVoirRetards);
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
        btn.setPreferredSize(new Dimension(140, 35));
        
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
        List<EmpruntBean> emprunts = parent.getGestionEmprunt().getListe();
        for (EmpruntBean e : emprunts) {
            String etuNom = getEtudiantNom(e.getIdEtudiant());
            String livreTitre = getLivreTitre(e.getIdLivre());
            
            String statut;
            if (e.getDateRetourEffectif() != null) {
                statut = "Terminé";
            } else if (e.isEstEnRetard()) {
                statut = "En retard";
            } else {
                statut = "En cours";
            }
            
            Object[] row = {
                e.getId(),
                etuNom,
                livreTitre,
                dateFormat.format(e.getDateEmprunt()),
                dateFormat.format(e.getDateRetourPrevu()),
                e.getDateRetourEffectif() != null ? dateFormat.format(e.getDateRetourEffectif()) : "-",
                statut
            };
            tableModel.addRow(row);
        }
    }

    private String getEtudiantNom(int id) {
        EtudiantBean etu = parent.getGestionEtudiant().trouverParId(id);
        return etu != null ? etu.getPrenom() + " " + etu.getNom() : "Inconnu";
    }

    private String getLivreTitre(int id) {
        LivreBean livre = parent.getGestionLivre().trouverParId(id);
        return livre != null ? livre.getTitre() : "Inconnu";
    }
    
    public void declencherNouvelEmprunt() {
        nouvelEmprunt();
    }

    public void nouvelEmprunt() {
        List<EtudiantBean> etudiants = parent.getGestionEtudiant().getListe();
        if (etudiants.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Aucun étudiant enregistré.");
            return;
        }
        
        List<LivreBean> livresDispo = parent.getGestionLivre().getListe().stream()
                .filter(LivreBean::isDisponible)
                .collect(Collectors.toList());
        if (livresDispo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Aucun livre disponible.");
            return;
        }

        JComboBox<EtudiantBean> comboEtudiant = new JComboBox<>(etudiants.toArray(new EtudiantBean[0]));
        JComboBox<LivreBean> comboLivre = new JComboBox<>(livresDispo.toArray(new LivreBean[0]));
        JSpinner spinnerDuree = new JSpinner(new SpinnerNumberModel(15, 1, 365, 1));

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("Étudiant:"));
        panel.add(comboEtudiant);
        panel.add(new JLabel("Livre:"));
        panel.add(comboLivre);
        panel.add(new JLabel("Durée (jours):"));
        panel.add(spinnerDuree);

        int result = JOptionPane.showConfirmDialog(this, panel, "➕ Nouvel emprunt",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            EtudiantBean etu = (EtudiantBean) comboEtudiant.getSelectedItem();
            LivreBean livre = (LivreBean) comboLivre.getSelectedItem();
            int duree = (int) spinnerDuree.getValue();

            try {
                boolean ok = parent.getGestionEmprunt().emprunter(etu.getId(), livre.getId(), duree);
                if (ok) {
                    chargerDonnees();
                    JOptionPane.showMessageDialog(this, "Emprunt enregistré avec succès!", 
                        "Succès", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Échec de l'emprunt (étudiant pénalisé ou livre non disponible)",
                        "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void retourEmprunt() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un emprunt.",
                    "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        EmpruntBean emprunt = parent.getGestionEmprunt().trouverParId(id);
        if (emprunt == null) return;

        if (emprunt.getDateRetourEffectif() != null) {
            JOptionPane.showMessageDialog(this, "Cet emprunt a déjà été retourné.",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String message = "Confirmez-vous le retour de ce livre ?";
        if (emprunt.isEstEnRetard()) {
            message = "⚠️ ATTENTION : Cet emprunt est en retard. Une pénalité sera appliquée.\n\nConfirmez-vous le retour ?";
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                message, "Confirmation de retour", 
                JOptionPane.YES_NO_OPTION, 
                emprunt.isEstEnRetard() ? JOptionPane.WARNING_MESSAGE : JOptionPane.QUESTION_MESSAGE);
                
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean ok = parent.getGestionEmprunt().retourner(id);
                if (ok) {
                    chargerDonnees();
                    JOptionPane.showMessageDialog(this, 
                        emprunt.isEstEnRetard() ? 
                        "Retour effectué. Une pénalité a été appliquée." : 
                        "Retour effectué avec succès!", 
                        "Succès", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Erreur lors du retour.",
                            "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void voirRetards() {
        List<EmpruntBean> retards = parent.getGestionEmprunt().getListe().stream()
                .filter(e -> e.getDateRetourEffectif() == null && e.isEstEnRetard())
                .collect(Collectors.toList());

        if (retards.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Aucun emprunt en retard !", 
                "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder sb = new StringBuilder("📋 Emprunts en retard :\n\n");
        for (EmpruntBean e : retards) {
            sb.append("• ").append(getEtudiantNom(e.getIdEtudiant()))
              .append(" - ").append(getLivreTitre(e.getIdLivre()))
              .append(" (retour prévu le ").append(dateFormat.format(e.getDateRetourPrevu())).append(")\n");
        }

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));

        JOptionPane.showMessageDialog(this, scrollPane, 
            "Emprunts en retard", JOptionPane.WARNING_MESSAGE);
    }
}