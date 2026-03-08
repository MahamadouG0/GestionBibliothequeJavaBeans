package com.biblio.gui;

import java.awt.Dimension;
import java.awt.Font;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class MenuManager {
    
    public static JMenuBar creerMenuBar(BibliothequeGUI parent) {
        JMenuBar menuBar = new JMenuBar();
        
        // Menu Fichier
        JMenu menuFichier = new JMenu("Fichier");
        menuFichier.setMnemonic(KeyEvent.VK_F);
        
        JMenuItem itemExporter = new JMenuItem("Exporter les données", KeyEvent.VK_E);
        itemExporter.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, ActionEvent.CTRL_MASK));
        itemExporter.addActionListener(e -> exporterDonnees(parent));
        
        JMenuItem itemRapport = new JMenuItem("Générer rapport", KeyEvent.VK_R);
        itemRapport.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, ActionEvent.CTRL_MASK));
        itemRapport.addActionListener(e -> genererRapport(parent));
        
        JMenuItem itemQuitter = new JMenuItem("Quitter", KeyEvent.VK_Q);
        itemQuitter.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, ActionEvent.CTRL_MASK));
        itemQuitter.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(parent, 
                "Voulez-vous vraiment quitter ?", 
                "Confirmation", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
        
        menuFichier.add(itemExporter);
        menuFichier.add(itemRapport);
        menuFichier.addSeparator();
        menuFichier.add(itemQuitter);
        
        // Menu Édition
        JMenu menuEdition = new JMenu("Édition");
        menuEdition.setMnemonic(KeyEvent.VK_E);
        
        JMenuItem itemAjouter = new JMenuItem("Ajouter", KeyEvent.VK_A);
        itemAjouter.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, ActionEvent.CTRL_MASK));
        
        JMenuItem itemModifier = new JMenuItem("Modifier", KeyEvent.VK_M);
        itemModifier.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_M, ActionEvent.CTRL_MASK));
        
        JMenuItem itemSupprimer = new JMenuItem("Supprimer", KeyEvent.VK_S);
        itemSupprimer.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.CTRL_MASK));
        
        JMenuItem itemRechercher = new JMenuItem("Rechercher", KeyEvent.VK_R);
        itemRechercher.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, ActionEvent.CTRL_MASK));
        
        menuEdition.add(itemAjouter);
        menuEdition.add(itemModifier);
        menuEdition.add(itemSupprimer);
        menuEdition.addSeparator();
        menuEdition.add(itemRechercher);
        
        // Menu Affichage
        JMenu menuAffichage = new JMenu("Affichage");
        menuAffichage.setMnemonic(KeyEvent.VK_A);
        
        JCheckBoxMenuItem itemBarreEtat = new JCheckBoxMenuItem("Barre d'état", true);
        JCheckBoxMenuItem itemSidebar = new JCheckBoxMenuItem("Panneau latéral", true);
        
        menuAffichage.add(itemBarreEtat);
        menuAffichage.add(itemSidebar);
        
        // Menu Aide
        JMenu menuAide = new JMenu("Aide");
        menuAide.setMnemonic(KeyEvent.VK_H);
        
        JMenuItem itemAide = new JMenuItem("Aide", KeyEvent.VK_A);
        itemAide.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        itemAide.addActionListener(e -> afficherAide(parent));
        
        JMenuItem itemAPropos = new JMenuItem("À propos", KeyEvent.VK_P);
        itemAPropos.addActionListener(e -> afficherAPropos(parent));
        
        menuAide.add(itemAide);
        menuAide.addSeparator();
        menuAide.add(itemAPropos);
        
        // Ajouter les menus
        menuBar.add(menuFichier);
        menuBar.add(menuEdition);
        menuBar.add(menuAffichage);
        menuBar.add(menuAide);
        
        return menuBar;
    }
    
    private static void exporterDonnees(BibliothequeGUI parent) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Exporter les données");
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        
        if (fileChooser.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
            String chemin = fileChooser.getSelectedFile().getAbsolutePath();
            try {
                com.biblio.export.ExportateurDonnees export = 
                    new com.biblio.export.ExportateurDonnees(
                        parent.getGestionEtudiant(),
                        parent.getGestionLivre(),
                        parent.getGestionEmprunt(),
                        parent.getGestionPenalite()
                    );
                
                export.exporterEtudiantsCSV(chemin + "/etudiants.csv");
                export.exporterLivresCSV(chemin + "/livres.csv");
                export.exporterEmpruntsCSV(chemin + "/emprunts.csv");
                export.sauvegarderRapport(chemin + "/rapport.txt");
                
                JOptionPane.showMessageDialog(parent, 
                    "Données exportées avec succès dans:\n" + chemin,
                    "Export réussi", JOptionPane.INFORMATION_MESSAGE);
                    
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parent, 
                    "Erreur lors de l'export: " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private static void genererRapport(BibliothequeGUI parent) {
        com.biblio.export.ExportateurDonnees export = 
            new com.biblio.export.ExportateurDonnees(
                parent.getGestionEtudiant(),
                parent.getGestionLivre(),
                parent.getGestionEmprunt(),
                parent.getGestionPenalite()
            );
        
        String rapport = export.genererRapportComplet();
        
        JTextArea textArea = new JTextArea(rapport);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 400));
        
        JOptionPane.showMessageDialog(parent, scrollPane, 
            "Rapport de la bibliothèque", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private static void afficherAide(BibliothequeGUI parent) {
        String aide = """
            📚 AIDE - Gestion de Bibliothèque
            
            RACCOURCIS CLAVIER:
            • Ctrl+E : Exporter les données
            • Ctrl+R : Générer un rapport
            • Ctrl+Q : Quitter
            • Ctrl+A : Ajouter un élément
            • Ctrl+M : Modifier l'élément sélectionné
            • Ctrl+S : Supprimer l'élément sélectionné
            • Ctrl+F : Rechercher
            • F1 : Aide
            
            FONCTIONNALITÉS:
            • Gestion complète des étudiants et livres
            • Système d'emprunt avec limites
            • Pénalités automatiques pour les retards
            • Réservation de livres
            • Recommandations personnalisées
            • Statistiques et rapports
            • Export de données CSV
            
            Pour toute question, contactez l'administrateur.
            """;
        
        JTextArea textArea = new JTextArea(aide);
        textArea.setEditable(false);
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));
        
        JOptionPane.showMessageDialog(parent, scrollPane, 
            "Aide - Bibliothèque", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private static void afficherAPropos(BibliothequeGUI parent) {
        String apropos = """
            📚 SYSTÈME DE GESTION DE BIBLIOTHÈQUE
            
            Version: 2.0
            Développé par: Équipe de développement
            Date: 2025
            
            Technologies utilisées:
            • Java Swing
            • Architecture JavaBeans
            • Sérialisation pour la persistance
            
            Fonctionnalités:
            • Interface moderne et intuitive
            • Gestion complète des emprunts
            • Système de pénalités intelligent
            • Recommandations personnalisées
            • Export de données
            
            © 2025 Tous droits réservés
            """;
        
        JOptionPane.showMessageDialog(parent, apropos, 
            "À propos", JOptionPane.INFORMATION_MESSAGE);
    }
}