package com.biblio.gui;

import com.biblio.beans.PenaliteBean;
import com.biblio.beans.EtudiantBean;
import com.biblio.gestion.GestionPenalite;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.stream.Collectors;

public class PenalitePanel extends JPanel {
    private BibliothequeGUI parent;
    private JTable table;
    private DefaultTableModel tableModel;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    private JLabel lblStats;
    
    private static final Color COULEUR_SUSPENSION = new Color(241, 196, 15);
    private static final Color COULEUR_AMENDE = new Color(231, 76, 60);
    private static final Color COULEUR_PAYEE = new Color(46, 204, 113);
    private static final Color COULEUR_EXPIREE = new Color(149, 165, 166);
    private static final Color COULEUR_PRINCIPALE = new Color(52, 152, 219);

    public PenalitePanel(BibliothequeGUI parent) {
        this.parent = parent;
        setLayout(new BorderLayout());
        setBackground(new Color(236, 240, 241));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // En-tête avec statistiques
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Tableau des pénalités
        String[] columns = {"ID", "Étudiant", "Type", "Début", "Fin", "Montant", "Statut", "Actions"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7; // Actions
            }
        };
        
        table = new JTable(tableModel);
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setSelectionBackground(COULEUR_PRINCIPALE.brighter());
        table.setSelectionForeground(Color.WHITE);
        
        // Renderers personnalisés
        table.getColumnModel().getColumn(2).setCellRenderer(new TypeRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(new MontantRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(new StatutRenderer());
        table.getColumnModel().getColumn(7).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(7).setCellEditor(new ButtonEditor(new JCheckBox()));

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(52, 73, 94));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        add(scrollPane, BorderLayout.CENTER);

        // Panneau de contrôle
        JPanel controlPanel = createControlPanel();
        add(controlPanel, BorderLayout.SOUTH);

        chargerDonnees();
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(236, 240, 241));

