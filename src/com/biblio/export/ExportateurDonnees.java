package com.biblio.export;

import com.biblio.beans.*;
import com.biblio.gestion.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.stream.Collectors;

public class ExportateurDonnees {
    
    private GestionEtudiant gestionEtudiant;
    private GestionLivre gestionLivre;
    private GestionEmprunt gestionEmprunt;
    private GestionPenalite gestionPenalite;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

    public ExportateurDonnees(GestionEtudiant ge, GestionLivre gl, 
                              GestionEmprunt ge2, GestionPenalite gp) {
        this.gestionEtudiant = ge;
        this.gestionLivre = gl;
        this.gestionEmprunt = ge2;
        this.gestionPenalite = gp;
    }

    /**
     * Génère un rapport complet de la bibliothèque
     */
    public String genererRapportComplet() {
        StringBuilder rapport = new StringBuilder();
        
        rapport.append("=".repeat(60)).append("\n");
        rapport.append("RAPPORT COMPLET DE LA BIBLIOTHÈQUE\n");
        rapport.append("Généré le: ").append(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new java.util.Date())).append("\n");
        rapport.append("=".repeat(60)).append("\n\n");

        // Statistiques générales
        rapport.append("📊 STATISTIQUES GÉNÉRALES\n");
        rapport.append("-".repeat(40)).append("\n");
        rapport.append("Étudiants inscrits: ").append(gestionEtudiant.getListe().size()).append("\n");
        rapport.append("Livres dans la collection: ").append(gestionLivre.getListe().size()).append("\n");
        
        long livresDisponibles = gestionLivre.getListe().stream()
            .filter(LivreBean::isDisponible).count();
        rapport.append("Livres disponibles: ").append(livresDisponibles).append("\n");
        
        long empruntsEnCours = gestionEmprunt.getListe().stream()
            .filter(e -> e.getDateRetourEffectif() == null).count();
        rapport.append("Emprunts en cours: ").append(empruntsEnCours).append("\n");
        
        long empruntsEnRetard = gestionEmprunt.getEmpruntsEnRetard().size();
        rapport.append("Emprunts en retard: ").append(empruntsEnRetard).append("\n\n");

        // Pénalités
        GestionPenalite.PenaliteStats stats = gestionPenalite.getStatistiques();
        rapport.append("⚠️ PÉNALITÉS ET AMENDES\n");
        rapport.append("-".repeat(40)).append("\n");
        rapport.append("Total pénalités: ").append(stats.total).append("\n");
        rapport.append("Pénalités actives: ").append(stats.actives).append("\n");
        rapport.append("Amendes totales: ").append(stats.totalAmendes).append(" FCFA\n");
        rapport.append("Montant reçu: ").append(stats.montantRecu).append(" FCFA\n\n");

        // Top livres
        rapport.append("📚 TOP 5 LIVRES LES PLUS EMPRUNTÉS\n");
        rapport.append("-".repeat(40)).append("\n");
        
        // Compter les emprunts par livre
        java.util.Map<Integer, Long> empruntsParLivre = gestionEmprunt.getListe().stream()
            .collect(Collectors.groupingBy(EmpruntBean::getIdLivre, Collectors.counting()));
        
        empruntsParLivre.entrySet().stream()
            .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
            .limit(5)
            .forEach(entry -> {
                LivreBean livre = gestionLivre.trouverParId(entry.getKey());
                if (livre != null) {
                    rapport.append("• ").append(livre.getTitre())
                        .append(" (").append(entry.getValue()).append(" emprunts)\n");
                }
            });

        return rapport.toString();
    }

    /**
     * Exporte les données en CSV
     */
    public boolean exporterEtudiantsCSV(String cheminFichier) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(cheminFichier))) {
            writer.println("ID;Nom;Prénom;Email;Emprunts en cours");
            
            for (EtudiantBean e : gestionEtudiant.getListe()) {
                writer.printf("%d;%s;%s;%s;%d%n",
                    e.getId(),
                    e.getNom(),
                    e.getPrenom(),
                    e.getEmail(),
                    e.getEmpruntsEnCours().size()
                );
            }
        }
        return true;
    }

    public boolean exporterLivresCSV(String cheminFichier) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(cheminFichier))) {
            writer.println("ID;Titre;Auteur;ISBN;Disponible");
            
            for (LivreBean l : gestionLivre.getListe()) {
                writer.printf("%d;%s;%s;%s;%s%n",
                    l.getId(),
                    l.getTitre(),
                    l.getAuteur(),
                    l.getIsbn(),
                    l.isDisponible() ? "Oui" : "Non"
                );
            }
        }
        return true;
    }

    public boolean exporterEmpruntsCSV(String cheminFichier) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(cheminFichier))) {
            writer.println("ID;Étudiant;Livre;Date emprunt;Date retour prévu;Date retour effectif;Statut");
            
            for (EmpruntBean e : gestionEmprunt.getListe()) {
                String statut;
                if (e.getDateRetourEffectif() != null) {
                    statut = "Terminé";
                } else if (e.isEstEnRetard()) {
                    statut = "En retard";
                } else {
                    statut = "En cours";
                }
                
                writer.printf("%d;%d;%d;%s;%s;%s;%s%n",
                    e.getId(),
                    e.getIdEtudiant(),
                    e.getIdLivre(),
                    dateFormat.format(e.getDateEmprunt()),
                    dateFormat.format(e.getDateRetourPrevu()),
                    e.getDateRetourEffectif() != null ? dateFormat.format(e.getDateRetourEffectif()) : "",
                    statut
                );
            }
        }
        return true;
    }

    public void sauvegarderRapport(String string) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}