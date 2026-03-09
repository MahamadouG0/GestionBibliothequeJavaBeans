package com.biblio.console;

import com.biblio.beans.*;
import com.biblio.gestion.*;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class BibliothequeConsole {
    
    private static GestionEtudiant gestionEtudiant;
    private static GestionLivre gestionLivre;
    private static GestionEmprunt gestionEmprunt;
    private static GestionPenalite gestionPenalite;
    private static GestionReservation gestionReservation;
    private static GestionNotification gestionNotification;
    private static Scanner scanner = new Scanner(System.in);
    private static SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

    public static void main(String[] args) {
        try {
            // Initialisation des gestionnaires
            System.out.println("BIBLIOTHEQUE UNIVERSITAIRE - MODE CONSOLE");
            System.out.println("=============================================");
            System.out.println("Chargement des donnees...");
            
            gestionEtudiant = new GestionEtudiant();
            gestionLivre = new GestionLivre();
            gestionPenalite = new GestionPenalite();
            gestionEmprunt = new GestionEmprunt(gestionEtudiant, gestionLivre, gestionPenalite);
            gestionReservation = new GestionReservation(gestionEtudiant, gestionLivre);
            gestionNotification = new GestionNotification(gestionEtudiant, gestionLivre);
            
            System.out.println("Donnees chargees avec succes !\n");
            
            menuPrincipal();
            
        } catch (Exception e) {
            System.err.println("Erreur lors de l'initialisation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void menuPrincipal() {
        int choix;
        do {
            afficherEnTete("MENU PRINCIPAL");
            System.out.println("1.  Gestion des etudiants");
            System.out.println("2.  Gestion des livres");
            System.out.println("3.  Gestion des emprunts");
            System.out.println("4.  Gestion des penalites");
            System.out.println("5.  Gestion des reservations");
            System.out.println("6.  Statistiques et rapports");
            System.out.println("7.  Notifications");
            System.out.println("8.  Sauvegarder toutes les donnees");
            System.out.println("0.  Quitter");
            System.out.print("\nVotre choix: ");
            
            choix = lireEntier();
            
            switch (choix) {
                case 1: menuEtudiants(); break;
                case 2: menuLivres(); break;
                case 3: menuEmprunts(); break;
                case 4: menuPenalites(); break;
                case 5: menuReservations(); break;
                case 6: menuStatistiques(); break;
                case 7: menuNotifications(); break;
                case 8: sauvegarderTout(); break;
                case 0: 
                    System.out.println("\nAu revoir !");
                    try {
                        sauvegarderTout();
                    } catch (Exception e) {
                        System.err.println("Erreur lors de la sauvegarde: " + e.getMessage());
                    }
                    break;
                default: 
                    System.out.println("Choix invalide !");
            }
            
        } while (choix != 0);
    }

    private static void menuEtudiants() {
        int choix;
        do {
            afficherEnTete("GESTION DES ETUDIANTS");
            System.out.println("1.  Ajouter un etudiant");
            System.out.println("2.  Lister tous les etudiants");
            System.out.println("3.  Rechercher un etudiant par ID");
            System.out.println("4.  Modifier un etudiant");
            System.out.println("5.  Supprimer un etudiant");
            System.out.println("6.  Voir les statistiques des etudiants");
            System.out.println("0.  Retour au menu principal");
            System.out.print("\nVotre choix: ");
            
            choix = lireEntier();
            
            switch (choix) {
                case 1: ajouterEtudiant(); break;
                case 2: listerEtudiants(); break;
                case 3: rechercherEtudiant(); break;
                case 4: modifierEtudiant(); break;
                case 5: supprimerEtudiant(); break;
                case 6: statistiquesEtudiants(); break;
                case 0: break;
                default: System.out.println("Choix invalide !");
            }
            
        } while (choix != 0);
    }

    private static void menuLivres() {
        int choix;
        do {
            afficherEnTete("GESTION DES LIVRES");
            System.out.println("1.  Ajouter un livre");
            System.out.println("2.  Lister tous les livres");
            System.out.println("3.  Rechercher un livre par ID");
            System.out.println("4.  Modifier un livre");
            System.out.println("5.  Supprimer un livre");
            System.out.println("6.  Voir les livres disponibles");
            System.out.println("7.  Top livres les plus empruntes");
            System.out.println("0.  Retour au menu principal");
            System.out.print("\nVotre choix: ");
            
            choix = lireEntier();
            
            switch (choix) {
                case 1: ajouterLivre(); break;
                case 2: listerLivres(); break;
                case 3: rechercherLivre(); break;
                case 4: modifierLivre(); break;
                case 5: supprimerLivre(); break;
                case 6: listerLivresDisponibles(); break;
                case 7: topLivres(); break;
                case 0: break;
                default: System.out.println("Choix invalide !");
            }
            
        } while (choix != 0);
    }

    private static void menuEmprunts() {
        int choix;
        do {
            afficherEnTete("GESTION DES EMPRUNTS");
            System.out.println("1.  Nouvel emprunt");
            System.out.println("2.  Retour d'un livre");
            System.out.println("3.  Prolonger un emprunt");
            System.out.println("4.  Lister tous les emprunts");
            System.out.println("5.  Voir les emprunts en retard");
            System.out.println("6.  Voir les emprunts d'un etudiant");
            System.out.println("7.  Rechercher un emprunt par ID");
            System.out.println("0.  Retour au menu principal");
            System.out.print("\nVotre choix: ");
            
            choix = lireEntier();
            
            switch (choix) {
                case 1: nouvelEmprunt(); break;
                case 2: retourEmprunt(); break;
                case 3: prolongerEmprunt(); break;
                case 4: listerEmprunts(); break;
                case 5: listerRetards(); break;
                case 6: empruntsParEtudiant(); break;
                case 7: rechercherEmprunt(); break;
                case 0: break;
                default: System.out.println("Choix invalide !");
            }
            
        } while (choix != 0);
    }

    private static void menuPenalites() {
        int choix;
        do {
            afficherEnTete("GESTION DES PENALITES");
            System.out.println("1.  Ajouter une suspension");
            System.out.println("2.  Ajouter une amende");
            System.out.println("3.  Lister toutes les penalites");
            System.out.println("4.  Voir les penalites d'un etudiant");
            System.out.println("5.  Marquer une amende comme payee");
            System.out.println("6.  Nettoyer les penalites expirees");
            System.out.println("7.  Statistiques des penalites");
            System.out.println("0.  Retour au menu principal");
            System.out.print("\nVotre choix: ");
            
            choix = lireEntier();
            
            switch (choix) {
                case 1: ajouterSuspension(); break;
                case 2: ajouterAmende(); break;
                case 3: listerPenalites(); break;
                case 4: penalitesParEtudiant(); break;
                case 5: marquerPayee(); break;
                case 6: nettoyerPenalites(); break;
                case 7: statsPenalites(); break;
                case 0: break;
                default: System.out.println("Choix invalide !");
            }
            
        } while (choix != 0);
    }

    private static void menuReservations() {
        int choix;
        do {
            afficherEnTete("GESTION DES RESERVATIONS");
            System.out.println("1.  Reserver un livre");
            System.out.println("2.  Annuler une reservation");
            System.out.println("3.  Lister toutes les reservations");
            System.out.println("4.  Voir les reservations d'un etudiant");
            System.out.println("5.  Verifier les reservations expirees");
            System.out.println("0.  Retour au menu principal");
            System.out.print("\nVotre choix: ");
            
            choix = lireEntier();
            
            switch (choix) {
                case 1: reserverLivre(); break;
                case 2: annulerReservation(); break;
                case 3: listerReservations(); break;
                case 4: reservationsParEtudiant(); break;
                case 5: nettoyerReservations(); break;
                case 0: break;
                default: System.out.println("Choix invalide !");
            }
            
        } while (choix != 0);
    }

    private static void menuStatistiques() {
        afficherEnTete("STATISTIQUES ET RAPPORTS");
        
        System.out.println("\nSTATISTIQUES GENERALES");
        System.out.println("═════════════════════════");
        System.out.println("Etudiants: " + gestionEtudiant.getListe().size());
        System.out.println("Livres: " + gestionLivre.getListe().size());
        
        long livresDisponibles = gestionLivre.getListe().stream()
            .filter(LivreBean::isDisponible).count();
        System.out.println("Livres disponibles: " + livresDisponibles);
        
        long empruntsEnCours = gestionEmprunt.getListe().stream()
            .filter(e -> e.getDateRetourEffectif() == null).count();
        System.out.println("Emprunts en cours: " + empruntsEnCours);
        
        long retards = gestionEmprunt.getEmpruntsEnRetard().size();
        System.out.println("Emprunts en retard: " + retards);
        
        GestionPenalite.PenaliteStats stats = gestionPenalite.getStatistiques();
        System.out.println("Penalites actives: " + stats.actives);
        System.out.println("Total amendes: " + stats.totalAmendes + " FCFA");
        System.out.println("Montant percu: " + stats.montantRecu + " FCFA");
        
        System.out.println("\nTOP 5 LIVRES LES PLUS EMPRUNTES");
        System.out.println("═══════════════════════════════════");
        
        gestionLivre.getListe().stream()
            .sorted((l1, l2) -> Integer.compare(l2.getNbEmprunts(), l1.getNbEmprunts()))
            .limit(5)
            .forEach(l -> System.out.printf("   %d. %s (%d emprunts)%n", 
                l.getId(), l.getTitre(), l.getNbEmprunts()));
        
        System.out.println("\nSTATISTIQUES AVANCEES");
        System.out.println("═════════════════════════");
        
        double tauxOccupation = gestionLivre.getListe().isEmpty() ? 0 : 
            (double) (gestionLivre.getListe().size() - livresDisponibles) / gestionLivre.getListe().size() * 100;
        System.out.printf("Taux d'occupation: %.1f%%%n", tauxOccupation);
        
        System.out.println("\nAppuyez sur Entree pour continuer...");
        scanner.nextLine();
    }

    private static void menuNotifications() {
        afficherEnTete("NOTIFICATIONS");
        
        System.out.println("1.  Envoyer des rappels pour les retards");
        System.out.println("2.  Voir l'historique des notifications");
        System.out.println("0.  Retour");
        System.out.print("\nVotre choix: ");
        
        int choix = lireEntier();
        
        switch (choix) {
            case 1:
                gestionNotification.verifierEtEnvoyerRappels(gestionEmprunt, gestionPenalite);
                System.out.println("Rappels envoyes !");
                break;
            case 2:
                System.out.println("\nHISTORIQUE DES NOTIFICATIONS");
                System.out.println("════════════════════════════════");
                gestionNotification.afficherHistorique();
                break;
        }
        
        System.out.println("\nAppuyez sur Entree pour continuer...");
        scanner.nextLine();
    }

    // ==================== METHODES POUR LES ETUDIANTS ====================

   
    private static void ajouterEtudiant() {
    System.out.println("\nAJOUTER UN ETUDIANT");
    System.out.println("══════════════════════");
    
    System.out.print("Matricule: ");
    String matricule = scanner.nextLine();
    
    if (gestionEtudiant.matriculeExiste(matricule)) {
        System.out.println("❌ Ce matricule existe deja !");
        return;
    }
    
    System.out.print("Nom: ");
    String nom = scanner.nextLine();
    System.out.print("Prenom: ");
    String prenom = scanner.nextLine();
    System.out.print("Email: ");
    String email = scanner.nextLine();
    
    try {
        boolean ajoute = gestionEtudiant.ajouterEtudiant(matricule, nom, prenom, email);
        if (ajoute) {
            System.out.println("✅ Etudiant ajoute avec succes !");
        } else {
            System.out.println("❌ Erreur lors de l'ajout de l'etudiant.");
        }
    } catch (IOException e) {
        System.err.println("❌ Erreur: " + e.getMessage());
    }
}
    private static void listerEtudiants() {
    List<EtudiantBean> etudiants = gestionEtudiant.getListe();
    
    if (etudiants.isEmpty()) {
        System.out.println("\n📭 Aucun etudiant enregistre.");
        return;
    }
    
    System.out.println("\n📋 LISTE DES ETUDIANTS");
    System.out.println("══════════════════════");
    System.out.printf("%-5s %-15s %-15s %-15s %-25s %-10s%n", 
        "ID", "Matricule", "Nom", "Prenom", "Email", "Emprunts");
    System.out.println("───── ─────────────── ─────────────── ─────────────── ───────────────────────── ──────────");
    
    // Trier par matricule
    etudiants.sort((e1, e2) -> e1.getMatricule().compareTo(e2.getMatricule()));
    
    for (EtudiantBean e : etudiants) {
        System.out.printf("%-5d %-15s %-15s %-15s %-25s %-10d%n",
            e.getId(), 
            e.getMatricule(),
            e.getNom(), 
            e.getPrenom(), 
            e.getEmail(), 
            e.getEmpruntsEnCours().size());
    }
}

    private static void rechercherEtudiant() {
    System.out.println("\nRECHERCHER UN ETUDIANT");
    System.out.println("═══════════════════════");
    System.out.println("1. Rechercher par ID");
    System.out.println("2. Rechercher par Matricule");
    System.out.print("Choix: ");
    
    int choix = lireEntier();
    
    if (choix == 1) {
        System.out.print("ID de l'etudiant: ");
        int id = lireEntier();
        
        EtudiantBean etu = gestionEtudiant.trouverParId(id);
        if (etu == null) {
            System.out.println("❌ Etudiant non trouve !");
            return;
        }
        afficherDetailsEtudiant(etu);
        
    } else if (choix == 2) {
        System.out.print("Matricule de l'etudiant: ");
        String matricule = scanner.nextLine();
        
        EtudiantBean etu = gestionEtudiant.trouverParMatricule(matricule);
        if (etu == null) {
            System.out.println("❌ Etudiant non trouve !");
            return;
        }
        afficherDetailsEtudiant(etu);
        
    } else {
        System.out.println("❌ Choix invalide !");
    }
}

    
    private static void afficherDetailsEtudiant(EtudiantBean etu) {
    System.out.println("\n📋 DETAILS DE L'ETUDIANT");
    System.out.println("════════════════════════");
    System.out.println("ID: " + etu.getId());
    System.out.println("Matricule: " + etu.getMatricule());
    System.out.println("Nom: " + etu.getNom());
    System.out.println("Prenom: " + etu.getPrenom());
    System.out.println("Email: " + etu.getEmail());
    System.out.println("Emprunts en cours: " + etu.getEmpruntsEnCours().size());
    System.out.println("Penalise: " + (gestionPenalite.estPenalise(etu.getId()) ? "Oui" : "Non"));
}
    private static void modifierEtudiant() {
        System.out.print("\nID de l'etudiant a modifier: ");
        int id = lireEntier();
        
        EtudiantBean etu = gestionEtudiant.trouverParId(id);
        if (etu == null) {
            System.out.println("Etudiant non trouve !");
            return;
        }
        
        System.out.println("Laissez vide pour ne pas modifier");
        System.out.print("Nouveau nom [" + etu.getNom() + "]: ");
        String nom = scanner.nextLine();
        if (!nom.trim().isEmpty()) etu.setNom(nom);
        
        System.out.print("Nouveau prenom [" + etu.getPrenom() + "]: ");
        String prenom = scanner.nextLine();
        if (!prenom.trim().isEmpty()) etu.setPrenom(prenom);
        
        System.out.print("Nouvel email [" + etu.getEmail() + "]: ");
        String email = scanner.nextLine();
        if (!email.trim().isEmpty()) etu.setEmail(email);
        
        try {
            gestionEtudiant.persister();
            System.out.println("Etudiant modifie avec succes !");
        } catch (IOException e) {
            System.err.println("Erreur: " + e.getMessage());
        }
    }

    private static void supprimerEtudiant() {
        System.out.print("\nID de l'etudiant a supprimer: ");
        int id = lireEntier();
        
        EtudiantBean etu = gestionEtudiant.trouverParId(id);
        if (etu == null) {
            System.out.println("Etudiant non trouve !");
            return;
        }
        
        if (!etu.getEmpruntsEnCours().isEmpty()) {
            System.out.println("Impossible de supprimer: l'etudiant a des emprunts en cours !");
            return;
        }
        
        System.out.print("Confirmer la suppression de " + etu.getPrenom() + " " + etu.getNom() + " (o/n): ");
        String confirm = scanner.nextLine();
        
        if (confirm.equalsIgnoreCase("o")) {
            gestionEtudiant.getListe().remove(etu);
            try {
                gestionEtudiant.persister();
                System.out.println("Etudiant supprime !");
            } catch (IOException e) {
                System.err.println("Erreur: " + e.getMessage());
            }
        }
    }

    private static void statistiquesEtudiants() {
        List<EtudiantBean> etudiants = gestionEtudiant.getListe();
        
        System.out.println("\nSTATISTIQUES DES ETUDIANTS");
        System.out.println("══════════════════════════════");
        System.out.println("Total etudiants: " + etudiants.size());
        
        long avecEmprunts = etudiants.stream()
            .filter(e -> !e.getEmpruntsEnCours().isEmpty())
            .count();
        System.out.println("Avec emprunts en cours: " + avecEmprunts);
        
        long penalises = etudiants.stream()
            .filter(e -> gestionPenalite.estPenalise(e.getId()))
            .count();
        System.out.println("Penalises: " + penalises);
    }

    // ==================== METHODES POUR LES LIVRES ====================

        private static void ajouterLivre() {
            System.out.println("\nAJOUTER UN LIVRE");
            System.out.println("══════════════════");

            System.out.print("Titre: ");
            String titre = scanner.nextLine();
            System.out.print("Auteur: ");
            String auteur = scanner.nextLine();
            System.out.print("ISBN: ");
            String isbn = scanner.nextLine();
            System.out.print("Nombre d'exemplaires: ");
            int exemplaires = lireEntier();

            try {
                gestionLivre.ajouterLivre(titre, auteur, isbn, exemplaires);
                System.out.println("Livre ajoute avec succes !");
            } catch (IOException e) {
                System.err.println("Erreur: " + e.getMessage());
            }
        }
        
        private static void listerLivres() {
            List<LivreBean> livres = gestionLivre.getListe();

            if (livres.isEmpty()) {
                System.out.println("\nAucun livre enregistre.");
                return;
            }

            System.out.println("\nLISTE DES LIVRES");
            System.out.println("═══════════════════");
            System.out.printf("%-5s %-30s %-20s %-15s %-10s %-10s %-10s%n", 
                "ID", "Titre", "Auteur", "ISBN", "Dispo", "Total", "Emprunts");
            System.out.println("───── ────────────────────────────── ──────────────────── ─────────────── ────────── ────────── ──────────");

            for (LivreBean l : livres) {
                System.out.printf("%-5d %-30s %-20s %-15s %-10d %-10d %-10d%n",
                    l.getId(), 
                    tronquer(l.getTitre(), 30), 
                    tronquer(l.getAuteur(), 20), 
                    l.getIsbn(),
                    l.getExemplairesDisponibles(),
                    l.getExemplairesTotal(),
                    l.getNbEmprunts());
            }
        }

    private static void rechercherLivre() {
        System.out.print("\nID du livre: ");
        int id = lireEntier();
        
        LivreBean livre = gestionLivre.trouverParId(id);
        if (livre == null) {
            System.out.println("Livre non trouve !");
            return;
        }
        
        System.out.println("\nDETAILS DU LIVRE");
        System.out.println("═══════════════════");
        System.out.println("ID: " + livre.getId());
        System.out.println("Titre: " + livre.getTitre());
        System.out.println("Auteur: " + livre.getAuteur());
        System.out.println("ISBN: " + livre.getIsbn());
        System.out.println("Disponible: " + (livre.isDisponible() ? "Oui" : "Non"));
        System.out.println("Nombre d'emprunts: " + livre.getNbEmprunts());
    }

    private static void modifierLivre() {
        System.out.print("\nID du livre a modifier: ");
        int id = lireEntier();
        
        LivreBean livre = gestionLivre.trouverParId(id);
        if (livre == null) {
            System.out.println("Livre non trouve !");
            return;
        }
        
        System.out.println("Laissez vide pour ne pas modifier");
        System.out.print("Nouveau titre [" + livre.getTitre() + "]: ");
        String titre = scanner.nextLine();
        if (!titre.trim().isEmpty()) livre.setTitre(titre);
        
        System.out.print("Nouvel auteur [" + livre.getAuteur() + "]: ");
        String auteur = scanner.nextLine();
        if (!auteur.trim().isEmpty()) livre.setAuteur(auteur);
        
        System.out.print("Nouvel ISBN [" + livre.getIsbn() + "]: ");
        String isbn = scanner.nextLine();
        if (!isbn.trim().isEmpty()) livre.setIsbn(isbn);
        
        try {
            gestionLivre.persister();
            System.out.println("Livre modifie avec succes !");
        } catch (IOException e) {
            System.err.println("Erreur: " + e.getMessage());
        }
    }

    private static void supprimerLivre() {
        System.out.print("\nID du livre a supprimer: ");
        int id = lireEntier();
        
        LivreBean livre = gestionLivre.trouverParId(id);
        if (livre == null) {
            System.out.println("Livre non trouve !");
            return;
        }
        
        if (!livre.isDisponible()) {
            System.out.println("Impossible de supprimer: le livre est actuellement emprunte !");
            return;
        }
        
        System.out.print("Confirmer la suppression de \"" + livre.getTitre() + "\" (o/n): ");
        String confirm = scanner.nextLine();
        
        if (confirm.equalsIgnoreCase("o")) {
            gestionLivre.getListe().remove(livre);
            try {
                gestionLivre.persister();
                System.out.println("Livre supprime !");
            } catch (IOException e) {
                System.err.println("Erreur: " + e.getMessage());
            }
        }
    }

    private static void listerLivresDisponibles() {
        List<LivreBean> disponibles = gestionLivre.getListe().stream()
            .filter(LivreBean::isDisponible)
            .collect(Collectors.toList());
        
        if (disponibles.isEmpty()) {
            System.out.println("\nAucun livre disponible.");
            return;
        }
        
        System.out.println("\nLIVRES DISPONIBLES");
        System.out.println("═════════════════════");
        System.out.printf("%-5s %-30s %-20s %-15s%n", "ID", "Titre", "Auteur", "ISBN");
        System.out.println("───── ────────────────────────────── ──────────────────── ───────────────");
        
        for (LivreBean l : disponibles) {
            System.out.printf("%-5d %-30s %-20s %-15s%n",
                l.getId(), tronquer(l.getTitre(), 30), tronquer(l.getAuteur(), 20), l.getIsbn());
        }
    }

    private static void topLivres() {
        System.out.println("\nTOP LIVRES LES PLUS EMPRUNTES");
        System.out.println("══════════════════════════════════");
        
        gestionLivre.getListe().stream()
            .sorted((l1, l2) -> Integer.compare(l2.getNbEmprunts(), l1.getNbEmprunts()))
            .limit(10)
            .forEach(l -> System.out.printf("%3d. %s (%d emprunts)%n", 
                l.getId(), l.getTitre(), l.getNbEmprunts()));
    }

    // ==================== METHODES POUR LES EMPRUNTS ====================

    private static void nouvelEmprunt() {
        System.out.println("\nNOUVEL EMPRUNT");
        System.out.println("═════════════════");
        
        listerEtudiants();
        System.out.print("\nID de l'etudiant: ");
        int idEtudiant = lireEntier();
        
        listerLivresDisponibles();
        System.out.print("ID du livre: ");
        int idLivre = lireEntier();
        
        System.out.print("Duree de l'emprunt (jours): ");
        int duree = lireEntier();
        
        try {
            boolean ok = gestionEmprunt.emprunter(idEtudiant, idLivre, duree);
            if (ok) {
                System.out.println("Emprunt enregistre avec succes !");
                
                // Notification de bienvenue si c'est le premier emprunt
                EtudiantBean etu = gestionEtudiant.trouverParId(idEtudiant);
                if (etu != null && etu.getEmpruntsEnCours().size() == 1) {
                    gestionNotification.notifierBienvenue(etu);
                }
            } else {
                System.out.println("Echec de l'emprunt (etudiant penalise ou livre non disponible)");
            }
        } catch (IOException e) {
            System.err.println("Erreur: " + e.getMessage());
        }
    }

    private static void retourEmprunt() {
        System.out.println("\nRETOUR D'EMPRUNT");
        System.out.println("═══════════════════");
        
        listerEmpruntsEnCours();
        System.out.print("\nID de l'emprunt a retourner: ");
        int id = lireEntier();
        
        try {
            boolean ok = gestionEmprunt.retourner(id);
            if (ok) {
                System.out.println("Retour effectue avec succes !");
            } else {
                System.out.println("Echec du retour (emprunt non trouve ou deja retourne)");
            }
        } catch (IOException e) {
            System.err.println("Erreur: " + e.getMessage());
        }
    }

    private static void prolongerEmprunt() {
        System.out.println("\nPROLONGER UN EMPRUNT");
        System.out.println("══════════════════════");
        
        listerEmpruntsEnCours();
        System.out.print("\nID de l'emprunt a prolonger: ");
        int id = lireEntier();
        
        System.out.print("Jours supplementaires: ");
        int jours = lireEntier();
        
        try {
            boolean ok = gestionEmprunt.prolongerEmprunt(id, jours);
            if (ok) {
                System.out.println("Emprunt prolonge avec succes !");
            } else {
                System.out.println("Echec de la prolongation");
            }
        } catch (IOException e) {
            System.err.println("Erreur: " + e.getMessage());
        }
    }

    private static void listerEmprunts() {
        List<EmpruntBean> emprunts = gestionEmprunt.getListe();
        
        if (emprunts.isEmpty()) {
            System.out.println("\nAucun emprunt enregistre.");
            return;
        }
        
        System.out.println("\nLISTE DES EMPRUNTS");
        System.out.println("═════════════════════");
        System.out.printf("%-5s %-20s %-25s %-12s %-12s %-12s %-10s%n",
            "ID", "Etudiant", "Livre", "Date emprunt", "Retour prevu", "Retour eff.", "Statut");
        System.out.println("───── ──────────────────── ───────────────────────── ──────────── ──────────── ──────────── ──────────");
        
        for (EmpruntBean e : emprunts) {
            EtudiantBean etu = gestionEtudiant.trouverParId(e.getIdEtudiant());
            LivreBean livre = gestionLivre.trouverParId(e.getIdLivre());
            
            String nomEtudiant = (etu != null) ? etu.getPrenom() + " " + etu.getNom() : "?";
            String titreLivre = (livre != null) ? tronquer(livre.getTitre(), 20) : "?";
            
            String statut;
            if (e.getDateRetourEffectif() != null) {
                statut = "Termine";
            } else if (e.isEstEnRetard()) {
                statut = "Retard";
            } else {
                statut = "En cours";
            }
            
            System.out.printf("%-5d %-20s %-25s %-12s %-12s %-12s %-10s%n",
                e.getId(),
                tronquer(nomEtudiant, 20),
                titreLivre,
                dateFormat.format(e.getDateEmprunt()),
                dateFormat.format(e.getDateRetourPrevu()),
                e.getDateRetourEffectif() != null ? dateFormat.format(e.getDateRetourEffectif()) : "-",
                statut);
        }
    }

    private static void listerRetards() {
        List<EmpruntBean> retards = gestionEmprunt.getEmpruntsEnRetard();
        
        if (retards.isEmpty()) {
            System.out.println("\nAucun emprunt en retard !");
            return;
        }
        
        System.out.println("\nEMPRUNTS EN RETARD");
        System.out.println("═════════════════════");
        System.out.printf("%-5s %-20s %-25s %-12s %-12s %-10s%n",
            "ID", "Etudiant", "Livre", "Retour prevu", "Jours retard", "Statut");
        System.out.println("───── ──────────────────── ───────────────────────── ──────────── ──────────── ──────────");
        
        for (EmpruntBean e : retards) {
            EtudiantBean etu = gestionEtudiant.trouverParId(e.getIdEtudiant());
            LivreBean livre = gestionLivre.trouverParId(e.getIdLivre());
            
            String nomEtudiant = (etu != null) ? etu.getPrenom() + " " + etu.getNom() : "?";
            String titreLivre = (livre != null) ? tronquer(livre.getTitre(), 20) : "?";
            
            System.out.printf("%-5d %-20s %-25s %-12s %-12d %-10s%n",
                e.getId(),
                tronquer(nomEtudiant, 20),
                titreLivre,
                dateFormat.format(e.getDateRetourPrevu()),
                e.getJoursRetard(),
                "En retard");
        }
    }

    private static void empruntsParEtudiant() {
        System.out.print("\nID de l'etudiant: ");
        int id = lireEntier();
        
        EtudiantBean etu = gestionEtudiant.trouverParId(id);
        if (etu == null) {
            System.out.println("Etudiant non trouve !");
            return;
        }
        
        List<EmpruntBean> emprunts = gestionEmprunt.getListe().stream()
            .filter(e -> e.getIdEtudiant() == id)
            .collect(Collectors.toList());
        
        if (emprunts.isEmpty()) {
            System.out.println("\nAucun emprunt pour cet etudiant.");
            return;
        }
        
        System.out.println("\nEMPRUNTS DE " + etu.getPrenom() + " " + etu.getNom());
        System.out.println("═══════════════════════════════════════════");
        
        for (EmpruntBean e : emprunts) {
            LivreBean livre = gestionLivre.trouverParId(e.getIdLivre());
            String titreLivre = (livre != null) ? livre.getTitre() : "?";
            
            String statut;
            if (e.getDateRetourEffectif() != null) {
                statut = "Termine le " + dateFormat.format(e.getDateRetourEffectif());
            } else if (e.isEstEnRetard()) {
                statut = "En retard (" + e.getJoursRetard() + "j)";
            } else {
                statut = "En cours (retour prevu le " + dateFormat.format(e.getDateRetourPrevu()) + ")";
            }
            
            System.out.println("  • " + titreLivre + " - " + statut);
        }
    }

    private static void rechercherEmprunt() {
        System.out.print("\nID de l'emprunt: ");
        int id = lireEntier();
        
        EmpruntBean e = gestionEmprunt.trouverParId(id);
        if (e == null) {
            System.out.println("Emprunt non trouve !");
            return;
        }
        
        EtudiantBean etu = gestionEtudiant.trouverParId(e.getIdEtudiant());
        LivreBean livre = gestionLivre.trouverParId(e.getIdLivre());
        
        System.out.println("\nDETAILS DE L'EMPRUNT");
        System.out.println("═══════════════════════");
        System.out.println("ID: " + e.getId());
        System.out.println("Etudiant: " + (etu != null ? etu.getPrenom() + " " + etu.getNom() : "?"));
        System.out.println("Livre: " + (livre != null ? livre.getTitre() : "?"));
        System.out.println("Date d'emprunt: " + dateFormat.format(e.getDateEmprunt()));
        System.out.println("Date de retour prevue: " + dateFormat.format(e.getDateRetourPrevu()));
        
        if (e.getDateRetourEffectif() != null) {
            System.out.println("Date de retour effectif: " + dateFormat.format(e.getDateRetourEffectif()));
            if (e.isEstEnRetard()) {
                System.out.println("Retard de " + e.getJoursRetard() + " jours");
            }
        } else {
            System.out.println("Statut: " + (e.isEstEnRetard() ? "En retard" : "En cours"));
            if (e.isEstEnRetard()) {
                System.out.println("Jours de retard: " + e.getJoursRetard());
            }
        }
    }

    private static void listerEmpruntsEnCours() {
        List<EmpruntBean> enCours = gestionEmprunt.getListe().stream()
            .filter(e -> e.getDateRetourEffectif() == null)
            .collect(Collectors.toList());
        
        if (enCours.isEmpty()) {
            System.out.println("\nAucun emprunt en cours.");
            return;
        }
        
        System.out.println("\nEMPRUNTS EN COURS");
        System.out.println("═════════════════════");
        
        for (EmpruntBean e : enCours) {
            EtudiantBean etu = gestionEtudiant.trouverParId(e.getIdEtudiant());
            LivreBean livre = gestionLivre.trouverParId(e.getIdLivre());
            
            String nomEtudiant = (etu != null) ? etu.getPrenom() + " " + etu.getNom() : "?";
            String titreLivre = (livre != null) ? livre.getTitre() : "?";
            String statut = e.isEstEnRetard() ? "Retard" : "OK";
            
            System.out.printf("  • [%d] %s - %s (retour: %s) %s%n",
                e.getId(), nomEtudiant, titreLivre, 
                dateFormat.format(e.getDateRetourPrevu()), statut);
        }
    }

    // ==================== METHODES POUR LES PENALITES ====================

    private static void ajouterSuspension() {
        System.out.println("\nAJOUTER UNE SUSPENSION");
        System.out.println("══════════════════════════");
        
        listerEtudiants();
        System.out.print("\nID de l'etudiant: ");
        int id = lireEntier();
        
        EtudiantBean etu = gestionEtudiant.trouverParId(id);
        if (etu == null) {
            System.out.println("Etudiant non trouve !");
            return;
        }
        
        System.out.print("Duree de la suspension (jours): ");
        int duree = lireEntier();
        
        System.out.print("Raison: ");
        String raison = scanner.nextLine();
        
        try {
            gestionPenalite.ajouterPenalite(id, duree, raison);
            System.out.println("Suspension ajoutee avec succes !");
        } catch (IOException e) {
            System.err.println("Erreur: " + e.getMessage());
        }
    }

    private static void ajouterAmende() {
        System.out.println("\nAJOUTER UNE AMENDE");
        System.out.println("══════════════════════");
        
        listerEtudiants();
        System.out.print("\nID de l'etudiant: ");
        int id = lireEntier();
        
        EtudiantBean etu = gestionEtudiant.trouverParId(id);
        if (etu == null) {
            System.out.println("Etudiant non trouve !");
            return;
        }
        
        System.out.print("Montant de l'amende (FCFA): ");
        double montant = lireDouble();
        
        System.out.print("Raison: ");
        String raison = scanner.nextLine();
        
        try {
            gestionPenalite.ajouterAmende(id, montant, raison);
            System.out.println("Amende ajoutee avec succes !");
        } catch (IOException e) {
            System.err.println("Erreur: " + e.getMessage());
        }
    }

    private static void listerPenalites() {
        List<PenaliteBean> penalites = gestionPenalite.getListe();
        
        if (penalites.isEmpty()) {
            System.out.println("\nAucune penalite enregistree.");
            return;
        }
        
        System.out.println("\nLISTE DES PENALITES");
        System.out.println("═══════════════════════");
        System.out.printf("%-5s %-20s %-15s %-12s %-12s %-12s %-10s%n",
            "ID", "Etudiant", "Type", "Debut", "Fin", "Montant", "Statut");
        System.out.println("───── ──────────────────── ─────────────── ──────────── ──────────── ──────────── ──────────");
        
        for (PenaliteBean p : penalites) {
            EtudiantBean etu = gestionEtudiant.trouverParId(p.getIdEtudiant());
            String nomEtudiant = (etu != null) ? etu.getPrenom() + " " + etu.getNom() : "?";
            String montant = (p.getMontant() > 0) ? String.format("%,.0f", p.getMontant()) + " F" : "-";
            
            System.out.printf("%-5d %-20s %-15s %-12s %-12s %-12s %-10s%n",
                p.getId(),
                tronquer(nomEtudiant, 20),
                p.getLibelleType(),
                dateFormat.format(p.getDateDebut()),
                dateFormat.format(p.getDateFin()),
                montant,
                p.getStatut());
        }
    }

    private static void penalitesParEtudiant() {
        System.out.print("\nID de l'etudiant: ");
        int id = lireEntier();
        
        EtudiantBean etu = gestionEtudiant.trouverParId(id);
        if (etu == null) {
            System.out.println("Etudiant non trouve !");
            return;
        }
        
        List<PenaliteBean> penalites = gestionPenalite.getHistoriqueEtudiant(id);
        
        if (penalites.isEmpty()) {
            System.out.println("\nAucune penalite pour cet etudiant.");
            return;
        }
        
        System.out.println("\nPENALITES DE " + etu.getPrenom() + " " + etu.getNom());
        System.out.println("═══════════════════════════════════════════");
        
        for (PenaliteBean p : penalites) {
            String montant = (p.getMontant() > 0) ? String.format("%,.0f FCFA", p.getMontant()) : "";
            System.out.printf("  • %s - %s (%s) %s%n",
                p.getLibelleType(),
                dateFormat.format(p.getDateDebut()) + " au " + dateFormat.format(p.getDateFin()),
                p.getStatut(),
                montant);
            if (p.getRaison() != null && !p.getRaison().isEmpty()) {
                System.out.println("    Raison: " + p.getRaison());
            }
        }
    }

    private static void marquerPayee() {
        System.out.println("\nMARQUER UNE AMENDE COMME PAYEE");
        System.out.println("══════════════════════════════════");
        
        // Afficher seulement les amendes non payees
        List<PenaliteBean> amendes = gestionPenalite.getListe().stream()
            .filter(p -> "AMENDE".equals(p.getType()) && !p.isEstPaiementEffectue())
            .collect(Collectors.toList());
        
        if (amendes.isEmpty()) {
            System.out.println("Aucune amende en attente de paiement.");
            return;
        }
        
        System.out.println("\nAmendes en attente:");
        for (PenaliteBean p : amendes) {
            EtudiantBean etu = gestionEtudiant.trouverParId(p.getIdEtudiant());
            System.out.printf("  [%d] %s - %,.0f FCFA - %s%n",
                p.getId(),
                (etu != null ? etu.getPrenom() + " " + etu.getNom() : "?"),
                p.getMontant(),
                p.getRaison());
        }
        
        System.out.print("\nID de l'amende a marquer comme payee: ");
        int id = lireEntier();
        
        try {
            boolean ok = gestionPenalite.marquerPayee(id);
            if (ok) {
                System.out.println("Amende marquee comme payee !");
            } else {
                System.out.println("Amende non trouvee ou deja payee !");
            }
        } catch (IOException e) {
            System.err.println("Erreur: " + e.getMessage());
        }
    }

    private static void nettoyerPenalites() {
        System.out.println("\nNETTOYER LES PENALITES EXPIREES");
        System.out.println("═══════════════════════════════════");
        
        try {
            int nb = gestionPenalite.nettoyerPenalitesExpirees();
            System.out.println(nb + " penalite(s) expiree(s) supprimee(s).");
        } catch (IOException e) {
            System.err.println("Erreur: " + e.getMessage());
        }
    }

    private static void statsPenalites() {
        GestionPenalite.PenaliteStats stats = gestionPenalite.getStatistiques();
        
        System.out.println("\nSTATISTIQUES DES PENALITES");
        System.out.println("═══════════════════════════════");
        System.out.println("Total penalites: " + stats.total);
        System.out.println("Penalites actives: " + stats.actives);
        System.out.println("  • Suspensions: " + stats.suspendues);
        System.out.println("  • Amendes: " + stats.amendes);
        System.out.println("Amendes payees: " + stats.payees);
        System.out.printf("Total amendes: %,.0f FCFA%n", stats.totalAmendes);
        System.out.printf("Montant percu: %,.0f FCFA%n", stats.montantRecu);
        System.out.printf("Taux de recouvrement: %.1f%%%n", 
            (stats.totalAmendes > 0) ? (stats.montantRecu * 100 / stats.totalAmendes) : 0);
    }

    // ==================== METHODES POUR LES RESERVATIONS ====================

    private static void reserverLivre() {
        System.out.println("\nRESERVER UN LIVRE");
        System.out.println("═════════════════════");
        
        listerEtudiants();
        System.out.print("\nID de l'etudiant: ");
        int idEtudiant = lireEntier();
        
        listerLivres();
        System.out.print("ID du livre a reserver: ");
        int idLivre = lireEntier();
        
        try {
            boolean ok = gestionReservation.reserver(idEtudiant, idLivre);
            if (ok) {
                System.out.println("Reservation effectuee avec succes !");
            } else {
                System.out.println("Echec de la reservation (deja reserve ou limite atteinte)");
            }
        } catch (IOException e) {
            System.err.println("Erreur: " + e.getMessage());
        }
    }

    private static void annulerReservation() {
        System.out.println("\nANNULER UNE RESERVATION");
        System.out.println("═══════════════════════════");
        
        listerReservations();
        System.out.print("\nID de la reservation a annuler: ");
        int id = lireEntier();
        
        try {
            boolean ok = gestionReservation.annulerReservation(id);
            if (ok) {
                System.out.println("Reservation annulee !");
            } else {
                System.out.println("Reservation non trouvee ou deja expiree !");
            }
        } catch (IOException e) {
            System.err.println("Erreur: " + e.getMessage());
        }
    }

    private static void listerReservations() {
        List<ReservationBean> reservations = gestionReservation.getListe();
        
        if (reservations.isEmpty()) {
            System.out.println("\nAucune reservation.");
            return;
        }
        
        System.out.println("\nLISTE DES RESERVATIONS");
        System.out.println("══════════════════════════");
        System.out.printf("%-5s %-20s %-25s %-12s %-12s %-10s%n",
            "ID", "Etudiant", "Livre", "Reservation", "Expiration", "Statut");
        System.out.println("───── ──────────────────── ───────────────────────── ──────────── ──────────── ──────────");
        
        for (ReservationBean r : reservations) {
            EtudiantBean etu = gestionEtudiant.trouverParId(r.getIdEtudiant());
            LivreBean livre = gestionLivre.trouverParId(r.getIdLivre());
            
            String nomEtudiant = (etu != null) ? etu.getPrenom() + " " + etu.getNom() : "?";
            String titreLivre = (livre != null) ? tronquer(livre.getTitre(), 20) : "?";
            
            System.out.printf("%-5d %-20s %-25s %-12s %-12s %-10s%n",
                r.getId(),
                tronquer(nomEtudiant, 20),
                titreLivre,
                dateFormat.format(r.getDateReservation()),
                dateFormat.format(r.getDateExpiration()),
                r.getStatut().getLibelle());
        }
    }

    private static void reservationsParEtudiant() {
        System.out.print("\nID de l'etudiant: ");
        int id = lireEntier();
        
        EtudiantBean etu = gestionEtudiant.trouverParId(id);
        if (etu == null) {
            System.out.println("Etudiant non trouve !");
            return;
        }
        
        List<ReservationBean> reservations = gestionReservation.getReservationsEtudiant(id);
        
        if (reservations.isEmpty()) {
            System.out.println("\nAucune reservation pour cet etudiant.");
            return;
        }
        
        System.out.println("\nRESERVATIONS DE " + etu.getPrenom() + " " + etu.getNom());
        System.out.println("═══════════════════════════════════════════");
        
        for (ReservationBean r : reservations) {
            LivreBean livre = gestionLivre.trouverParId(r.getIdLivre());
            System.out.printf("  • %s - Reserve le %s (expire le %s) - %s%n",
                (livre != null ? livre.getTitre() : "?"),
                dateFormat.format(r.getDateReservation()),
                dateFormat.format(r.getDateExpiration()),
                r.getStatut().getLibelle());
        }
    }

    private static void nettoyerReservations() {
        System.out.println("\nVERIFIER LES RESERVATIONS EXPIREES");
        System.out.println("═══════════════════════════════════════");
        
        try {
            int nb = gestionReservation.nettoyerReservationsExpirees();
            System.out.println(nb + " reservation(s) expiree(s) marquee(s).");
        } catch (IOException e) {
            System.err.println("Erreur: " + e.getMessage());
        }
    }

    // ==================== METHODES UTILITAIRES ====================

    private static void sauvegarderTout() {
        try {
            gestionEtudiant.persister();
            gestionLivre.persister();
            gestionEmprunt.persister();
            gestionPenalite.persister();
            gestionReservation.persister();
            System.out.println("Toutes les donnees ont ete sauvegardees !");
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde: " + e.getMessage());
        }
    }

    private static void afficherEnTete(String titre) {
        System.out.println("\n\n" + "=".repeat(60));
        System.out.println("  " + titre);
        System.out.println("=".repeat(60));
    }

    private static int lireEntier() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Veuillez entrer un nombre valide: ");
            }
        }
    }

    private static double lireDouble() {
        while (true) {
            try {
                return Double.parseDouble(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Veuillez entrer un nombre valide: ");
            }
        }
    }

    private static String tronquer(String str, int longueur) {
        if (str == null) return "";
        if (str.length() <= longueur) return str;
        return str.substring(0, longueur - 3) + "...";
    }
}