        JLabel title = new JLabel("⚠️ Gestion des Pénalités et Amendes");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(52, 73, 94));
        header.add(title, BorderLayout.WEST);

        // Panneau de statistiques
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        statsPanel.setBackground(new Color(236, 240, 241));
        
        lblStats = new JLabel();
        lblStats.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statsPanel.add(lblStats);

        header.add(statsPanel, BorderLayout.EAST);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        return header;
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setBackground(new Color(236, 240, 241));

        String[][] boutons = {
            {"➕ Suspension", "#f39c12"},
            {"💰 Amende", "#e74c3c"},
            {"🧹 Nettoyer expirées", "#95a5a6"},
            {"📊 Rapport", "#3498db"},
            {"🔄 Actualiser", "#2c3e50"}
        };

        for (String[] b : boutons) {
            JButton btn = createStyledButton(b[0], Color.decode(b[1]));
            panel.add(btn);
            
            if (b[0].contains("Suspension")) {
                btn.addActionListener(e -> ajouterSuspension());
            } else if (b[0].contains("Amende")) {
                btn.addActionListener(e -> ajouterAmende());
            } else if (b[0].contains("Nettoyer")) {
                btn.addActionListener(e -> nettoyerExpirees());
            } else if (b[0].contains("Rapport")) {
                btn.addActionListener(e -> genererRapport());
            } else if (b[0].contains("Actualiser")) {
                btn.addActionListener(e -> chargerDonnees());
            }
        }

        return panel;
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
        List<PenaliteBean> penalites = parent.getGestionPenalite().getListe();
        
        for (PenaliteBean p : penalites) {
            EtudiantBean etu = parent.getGestionEtudiant().trouverParId(p.getIdEtudiant());
            String nomEtudiant = etu != null ? etu.getPrenom() + " " + etu.getNom() : "Inconnu";
            
            String typeAffiche = p.getLibelleType();
            
            String action;
            if ("AMENDE".equals(p.getType()) && !p.isEstPaiementEffectue() && p.estEnCours()) {
                action = "Payer";
            } else {
                action = "Voir";
            }
            
            Object[] row = {
                p.getId(),
                nomEtudiant,
                typeAffiche,
                dateFormat.format(p.getDateDebut()),
                dateFormat.format(p.getDateFin()),
                p.getMontant(),
                p.getStatut(),
                action
            };
            tableModel.addRow(row);
        }

        // Mettre à jour les statistiques
        GestionPenalite.PenaliteStats stats = parent.getGestionPenalite().getStatistiques();
        lblStats.setText(String.format(
            "<html>📊 Total: %d | Actives: %d | Amendes: %d | Payées: %d | Montant: %.0f FCFA</html>",
            stats.total, stats.actives, stats.amendes, stats.payees, stats.montantRecu
        ));
    }

    public void declencherAjout() {
        // Par défaut, ouvrir la boîte de dialogue d'ajout de suspension
        ajouterSuspension();
    }

    public void ajouterSuspension() {
        List<EtudiantBean> etudiants = parent.getGestionEtudiant().getListe();
        if (etudiants.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Aucun étudiant enregistré.");
            return;
        }

        JComboBox<EtudiantBean> comboEtudiant = new JComboBox<>(etudiants.toArray(new EtudiantBean[0]));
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
        
        JSpinner spinnerDuree = new JSpinner(new SpinnerNumberModel(7, 1, 30, 1));
        JTextField txtRaison = new JTextField(20);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("Étudiant:"));
        panel.add(comboEtudiant);
        panel.add(new JLabel("Durée (jours):"));
        panel.add(spinnerDuree);
        panel.add(new JLabel("Raison:"));
        panel.add(txtRaison);

        int result = JOptionPane.showConfirmDialog(this, panel, 
            "➕ Ajouter une suspension", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
        if (result == JOptionPane.OK_OPTION) {
            EtudiantBean etu = (EtudiantBean) comboEtudiant.getSelectedItem();
            String raison = txtRaison.getText().trim();
            if (raison.isEmpty()) {
                raison = "Suspension manuelle";
            }
            
            try {
                parent.getGestionPenalite().ajouterPenalite(
                    etu.getId(), 
                    (int) spinnerDuree.getValue(),
                    raison
                );
                chargerDonnees();
                JOptionPane.showMessageDialog(this, "Suspension ajoutée avec succès !", 
                    "Succès", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void ajouterAmende() {
        List<EtudiantBean> etudiants = parent.getGestionEtudiant().getListe();
        if (etudiants.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Aucun étudiant enregistré.");
            return;
        }

        JComboBox<EtudiantBean> comboEtudiant = new JComboBox<>(etudiants.toArray(new EtudiantBean[0]));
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
        
        JSpinner spinnerMontant = new JSpinner(new SpinnerNumberModel(5000, 1000, 100000, 1000));
        JTextField txtRaison = new JTextField(20);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("Étudiant:"));
        panel.add(comboEtudiant);
        panel.add(new JLabel("Montant (FCFA):"));
        panel.add(spinnerMontant);
        panel.add(new JLabel("Raison:"));
        panel.add(txtRaison);

        int result = JOptionPane.showConfirmDialog(this, panel, "💰 Ajouter une amende", 
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                
        if (result == JOptionPane.OK_OPTION) {
            EtudiantBean etu = (EtudiantBean) comboEtudiant.getSelectedItem();
            String raison = txtRaison.getText().trim();
            if (raison.isEmpty()) {
                raison = "Amende manuelle";
            }
            
            try {
                parent.getGestionPenalite().ajouterAmende(
                    etu.getId(),
                    (int) spinnerMontant.getValue(),
                    raison
                );
                chargerDonnees();
                JOptionPane.showMessageDialog(this, "Amende ajoutée avec succès !", 
                    "Succès", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void nettoyerExpirees() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Voulez-vous supprimer toutes les pénalités expirées ?",
            "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int nb = parent.getGestionPenalite().nettoyerPenalitesExpirees();
                if (nb > 0) {
                    JOptionPane.showMessageDialog(this, 
                        nb + " pénalité(s) expirée(s) supprimée(s).",
                        "Nettoyage effectué", JOptionPane.INFORMATION_MESSAGE);
                    chargerDonnees();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Aucune pénalité expirée à nettoyer.",
                        "Information", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void genererRapport() {
        GestionPenalite.PenaliteStats stats = parent.getGestionPenalite().getStatistiques();
        
        // Calculer les statistiques supplémentaires
        long suspenduesActives = stats.actives - stats.amendes;
        long amendesEnAttente = stats.amendes - stats.payees;
        
        String rapport = String.format(
            "╔════════════════════════════════════════╗\n" +
            "║     RAPPORT DES PÉNALITÉS             ║\n" +
            "╚════════════════════════════════════════╝\n\n" +
            "📊 APERÇU GLOBAL\n" +
            "────────────────\n" +
            "• Total pénalités : %d\n" +
            "• Pénalités actives : %d\n" +
            "  - Suspensions actives : %d\n" +
            "  - Amendes en attente : %d\n\n" +
            "💰 SITUATION FINANCIÈRE\n" +
            "────────────────────\n" +
            "• Total amendes : %,d FCFA\n" +
            "• Montant perçu : %,d FCFA\n" +
            "• Encaissement : %.1f%%\n" +
            "• Reste à percevoir : %,d FCFA\n\n" +
            "📈 RÉPARTITION\n" +
            "─────────────\n" +
            "• Amendes : %d (%.1f%%)\n" +
            "• Suspensions : %d (%.1f%%)\n" +
            "• Amendes payées : %d (%.1f%% des amendes)",
            stats.total,
            stats.actives,
            suspenduesActives,
            amendesEnAttente,
            (int) stats.totalAmendes,
            (int) stats.montantRecu,
            stats.totalAmendes > 0 ? (stats.montantRecu * 100 / stats.totalAmendes) : 0,
            (int) (stats.totalAmendes - stats.montantRecu),
            stats.amendes,
            stats.total > 0 ? (stats.amendes * 100.0 / stats.total) : 0,
            stats.suspendues,
            stats.total > 0 ? (stats.suspendues * 100.0 / stats.total) : 0,
            stats.payees,
            stats.amendes > 0 ? (stats.payees * 100.0 / stats.amendes) : 0
        );

        JTextArea textArea = new JTextArea(rapport);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 450));

        JOptionPane.showMessageDialog(this, scrollPane, 
            "Rapport des pénalités", JOptionPane.INFORMATION_MESSAGE);
    }

    private void marquerPayee(int row) {
        int id = (int) tableModel.getValueAt(row, 0);
        try {
            if (parent.getGestionPenalite().marquerPayee(id)) {
                chargerDonnees();
                JOptionPane.showMessageDialog(this, 
                    "Paiement enregistré avec succès !", 
                    "Succès", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Impossible de marquer cette pénalité comme payée.",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void voirDetails(int row) {
        int id = (int) tableModel.getValueAt(row, 0);
        PenaliteBean p = parent.getGestionPenalite().trouverParId(id);
        if (p == null) return;

        EtudiantBean etu = parent.getGestionEtudiant().trouverParId(p.getIdEtudiant());
        String nomEtudiant = (etu != null) ? etu.getPrenom() + " " + etu.getNom() : "Inconnu";
        
        StringBuilder details = new StringBuilder();
        details.append("╔════════════════════════════════════════╗\n");
        details.append("║     DÉTAILS DE LA PÉNALITÉ            ║\n");
        details.append("╚════════════════════════════════════════╝\n\n");
        
        details.append("🆔 ID : ").append(p.getId()).append("\n");
        details.append("👤 Étudiant : ").append(nomEtudiant).append("\n");
        details.append("📋 Type : ").append(p.getLibelleType()).append("\n");
        details.append("📅 Date début : ").append(dateFormat.format(p.getDateDebut())).append("\n");
        details.append("📅 Date fin : ").append(dateFormat.format(p.getDateFin())).append("\n");
        
        if (p.getRaison() != null && !p.getRaison().isEmpty()) {
            details.append("📝 Raison : ").append(p.getRaison()).append("\n");
        }
        
        details.append("📊 Statut : ").append(p.getStatut()).append("\n");
        
        if (p.getMontant() > 0) {
            details.append("💰 Montant : ").append(String.format("%,.0f FCFA", p.getMontant())).append("\n");
            if ("AMENDE".equals(p.getType())) {
                details.append("💳 Paiement : ").append(p.isEstPaiementEffectue() ? "Effectué" : "En attente").append("\n");
            }
        }
        
        if (p.getJoursRestants() > 0 && p.estEnCours()) {
            details.append("⏳ Jours restants : ").append(p.getJoursRestants()).append("\n");
        }
        
        if (p.getCommentaire() != null && !p.getCommentaire().isEmpty()) {
            details.append("💬 Commentaire : ").append(p.getCommentaire()).append("\n");
        }

        JTextArea textArea = new JTextArea(details.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(450, 400));

        JOptionPane.showMessageDialog(this, scrollPane, 
            "Détails de la pénalité", JOptionPane.INFORMATION_MESSAGE);
    }

    // Renderers personnalisés
    class TypeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected && value instanceof String) {
                String type = (String) value;
                if (type.contains("Suspension")) {
                    setForeground(COULEUR_SUSPENSION);
                } else if (type.contains("Amende")) {
                    setForeground(COULEUR_AMENDE);
                }
                setFont(new Font("Segoe UI", Font.BOLD, 12));
            }
            return this;
        }
    }

    class MontantRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            double montant = (value instanceof Double) ? (Double) value : 0;
            if (montant > 0) {
                setText(String.format("%,.0f FCFA", montant));
                if (!isSelected) {
                    setForeground(COULEUR_AMENDE);
                    setFont(new Font("Segoe UI", Font.BOLD, 12));
                }
            } else {
                setText("-");
            }
            return this;
        }
    }

    class StatutRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected && value instanceof String) {
                String statut = (String) value;
                if (statut.contains("Active") || statut.contains("attente")) {
                    setBackground(new Color(253, 237, 237));
                    setForeground(COULEUR_AMENDE);
                } else if (statut.contains("Payée")) {
                    setBackground(new Color(232, 245, 233));
                    setForeground(COULEUR_PAYEE);
                } else {
                    setBackground(new Color(238, 238, 238));
                    setForeground(COULEUR_EXPIREE);
                }
            }
            return this;
        }
    }

    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setBorderPainted(false);
            setFocusPainted(false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            String text = (value == null) ? "" : value.toString();
            setText(text);
            
            if ("Payer".equals(text)) {
                setBackground(COULEUR_PAYEE);
                setForeground(Color.WHITE);
            } else {
                setBackground(COULEUR_PRINCIPALE);
                setForeground(Color.WHITE);
            }
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private int row;
        private boolean isPushed;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setFont(new Font("Segoe UI", Font.BOLD, 11));
            button.setBorderPainted(false);
            button.setFocusPainted(false);
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.row = row;
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            
            if ("Payer".equals(label)) {
                button.setBackground(COULEUR_PAYEE);
            } else {
                button.setBackground(COULEUR_PRINCIPALE);
            }
            button.setForeground(Color.WHITE);
            isPushed = true;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                if ("Payer".equals(label)) {
                    marquerPayee(row);
                } else {
                    voirDetails(row);
                }
            }
            isPushed = false;
            return label;
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }
}