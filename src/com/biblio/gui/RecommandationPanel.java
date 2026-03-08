package com.biblio.gui;

import com.biblio.beans.EtudiantBean;
import com.biblio.beans.LivreBean;
import com.biblio.beans.RecommendationBean;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.stream.Collectors;

public class RecommandationPanel extends JPanel {
    private BibliothequeGUI parent;
    private JTable table;
    private DefaultTableModel tableModel;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    
    private static final Color COULEUR_PRINCIPALE = new Color(155, 89, 182);     // Violet
    private static final Color COULEUR_SECONDAIRE = new Color(52, 73, 94);

    public RecommandationPanel(BibliothequeGUI parent) {
        this.parent = parent;
        setLayout(new BorderLayout());
        setBackground(new Color(236, 240, 241));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("⭐ Système de Recommandations");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(COULEUR_SECONDAIRE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Panneau d'information
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBackground(new Color(255, 255, 255));
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JTextArea infoArea = new JTextArea(
            "Les recommandations sont générées automatiquement basées sur :\n" +
            "• Les livres les plus empruntés\n" +
            "• Les préférences des étudiants similaires\n" +
            "• La popularité générale"
        );
        infoArea.setEditable(false);
        infoArea.setBackground(Color.WHITE);
        infoArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoArea.setForeground(Color.DARK_GRAY);
        infoPanel.add(infoArea, BorderLayout.CENTER);
        
        add(infoPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Étudiant", "Date génération", "Nombre de livres", "Actions"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4; // Seule la colonne Actions est éditable
            }
        };
        
        table = new JTable(tableModel);
        table.setRowHeight(35);
        table.setBackground(Color.WHITE);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setSelectionBackground(COULEUR_PRINCIPALE.brighter());
        table.setSelectionForeground(Color.WHITE);

        // Bouton dans la colonne Actions
        table.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor(new JCheckBox()));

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

        JButton btnGenerer = createStyledButton("✨ Générer recommandation", COULEUR_PRINCIPALE);
        JButton btnGenererTous = createStyledButton("🔄 Générer pour tous", new Color(52, 152, 219));
        JButton btnActualiser = createStyledButton("🔄 Actualiser", COULEUR_SECONDAIRE);

        btnGenerer.addActionListener(e -> genererRecommandation());
        btnGenererTous.addActionListener(e -> genererPourTous());
        btnActualiser.addActionListener(e -> chargerDonnees());

        buttonPanel.add(btnGenerer);
        buttonPanel.add(btnGenererTous);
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
        btn.setPreferredSize(new Dimension(180, 35));
        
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
        List<RecommendationBean> recs = parent.getGestionRecommendation().getListe();
        for (RecommendationBean r : recs) {
            String etuNom = getEtudiantNom(r.getIdEtudiant());
            Object[] row = {
                r.getId(),
                etuNom,
                dateFormat.format(r.getDateGeneration()),
                r.getLivresRecommandes().size(),
                "Voir détails"
            };
            tableModel.addRow(row);
        }
    }

    private String getEtudiantNom(int id) {
        EtudiantBean etu = parent.getGestionEtudiant().trouverParId(id);
        return etu != null ? etu.getPrenom() + " " + etu.getNom() : "Inconnu";
    }

    private void genererRecommandation() {
        List<EtudiantBean> etudiants = parent.getGestionEtudiant().getListe();
        if (etudiants.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Aucun étudiant enregistré.");
            return;
        }

        JComboBox<EtudiantBean> comboEtudiant = new JComboBox<>(etudiants.toArray(new EtudiantBean[0]));
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("Étudiant:"));
        panel.add(comboEtudiant);

        int result = JOptionPane.showConfirmDialog(this, panel, "✨ Générer recommandation",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                
        if (result == JOptionPane.OK_OPTION) {
            EtudiantBean etu = (EtudiantBean) comboEtudiant.getSelectedItem();
            try {
                parent.getGestionRecommendation().genererRecommandation(etu.getId());
                chargerDonnees();
                JOptionPane.showMessageDialog(this, 
                    "Recommandation générée pour " + etu.getPrenom() + " " + etu.getNom(),
                    "Succès", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void genererPourTous() {
        List<EtudiantBean> etudiants = parent.getGestionEtudiant().getListe();
        if (etudiants.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Aucun étudiant enregistré.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Générer des recommandations pour les " + etudiants.size() + " étudiants ?",
            "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            int succes = 0;
            for (EtudiantBean etu : etudiants) {
                try {
                    parent.getGestionRecommendation().genererRecommandation(etu.getId());
                    succes++;
                } catch (IOException ex) {
                    System.err.println("Erreur pour " + etu.getNom() + ": " + ex.getMessage());
                }
            }
            chargerDonnees();
            JOptionPane.showMessageDialog(this, 
                succes + " recommandation(s) générée(s) avec succès.",
                "Résultat", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void voirDetails(int row) {
        int id = (int) tableModel.getValueAt(row, 0);
        RecommendationBean rec = parent.getGestionRecommendation().trouverParId(id);
        if (rec == null) return;

        StringBuilder sb = new StringBuilder();
        sb.append("📋 Recommandation pour ")
          .append(getEtudiantNom(rec.getIdEtudiant()))
          .append("\n")
          .append("Générée le: ").append(dateFormat.format(rec.getDateGeneration()))
          .append("\n\n")
          .append("📚 Livres recommandés:\n\n");

        List<LivreBean> tousLivres = parent.getGestionLivre().getListe();
        for (Integer livreId : rec.getLivresRecommandes()) {
            LivreBean livre = tousLivres.stream()
                .filter(l -> l.getId() == livreId)
                .findFirst()
                .orElse(null);
                
            if (livre != null) {
                sb.append("• ").append(livre.getTitre())
                  .append(" par ").append(livre.getAuteur())
                  .append(" (")
                  .append(livre.isDisponible() ? "✓ Disponible" : "✗ Emprunté")
                  .append(")\n");
            }
        }

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 400));

        JOptionPane.showMessageDialog(this, scrollPane, 
            "Détails de la recommandation", JOptionPane.INFORMATION_MESSAGE);
    }

    // Renderer pour le bouton dans la table
    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setBackground(COULEUR_PRINCIPALE);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            return this;
        }
    }

    // Editor pour le bouton dans la table
    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean isPushed;
        private int row;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setBackground(COULEUR_PRINCIPALE);
            button.setForeground(Color.WHITE);
            button.setFont(new Font("Segoe UI", Font.BOLD, 11));
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.row = row;
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            isPushed = true;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                voirDetails(row);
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