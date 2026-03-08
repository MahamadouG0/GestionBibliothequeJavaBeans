package com.biblio.main;

import com.biblio.gestion.*;
import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try {
            // Initialisation des gestionnaires
            GestionEtudiant gestionEtudiant = new GestionEtudiant();
            GestionLivre gestionLivre = new GestionLivre();
            GestionPenalite gestionPenalite = new GestionPenalite();
            GestionEmprunt gestionEmprunt = new GestionEmprunt(gestionEtudiant, gestionLivre, gestionPenalite);
            GestionRecommendation gestionRecommendation = new GestionRecommendation(gestionEmprunt, gestionLivre);
            GestionStatistique gestionStatistique = new GestionStatistique(gestionEtudiant, gestionLivre, gestionEmprunt, gestionPenalite);

            Scanner scanner = new Scanner(System.in);
            int choix;

            do {
                System.out.println("\n=== BIBLIOTHÈQUE ===");
                System.out.println("1. Ajouter un étudiant");
                System.out.println("2. Ajouter un livre");
                System.out.println("3. Lister les étudiants");
                System.out.println("4. Lister les livres");
                System.out.println("5. Emprunter un livre");
                System.out.println("6. Retourner un livre");
                System.out.println("7. Voir les pénalités");
                System.out.println("8. Générer recommandation pour un étudiant");
                System.out.println("9. Afficher statistiques");
                System.out.println("0. Quitter");
                System.out.print("Choix : ");
                choix = scanner.nextInt();
                scanner.nextLine(); // consommer retour

                switch (choix) {
                    case 1:
                        System.out.print("Nom : ");
                        String nom = scanner.nextLine();
                        System.out.print("Prénom : ");
                        String prenom = scanner.nextLine();
                        System.out.print("Email : ");
                        String email = scanner.nextLine();
                        gestionEtudiant.ajouterEtudiant(nom, prenom, email);
                        System.out.println("Étudiant ajouté.");
                        break;
                    case 2:
                        System.out.print("Titre : ");
                        String titre = scanner.nextLine();
                        System.out.print("Auteur : ");
                        String auteur = scanner.nextLine();
                        System.out.print("ISBN : ");
                        String isbn = scanner.nextLine();
                        gestionLivre.ajouterLivre(titre, auteur, isbn);
                        System.out.println("Livre ajouté.");
                        break;
                    case 3:
                        gestionEtudiant.getListe().forEach(System.out::println);
                        break;
                    case 4:
                        gestionLivre.getListe().forEach(System.out::println);
                        break;
                    case 5:
                        System.out.print("ID étudiant : ");
                        int idEtu = scanner.nextInt();
                        System.out.print("ID livre : ");
                        int idLivre = scanner.nextInt();
                        System.out.print("Durée d'emprunt (jours) : ");
                        int duree = scanner.nextInt();
                        boolean ok = gestionEmprunt.emprunter(idEtu, idLivre, duree);
                        if (ok) System.out.println("Emprunt réussi.");
                        else System.out.println("Échec de l'emprunt.");
                        break;
                    case 6:
                        System.out.print("ID emprunt : ");
                        int idEmp = scanner.nextInt();
                        boolean retour = gestionEmprunt.retourner(idEmp);
                        if (retour) System.out.println("Retour effectué.");
                        else System.out.println("Emprunt introuvable.");
                        break;
                    case 7:
                        gestionPenalite.getListe().forEach(System.out::println);
                        break;
                    case 8:
                        System.out.print("ID étudiant : ");
                        int idEtuRec = scanner.nextInt();
                        gestionRecommendation.genererRecommandation(idEtuRec);
                        System.out.println("Recommandation générée.");
                        break;
                    case 9:
                        System.out.println(gestionStatistique.calculerStatistiques());
                        break;
                    case 0:
                        System.out.println("Au revoir !");
                        break;
                    default:
                        System.out.println("Choix invalide.");
                }
            } while (choix != 0);

        } catch (IOException e) {
            System.err.println("Erreur I/O : " + e.getMessage());
        }
    }
}