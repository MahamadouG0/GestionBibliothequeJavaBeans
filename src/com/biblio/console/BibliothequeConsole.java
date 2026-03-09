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
            System.out.println("📚 BIBLIOTHÈQUE UNIVERSITAIRE - MODE CONSOLE");
            System.out.println("=============================================");
            System.out.println("Chargement des données...");
            
            gestionEtudiant = new GestionEtudiant();
            gestionLivre = new GestionLivre();
            gestionPenalite = new GestionPenalite();
            gestionEmprunt = new GestionEmprunt(gestionEtudiant, gestionLivre, gestionPenalite);
            gestionReservation = new GestionReservation(gestionEtudiant, gestionLivre);
            gestionNotification = new GestionNotification(gestionEtudiant, gestionLivre);
            
            System.out.println("✅ Données chargées avec succès !\n");
            
            menuPrincipal();
            
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'initialisation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void menuPrincipal() {
        int choix;
        do {
            afficherEnTete("MENU PRINCIPAL");
            System.out.println("1. 👥 Gestion des étudiants");
            System.out.println("2. 📚 Gestion des livres");
            System.out.println("3. 📋 Gestion des emprunts");
            System.out.println("4. ⚠️ Gestion des pénalités");
            System.out.println("5. 📌 Gestion des réservations");
            System.out.println("6. 📊 Statistiques et rapports");
            System.out.println("7. 🔔 Notifications");
            System.out.println("8. 💾 Sauvegarder toutes les données");
            System.out.println("0. 🚪 Quitter");
            System.out.print("\n👉 Votre choix: ");
            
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
                    System.out.println("\n👋 Au revoir !");
                    try {
                        sauvegarderTout();
                    } catch (Exception e) {
                        System.err.println("Erreur lors de la sauvegarde: " + e.getMessage());
                    }
                    break;
                default: 
                    System.out.println("❌ Choix invalide !");
            }
            
        } while (choix != 0);
    }

    private static void menuEtudiants() {
        int choix;
        do {
            afficherEnTete("GESTION DES ÉTUDIANTS");
            System.out.println("1. ➕ Ajouter un étudiant");
            System.out.println("2. 📋 Lister tous les étudiants");
            System.out.println("3. 🔍 Rechercher un étudiant par ID");
            System.out.println("4. ✏️ Modifier un étudiant");
            System.out.println("5. ❌ Supprimer un étudiant");
            System.out.println("6. 📊 Voir les statistiques des étudiants");
            System.out.println("0. 🔙 Retour au menu principal");
            System.out.print("\n👉 Votre choix: ");
            
            choix = lireEntier();
            
            switch (choix) {
                case 1: ajouterEtudiant(); break;
                case 2: listerEtudiants(); break;
                case 3: rechercherEtudiant(); break;
                case 4: modifierEtudiant(); break;
                case 5: supprimerEtudiant(); break;
                case 6: statistiquesEtudiants(); break;
                case 0: break;
                default: System.out.println("❌ Choix invalide !");
            }
            
        } while (choix != 0);
    }

    private static void menuLivres() {
        int choix;
        do {
            afficherEnTete("GESTION DES LIVRES");
            System.out.println("1. ➕ Ajouter un livre");
            System.out.println("2. 📋 Lister tous les livres");
            System.out.println("3. 🔍 Rechercher un livre par ID");
            System.out.println("4. ✏️ Modifier un livre");
            System.out.println("5. ❌ Supprimer un livre");
            System.out.println("6. 📚 Voir les livres disponibles");
            System.out.println("7. 📊 Top livres les plus empruntés");
            System.out.println("0. 🔙 Retour au menu principal");
            System.out.print("\n👉 Votre choix: ");
            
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
                default: System.out.println("❌ Choix invalide !");
            }
            
        } while (choix != 0);
    }

    private static void menuEmprunts() {
        int choix;
        do {
            afficherEnTete("GESTION DES EMPRUNTS");
            System.out.println("1. 📋 Nouvel emprunt");
            System.out.println("2. ↩️ Retour d'un livre");
            System.out.println("3. ⏱️ Prolonger un emprunt");
            System.out.println("4. 📋 Lister tous les emprunts");
            System.out.println("5. ⚠️ Voir les emprunts en retard");
            System.out.println("6. 👤 Voir les emprunts d'un étudiant");
            System.out.println("7. 🔍 Rechercher un emprunt par ID");
            System.out.println("0. 🔙 Retour au menu principal");
            System.out.print("\n👉 Votre choix: ");
            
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
                default: System.out.println("❌ Choix invalide !");
            }
            
        } while (choix != 0);
    }

    private static void menuPenalites() {
        int choix;
        do {
            afficherEnTete("GESTION DES PÉNALITÉS");
            System.out.println("1. ⚠️ Ajouter une suspension");
            System.out.println("2. 💰 Ajouter une amende");
            System.out.println("3. 📋 Lister toutes les pénalités");
            System.out.println("4. 👤 Voir les pénalités d'un étudiant");
            System.out.println("5. 💳 Marquer une amende comme payée");
            System.out.println("6. 🧹 Nettoyer les pénalités expirées");
            System.out.println("7. 📊 Statistiques des pénalités");
            System.out.println("0. 🔙 Retour au menu principal");
            System.out.print("\n👉 Votre choix: ");
            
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
                default: System.out.println("❌ Choix invalide !");
            }
            
        } while (choix != 0);
    }

    private static void menuReservations() {
        int choix;
        do {
            afficherEnTete("GESTION DES RÉSERVATIONS");
            System.out.println("1. 📌 Réserver un livre");
            System.out.println("2. ❌ Annuler une réservation");
            System.out.println("3. 📋 Lister toutes les réservations");
            System.out.println("4. 👤 Voir les réservations d'un étudiant");
            System.out.println("5. 🔄 Vérifier les réservations expirées");
            System.out.println("0. 🔙 Retour au menu principal");
            System.out.print("\n👉 Votre choix: ");
            
            choix = lireEntier();
            
            switch (choix) {
                case 1: reserverLivre(); break;
                case 2: annulerReservation(); break;
                case 3: listerReservations(); break;
                case 4: reservationsParEtudiant(); break;
                case 5: nettoyerReservations(); break;
                case 0: break;
                default: System.out.println("❌ Choix invalide !");
            }
            
        } while (choix != 0);
    }

    private static void menuStatistiques() {
        afficherEnTete("STATISTIQUES ET RAPPORTS");
        
        System.out.println("\n📊 STATISTIQUES GÉNÉRALES");
        System.out.println("═════════════════════════");
        System.out.println("👥 Étudiants: " + gestionEtudiant.getListe().size());
        System.out.println("📚 Livres: " + gestionLivre.getListe().size());
        
        long livresDisponibles = gestionLivre.getListe().stream()
            .filter(LivreBean::isDisponible).count();
        System.out.println("✅ Livres disponibles: " + livresDisponibles);
        
        long empruntsEnCours = gestionEmprunt.getListe().stream()
            .filter(e -> e.getDateRetourEffectif() == null).count();
        System.out.println("📋 Emprunts en cours: " + empruntsEnCours);
        
        long retards = gestionEmprunt.getEmpruntsEnRetard().size();
        System.out.println("⚠️ Emprunts en retard: " + retards);
        
        GestionPenalite.PenaliteStats stats = gestionPenalite.getStatistiques();
        System.out.println("⛔ Pénalités actives: " + stats.actives);
        System.out.println("💰 Total amendes: " + stats.totalAmendes + " FCFA");
        System.out.println("💳 Montant perçu: " + stats.montantRecu + " FCFA");
        
        System.out.println("\n📈 TOP 5 LIVRES LES PLUS EMPRUNTÉS");
        System.out.println("═══════════════════════════════════");
        
        gestionLivre.getListe().stream()
            .sorted((l1, l2) -> Integer.compare(l2.getNbEmprunts(), l1.getNbEmprunts()))
            .limit(5)
            .forEach(l -> System.out.printf("   %d. %s (%d emprunts)%n", 
                l.getId(), l.getTitre(), l.getNbEmprunts()));
        
        System.out.println("\n⏱️  STATISTIQUES AVANCÉES");
        System.out.println("═════════════════════════");
        
        double tauxOccupation = gestionLivre.getListe().isEmpty() ? 0 : 
            (double) (gestionLivre.getListe().size() - livresDisponibles) / gestionLivre.getListe().size() * 100;
        System.out.printf("📊 Taux d'occupation: %.1f%%%n", tauxOccupation);
        
        System.out.println("\nAppuyez sur Entrée pour continuer...");
        scanner.nextLine();
    }

    private static void menuNotifications() {
        afficherEnTete("NOTIFICATIONS");
        
        System.out.println("1. 🔔 Envoyer des rappels pour les retards");
        System.out.println("2. 📋 Voir l'historique des notifications");
        System.out.println("0. 🔙 Retour");
        System.out.print("\n👉 Votre choix: ");
        
        int choix = lireEntier();
        
        switch (choix) {
            case 1:
                gestionNotification.verifierEtEnvoyerRappels(gestionEmprunt, gestionPenalite);
                System.out.println("✅ Rappels envoyés !");
                break;
            case 2:
                System.out.println("\n📋 HISTORIQUE DES NOTIFICATIONS");
                System.out.println("════════════════════════════════");
                gestionNotification.afficherHistorique();
                break;
        }
        
        System.out.println("\nAppuyez sur Entrée pour continuer...");
        scanner.nextLine();
    }

    // ==================== MÉTHODES POUR LES ÉTUDIANTS ====================

    private static void ajouterEtudiant() {
        System.out.println("\n➕ AJOUTER UN ÉTUDIANT");
        System.out.println("══════════════════════");
        
        System.out.print("Nom: ");
        String nom = scanner.nextLine();
        System.out.print("Prénom: ");
        String prenom = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        
        try {
            gestionEtudiant.ajouterEtudiant(nom, prenom, email);
            System.out.println("✅ Étudiant ajouté avec succès !");
        } catch (IOException e) {
            System.err.println("❌ Erreur: " + e.getMessage());
        }
    }

    private static void listerEtudiants() {
        List<EtudiantBean> etudiants = gestionEtudiant.getListe();
        
        if (etudiants.isEmpty()) {
            System.out.println("\n📭 Aucun étudiant enregistré.");
            return;
        }
        
        System.out.println("\n📋 LISTE DES ÉTUDIANTS");
        System.out.println("══════════════════════");
        System.out.printf("%-5s %-15s %-15s %-25s %-10s%n", "ID", "Nom", "Prénom", "Email", "Emprunts");
        System.out.println("───── ─────────────── ─────────────── ───────────────────────── ──────────");
        
        for (EtudiantBean e : etudiants) {
            System.out.printf("%-5d %-15s %-15s %-25s %-10d%n",
                e.getId(), e.getNom(), e.getPrenom(), e.getEmail(), e.getEmpruntsEnCours().size());
        }
    }

    private static void rechercherEtudiant() {
        System.out.print("\n🔍 ID de l'étudiant: ");
        int id = lireEntier();
        
        EtudiantBean etu = gestionEtudiant.trouverParId(id);
        if (etu == null) {
            System.out.println("❌ Étudiant non trouvé !");
            return;
        }
        
        System.out.println("\n📋 DÉTAILS DE L'ÉTUDIANT");
        System.out.println("════════════════════════");
        System.out.println("ID: " + etu.getId());
        System.out.println("Nom: " + etu.getNom());
        System.out.println("Prénom: " + etu.getPrenom());
        System.out.println("Email: " + etu.getEmail());
        System.out.println("Emprunts en cours: " + etu.getEmpruntsEnCours().size());
        System.out.println("Pénalisé: " + (gestionPenalite.estPenalise(etu.getId()) ? "Oui" : "Non"));
    }

    private static void modifierEtudiant() {
        System.out.print("\n✏️ ID de l'étudiant à modifier: ");
        int id = lireEntier();
        
        EtudiantBean etu = gestionEtudiant.trouverParId(id);
        if (etu == null) {
            System.out.println("❌ Étudiant non trouvé !");
            return;
        }
        
        System.out.println("Laissez vide pour ne pas modifier");
        System.out.print("Nouveau nom [" + etu.getNom() + "]: ");
        String nom = scanner.nextLine();
        if (!nom.trim().isEmpty()) etu.setNom(nom);
        
        System.out.print("Nouveau prénom [" + etu.getPrenom() + "]: ");
        String prenom = scanner.nextLine();
        if (!prenom.trim().isEmpty()) etu.setPrenom(prenom);
        
        System.out.print("Nouvel email [" + etu.getEmail() + "]: ");
        String email = scanner.nextLine();
        if (!email.trim().isEmpty()) etu.setEmail(email);
        
        try {
            gestionEtudiant.persister();
            System.out.println("✅ Étudiant modifié avec succès !");
        } catch (IOException e) {
            System.err.println("❌ Erreur: " + e.getMessage());
        }
    }

    private static void supprimerEtudiant() {
        System.out.print("\n❌ ID de l'étudiant à supprimer: ");
        int id = lireEntier();
        
        EtudiantBean etu = gestionEtudiant.trouverParId(id);
        if (etu == null) {
            System.out.println("❌ Étudiant non trouvé !");
            return;
        }
        
        if (!etu.getEmpruntsEnCours().isEmpty()) {
            System.out.println("❌ Impossible de supprimer: l'étudiant a des emprunts en cours !");
            return;
        }
        
        System.out.print("Confirmer la suppression de " + etu.getPrenom() + " " + etu.getNom() + " (o/n): ");
        String confirm = scanner.nextLine();
        
        if (confirm.equalsIgnoreCase("o")) {
            gestionEtudiant.getListe().remove(etu);
            try {
                gestionEtudiant.persister();
                System.out.println("✅ Étudiant supprimé !");
            } catch (IOException e) {
                System.err.println("❌ Erreur: " + e.getMessage());
            }
        }
    }

    private static void statistiquesEtudiants() {
        List<EtudiantBean> etudiants = gestionEtudiant.getListe();
        
        System.out.println("\n📊 STATISTIQUES DES ÉTUDIANTS");
        System.out.println("══════════════════════════════");
        System.out.println("Total étudiants: " + etudiants.size());
        
        long avecEmprunts = etudiants.stream()
            .filter(e -> !e.getEmpruntsEnCours().isEmpty())
            .count();
        System.out.println("Avec emprunts en cours: " + avecEmprunts);
        
        long penalises = etudiants.stream()
            .filter(e -> gestionPenalite.estPenalise(e.getId()))
            .count();
        System.out.println("Pénalisés: " + penalises);
    }

    // ==================== MÉTHODES POUR LES LIVRES ====================

    private static void ajouterLivre() {
        System.out.println("\n➕ AJOUTER UN LIVRE");
        System.out.println("══════════════════");
        
        System.out.print("Titre: ");
        String titre = scanner.nextLine();
        System.out.print("Auteur: ");
        String auteur = scanner.nextLine();
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine();
        
        try {
            gestionLivre.ajouterLivre(titre, auteur, isbn);
            System.out.println("✅ Livre ajouté avec succès !");
        } catch (IOException e) {
            System.err.println("❌ Erreur: " + e.getMessage());
        }
    }

    private static void listerLivres() {
        List<LivreBean> livres = gestionLivre.getListe();
        
        if (livres.isEmpty()) {
            System.out.println("\n📭 Aucun livre enregistré.");
            return;
        }
        
        System.out.println("\n📋 LISTE DES LIVRES");
        System.out.println("═══════════════════");
        System.out.printf("%-5s %-30s %-20s %-15s %-10s %-10s%n", 
            "ID", "Titre", "Auteur", "ISBN", "Disponible", "Emprunts");
        System.out.println("───── ────────────────────────────── ──────────────────── ─────────────── ────────── ──────────");
        
        for (LivreBean l : livres) {
            System.out.printf("%-5d %-30s %-20s %-15s %-10s %-10d%n",
                l.getId(), 
                tronquer(l.getTitre(), 30), 
                tronquer(l.getAuteur(), 20), 
                l.getIsbn(),
                l.isDisponible() ? "✅ Oui" : "❌ Non",
                l.getNbEmprunts());
        }
    }

    private static void rechercherLivre() {
        System.out.print("\n🔍 ID du livre: ");
        int id = lireEntier();
        
        LivreBean livre = gestionLivre.trouverParId(id);
        if (livre == null) {
            System.out.println("❌ Livre non trouvé !");
            return;
        }
        
        System.out.println("\n📋 DÉTAILS DU LIVRE");
        System.out.println("═══════════════════");
        System.out.println("ID: " + livre.getId());
        System.out.println("Titre: " + livre.getTitre());
        System.out.println("Auteur: " + livre.getAuteur());
        System.out.println("ISBN: " + livre.getIsbn());
        System.out.println("Disponible: " + (livre.isDisponible() ? "Oui" : "Non"));
        System.out.println("Nombre d'emprunts: " + livre.getNbEmprunts());
    }

    private static void modifierLivre() {
        System.out.print("\n✏️ ID du livre à modifier: ");
        int id = lireEntier();
        
        LivreBean livre = gestionLivre.trouverParId(id);
        if (livre == null) {
            System.out.println("❌ Livre non trouvé !");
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
            System.out.println("✅ Livre modifié avec succès !");
        } catch (IOException e) {
            System.err.println("❌ Erreur: " + e.getMessage());
        }
    }

    private static void supprimerLivre() {
        System.out.print("\n❌ ID du livre à supprimer: ");
        int id = lireEntier();
        
        LivreBean livre = gestionLivre.trouverParId(id);
        if (livre == null) {
            System.out.println("❌ Livre non trouvé !");
            return;
        }
        
        if (!livre.isDisponible()) {
            System.out.println("❌ Impossible de supprimer: le livre est actuellement emprunté !");
            return;
        }
        
        System.out.print("Confirmer la suppression de \"" + livre.getTitre() + "\" (o/n): ");
        String confirm = scanner.nextLine();
        
        if (confirm.equalsIgnoreCase("o")) {
            gestionLivre.getListe().remove(livre);
            try {
                gestionLivre.persister();
                System.out.println("✅ Livre supprimé !");
            } catch (IOException e) {
                System.err.println("❌ Erreur: " + e.getMessage());
            }
        }
    }

    private static void listerLivresDisponibles() {
        List<LivreBean> disponibles = gestionLivre.getListe().stream()
            .filter(LivreBean::isDisponible)
            .collect(Collectors.toList());
        
        if (disponibles.isEmpty()) {
            System.out.println("\n📭 Aucun livre disponible.");
            return;
        }
        
        System.out.println("\n✅ LIVRES DISPONIBLES");
        System.out.println("═════════════════════");
        System.out.printf("%-5s %-30s %-20s %-15s%n", "ID", "Titre", "Auteur", "ISBN");
        System.out.println("───── ────────────────────────────── ──────────────────── ───────────────");
        
        for (LivreBean l : disponibles) {
            System.out.printf("%-5d %-30s %-20s %-15s%n",
                l.getId(), tronquer(l.getTitre(), 30), tronquer(l.getAuteur(), 20), l.getIsbn());
        }
    }

    private static void topLivres() {
        System.out.println("\n🏆 TOP LIVRES LES PLUS EMPRUNTÉS");
        System.out.println("══════════════════════════════════");
        
        gestionLivre.getListe().stream()
            .sorted((l1, l2) -> Integer.compare(l2.getNbEmprunts(), l1.getNbEmprunts()))
            .limit(10)
            .forEach(l -> System.out.printf("%3d. %s (%d emprunts)%n", 
                l.getId(), l.getTitre(), l.getNbEmprunts()));
    }

    // ==================== MÉTHODES POUR LES EMPRUNTS ====================

    private static void nouvelEmprunt() {
        System.out.println("\n📋 NOUVEL EMPRUNT");
        System.out.println("═════════════════");
        
        listerEtudiants();
        System.out.print("\nID de l'étudiant: ");
        int idEtudiant = lireEntier();
        
        listerLivresDisponibles();
        System.out.print("ID du livre: ");
        int idLivre = lireEntier();
        
        System.out.print("Durée de l'emprunt (jours): ");
        int duree = lireEntier();
        
        try {
            boolean ok = gestionEmprunt.emprunter(idEtudiant, idLivre, duree);
            if (ok) {
                System.out.println("✅ Emprunt enregistré avec succès !");
                
                // Notification de bienvenue si c'est le premier emprunt
                EtudiantBean etu = gestionEtudiant.trouverParId(idEtudiant);
                if (etu != null && etu.getEmpruntsEnCours().size() == 1) {
                    gestionNotification.notifierBienvenue(etu);
                }
            } else {
                System.out.println("❌ Échec de l'emprunt (étudiant pénalisé ou livre non disponible)");
            }
        } catch (IOException e) {
            System.err.println("❌ Erreur: " + e.getMessage());
        }
    }

    private static void retourEmprunt() {
        System.out.println("\n↩️ RETOUR D'EMPRUNT");
        System.out.println("═══════════════════");
        
        listerEmpruntsEnCours();
        System.out.print("\nID de l'emprunt à retourner: ");
        int id = lireEntier();
        
        try {
            boolean ok = gestionEmprunt.retourner(id);
            if (ok) {
                System.out.println("✅ Retour effectué avec succès !");
            } else {
                System.out.println("❌ Échec du retour (emprunt non trouvé ou déjà retourné)");
            }
        } catch (IOException e) {
            System.err.println("❌ Erreur: " + e.getMessage());
        }
    }

    private static void prolongerEmprunt() {
        System.out.println("\n⏱️ PROLONGER UN EMPRUNT");
        System.out.println("══════════════════════");
        
        listerEmpruntsEnCours();
        System.out.print("\nID de l'emprunt à prolonger: ");
        int id = lireEntier();
        
        System.out.print("Jours supplémentaires: ");
        int jours = lireEntier();
        
        try {
            boolean ok = gestionEmprunt.prolongerEmprunt(id, jours);
            if (ok) {
                System.out.println("✅ Emprunt prolongé avec succès !");
            } else {
                System.out.println("❌ Échec de la prolongation");
            }
        } catch (IOException e) {
            System.err.println("❌ Erreur: " + e.getMessage());
        }
    }

    private static void listerEmprunts() {
        List<EmpruntBean> emprunts = gestionEmprunt.getListe();
        
        if (emprunts.isEmpty()) {
            System.out.println("\n📭 Aucun emprunt enregistré.");
            return;
        }
        
        System.out.println("\n📋 LISTE DES EMPRUNTS");
        System.out.println("═════════════════════");
        System.out.printf("%-5s %-20s %-25s %-12s %-12s %-12s %-10s%n",
            "ID", "Étudiant", "Livre", "Date emprunt", "Retour prévu", "Retour eff.", "Statut");
        System.out.println("───── ──────────────────── ───────────────────────── ──────────── ──────────── ──────────── ──────────");
        
        for (EmpruntBean e : emprunts) {
            EtudiantBean etu = gestionEtudiant.trouverParId(e.getIdEtudiant());
            LivreBean livre = gestionLivre.trouverParId(e.getIdLivre());
            
            String nomEtudiant = (etu != null) ? etu.getPrenom() + " " + etu.getNom() : "?";
            String titreLivre = (livre != null) ? tronquer(livre.getTitre(), 20) : "?";
            
            String statut;
            if (e.getDateRetourEffectif() != null) {
                statut = "Terminé";
            } else if (e.isEstEnRetard()) {
                statut = "⚠️ Retard";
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
            System.out.println("\n✅ Aucun emprunt en retard !");
            return;
        }
        
        System.out.println("\n⚠️ EMPRUNTS EN RETARD");
        System.out.println("═════════════════════");
        System.out.printf("%-5s %-20s %-25s %-12s %-12s %-10s%n",
            "ID", "Étudiant", "Livre", "Retour prévu", "Jours retard", "Statut");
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
        System.out.print("\n👤 ID de l'étudiant: ");
        int id = lireEntier();
        
        EtudiantBean etu = gestionEtudiant.trouverParId(id);
        if (etu == null) {
            System.out.println("❌ Étudiant non trouvé !");
            return;
        }
        
        List<EmpruntBean> emprunts = gestionEmprunt.getListe().stream()
            .filter(e -> e.getIdEtudiant() == id)
            .collect(Collectors.toList());
        
        if (emprunts.isEmpty()) {
            System.out.println("\n📭 Aucun emprunt pour cet étudiant.");
            return;
        }
        
        System.out.println("\n📋 EMPRUNTS DE " + etu.getPrenom() + " " + etu.getNom());
        System.out.println("═══════════════════════════════════════════");
        
        for (EmpruntBean e : emprunts) {
            LivreBean livre = gestionLivre.trouverParId(e.getIdLivre());
            String titreLivre = (livre != null) ? livre.getTitre() : "?";
            
            String statut;
            if (e.getDateRetourEffectif() != null) {
                statut = "Terminé le " + dateFormat.format(e.getDateRetourEffectif());
            } else if (e.isEstEnRetard()) {
                statut = "⚠️ En retard (" + e.getJoursRetard() + "j)";
            } else {
                statut = "En cours (retour prévu le " + dateFormat.format(e.getDateRetourPrevu()) + ")";
            }
            
            System.out.println("  • " + titreLivre + " - " + statut);
        }
    }

    private static void rechercherEmprunt() {
        System.out.print("\n🔍 ID de l'emprunt: ");
        int id = lireEntier();
        
        EmpruntBean e = gestionEmprunt.trouverParId(id);
        if (e == null) {
            System.out.println("❌ Emprunt non trouvé !");
            return;
        }
        
        EtudiantBean etu = gestionEtudiant.trouverParId(e.getIdEtudiant());
        LivreBean livre = gestionLivre.trouverParId(e.getIdLivre());
        
        System.out.println("\n📋 DÉTAILS DE L'EMPRUNT");
        System.out.println("═══════════════════════");
        System.out.println("ID: " + e.getId());
        System.out.println("Étudiant: " + (etu != null ? etu.getPrenom() + " " + etu.getNom() : "?"));
        System.out.println("Livre: " + (livre != null ? livre.getTitre() : "?"));
        System.out.println("Date d'emprunt: " + dateFormat.format(e.getDateEmprunt()));
        System.out.println("Date de retour prévue: " + dateFormat.format(e.getDateRetourPrevu()));
        
        if (e.getDateRetourEffectif() != null) {
            System.out.println("Date de retour effectif: " + dateFormat.format(e.getDateRetourEffectif()));
            if (e.isEstEnRetard()) {
                System.out.println("⚠️ Retard de " + e.getJoursRetard() + " jours");
            }
        } else {
            System.out.println("Statut: " + (e.isEstEnRetard() ? "⚠️ En retard" : "En cours"));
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
            System.out.println("\n📭 Aucun emprunt en cours.");
            return;
        }
        
        System.out.println("\n📋 EMPRUNTS EN COURS");
        System.out.println("═════════════════════");
        
        for (EmpruntBean e : enCours) {
            EtudiantBean etu = gestionEtudiant.trouverParId(e.getIdEtudiant());
            LivreBean livre = gestionLivre.trouverParId(e.getIdLivre());
            
            String nomEtudiant = (etu != null) ? etu.getPrenom() + " " + etu.getNom() : "?";
            String titreLivre = (livre != null) ? livre.getTitre() : "?";
            String statut = e.isEstEnRetard() ? "⚠️ Retard" : "OK";
            
            System.out.printf("  • [%d] %s - %s (retour: %s) %s%n",
                e.getId(), nomEtudiant, titreLivre, 
                dateFormat.format(e.getDateRetourPrevu()), statut);
        }
    }

    // ==================== MÉTHODES POUR LES PÉNALITÉS ====================

    private static void ajouterSuspension() {
        System.out.println("\n⚠️ AJOUTER UNE SUSPENSION");
        System.out.println("══════════════════════════");
        
        listerEtudiants();
        System.out.print("\nID de l'étudiant: ");
        int id = lireEntier();
        
        EtudiantBean etu = gestionEtudiant.trouverParId(id);
        if (etu == null) {
            System.out.println("❌ Étudiant non trouvé !");
            return;
        }
        
        System.out.print("Durée de la suspension (jours): ");
        int duree = lireEntier();
        
        System.out.print("Raison: ");
        String raison = scanner.nextLine();
        
        try {
            gestionPenalite.ajouterPenalite(id, duree, raison);
            System.out.println("✅ Suspension ajoutée avec succès !");
        } catch (IOException e) {
            System.err.println("❌ Erreur: " + e.getMessage());
        }
    }

    private static void ajouterAmende() {
        System.out.println("\n💰 AJOUTER UNE AMENDE");
        System.out.println("══════════════════════");
        
        listerEtudiants();
        System.out.print("\nID de l'étudiant: ");
        int id = lireEntier();
        
        EtudiantBean etu = gestionEtudiant.trouverParId(id);
        if (etu == null) {
            System.out.println("❌ Étudiant non trouvé !");
            return;
        }
        
        System.out.print("Montant de l'amende (FCFA): ");
        double montant = lireDouble();
        
        System.out.print("Raison: ");
        String raison = scanner.nextLine();
        
        try {
            gestionPenalite.ajouterAmende(id, montant, raison);
            System.out.println("✅ Amende ajoutée avec succès !");
        } catch (IOException e) {
            System.err.println("❌ Erreur: " + e.getMessage());
        }
    }

    private static void listerPenalites() {
        List<PenaliteBean> penalites = gestionPenalite.getListe();
        
        if (penalites.isEmpty()) {
            System.out.println("\n📭 Aucune pénalité enregistrée.");
            return;
        }
        
        System.out.println("\n📋 LISTE DES PÉNALITÉS");
        System.out.println("═══════════════════════");
        System.out.printf("%-5s %-20s %-15s %-12s %-12s %-12s %-10s%n",
            "ID", "Étudiant", "Type", "Début", "Fin", "Montant", "Statut");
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
        System.out.print("\n👤 ID de l'étudiant: ");
        int id = lireEntier();
        
        EtudiantBean etu = gestionEtudiant.trouverParId(id);
        if (etu == null) {
            System.out.println("❌ Étudiant non trouvé !");
            return;
        }
        
        List<PenaliteBean> penalites = gestionPenalite.getHistoriqueEtudiant(id);
        
        if (penalites.isEmpty()) {
            System.out.println("\n✅ Aucune pénalité pour cet étudiant.");
            return;
        }
        
        System.out.println("\n📋 PÉNALITÉS DE " + etu.getPrenom() + " " + etu.getNom());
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
        System.out.println("\n💳 MARQUER UNE AMENDE COMME PAYÉE");
        System.out.println("══════════════════════════════════");
        
        // Afficher seulement les amendes non payées
        List<PenaliteBean> amendes = gestionPenalite.getListe().stream()
            .filter(p -> "AMENDE".equals(p.getType()) && !p.isEstPaiementEffectue())
            .collect(Collectors.toList());
        
        if (amendes.isEmpty()) {
            System.out.println("📭 Aucune amende en attente de paiement.");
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
        
        System.out.print("\nID de l'amende à marquer comme payée: ");
        int id = lireEntier();
        
        try {
            boolean ok = gestionPenalite.marquerPayee(id);
            if (ok) {
                System.out.println("✅ Amende marquée comme payée !");
            } else {
                System.out.println("❌ Amende non trouvée ou déjà payée !");
            }
        } catch (IOException e) {
            System.err.println("❌ Erreur: " + e.getMessage());
        }
    }

    private static void nettoyerPenalites() {
        System.out.println("\n🧹 NETTOYER LES PÉNALITÉS EXPIRÉES");
        System.out.println("═══════════════════════════════════");
        
        try {
            int nb = gestionPenalite.nettoyerPenalitesExpirees();
            System.out.println("✅ " + nb + " pénalité(s) expirée(s) supprimée(s).");
        } catch (IOException e) {
            System.err.println("❌ Erreur: " + e.getMessage());
        }
    }

    private static void statsPenalites() {
        GestionPenalite.PenaliteStats stats = gestionPenalite.getStatistiques();
        
        System.out.println("\n📊 STATISTIQUES DES PÉNALITÉS");
        System.out.println("═══════════════════════════════");
        System.out.println("Total pénalités: " + stats.total);
        System.out.println("Pénalités actives: " + stats.actives);
        System.out.println("  • Suspensions: " + stats.suspendues);
        System.out.println("  • Amendes: " + stats.amendes);
        System.out.println("Amendes payées: " + stats.payees);
        System.out.printf("Total amendes: %,.0f FCFA%n", stats.totalAmendes);
        System.out.printf("Montant perçu: %,.0f FCFA%n", stats.montantRecu);
        System.out.printf("Taux de recouvrement: %.1f%%%n", 
            (stats.totalAmendes > 0) ? (stats.montantRecu * 100 / stats.totalAmendes) : 0);
    }

    // ==================== MÉTHODES POUR LES RÉSERVATIONS ====================

    private static void reserverLivre() {
        System.out.println("\n📌 RÉSERVER UN LIVRE");
        System.out.println("═════════════════════");
        
        listerEtudiants();
        System.out.print("\nID de l'étudiant: ");
        int idEtudiant = lireEntier();
        
        listerLivres();
        System.out.print("ID du livre à réserver: ");
        int idLivre = lireEntier();
        
        try {
            boolean ok = gestionReservation.reserver(idEtudiant, idLivre);
            if (ok) {
                System.out.println("✅ Réservation effectuée avec succès !");
            } else {
                System.out.println("❌ Échec de la réservation (déjà réservé ou limite atteinte)");
            }
        } catch (IOException e) {
            System.err.println("❌ Erreur: " + e.getMessage());
        }
    }

    private static void annulerReservation() {
        System.out.println("\n❌ ANNULER UNE RÉSERVATION");
        System.out.println("═══════════════════════════");
        
        listerReservations();
        System.out.print("\nID de la réservation à annuler: ");
        int id = lireEntier();
        
        try {
            boolean ok = gestionReservation.annulerReservation(id);
            if (ok) {
                System.out.println("✅ Réservation annulée !");
            } else {
                System.out.println("❌ Réservation non trouvée ou déjà expirée !");
            }
        } catch (IOException e) {
            System.err.println("❌ Erreur: " + e.getMessage());
        }
    }

    private static void listerReservations() {
        List<ReservationBean> reservations = gestionReservation.getListe();
        
        if (reservations.isEmpty()) {
            System.out.println("\n📭 Aucune réservation.");
            return;
        }
        
        System.out.println("\n📋 LISTE DES RÉSERVATIONS");
        System.out.println("══════════════════════════");
        System.out.printf("%-5s %-20s %-25s %-12s %-12s %-10s%n",
            "ID", "Étudiant", "Livre", "Réservation", "Expiration", "Statut");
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
        System.out.print("\n👤 ID de l'étudiant: ");
        int id = lireEntier();
        
        EtudiantBean etu = gestionEtudiant.trouverParId(id);
        if (etu == null) {
            System.out.println("❌ Étudiant non trouvé !");
            return;
        }
        
        List<ReservationBean> reservations = gestionReservation.getReservationsEtudiant(id);
        
        if (reservations.isEmpty()) {
            System.out.println("\n📭 Aucune réservation pour cet étudiant.");
            return;
        }
        
        System.out.println("\n📋 RÉSERVATIONS DE " + etu.getPrenom() + " " + etu.getNom());
        System.out.println("═══════════════════════════════════════════");
        
        for (ReservationBean r : reservations) {
            LivreBean livre = gestionLivre.trouverParId(r.getIdLivre());
            System.out.printf("  • %s - Réservé le %s (expire le %s) - %s%n",
                (livre != null ? livre.getTitre() : "?"),
                dateFormat.format(r.getDateReservation()),
                dateFormat.format(r.getDateExpiration()),
                r.getStatut().getLibelle());
        }
    }

    private static void nettoyerReservations() {
        System.out.println("\n🔄 VÉRIFIER LES RÉSERVATIONS EXPIRÉES");
        System.out.println("═══════════════════════════════════════");
        
        try {
            int nb = gestionReservation.nettoyerReservationsExpirees();
            System.out.println("✅ " + nb + " réservation(s) expirée(s) marquée(s).");
        } catch (IOException e) {
            System.err.println("❌ Erreur: " + e.getMessage());
        }
    }

    // ==================== MÉTHODES UTILITAIRES ====================

    private static void sauvegarderTout() {
        try {
            gestionEtudiant.persister();
            gestionLivre.persister();
            gestionEmprunt.persister();
            gestionPenalite.persister();
            gestionReservation.persister();
            System.out.println("✅ Toutes les données ont été sauvegardées !");
        } catch (IOException e) {
            System.err.println("❌ Erreur lors de la sauvegarde: " + e.getMessage());
        }
    }

    private static void afficherEnTete(String titre) {
        System.out.println("\n\n" + "═".repeat(60));
        System.out.println("  " + titre);
        System.out.println("═".repeat(60));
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