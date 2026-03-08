/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package bibliothequejavabeans;

import com.biblio.gestion.GestionEmprunt;
import com.biblio.gestion.GestionEtudiant;
import com.biblio.gestion.GestionLivre;
import com.biblio.gestion.GestionPenalite;
import com.biblio.gestion.GestionRecommendation;
import com.biblio.gestion.GestionStatistique;
import com.biblio.gui.BibliothequeGUI;
import java.io.IOException;
import java.util.Scanner;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 *
 * @author Mahamadou
 */
public class BibliothequeJavaBeans {

    /**
     * @param args the command line arguments
     */
//    public static void main(String[] args) {
//        // TODO code application logic here
//    }
    
     public static void main(String[] args) {
         
         
         
         
                 SwingUtilities.invokeLater(() -> {
            try {
                // Configuration supplémentaire pour un look plus moderne
                JFrame.setDefaultLookAndFeelDecorated(true);
                JDialog.setDefaultLookAndFeelDecorated(true);
                
                new BibliothequeGUI().setVisible(true);
//                BibliothequeGUI bgui = new BibliothequeGUI();
//                bgui.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
                 
         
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
                System.out.println("\n=== BIBLIOTHEQUE ===");
                System.out.println("1. Ajouter un etudiant");
                System.out.println("2. Ajouter un livre");
                System.out.println("3. Lister les etudiants");
                System.out.println("4. Lister les livres");
                System.out.println("5. Emprunter un livre");
                System.out.println("6. Retourner un livre");
                System.out.println("7. Voir les penalites");
                System.out.println("8. Geneerer recommandation pour un etudiant");
                System.out.println("9. Afficher statistiques");
                System.out.println("0. Quitter");
                System.out.print("Choix : ");
                choix = scanner.nextInt();
                scanner.nextLine(); // consommer retour

                switch (choix) {
                    case 1:
                        System.out.print("Nom : ");
                        String nom = scanner.nextLine();
                        System.out.print("Prenom : ");
                        String prenom = scanner.nextLine();
                        System.out.print("Email : ");
                        String email = scanner.nextLine();
                        gestionEtudiant.ajouterEtudiant(nom, prenom, email);
                        System.out.println("Etudiant ajoute.");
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
                        System.out.print("ID etudiant : ");
                        int idEtu = scanner.nextInt();
                        System.out.print("ID livre : ");
                        int idLivre = scanner.nextInt();
                        System.out.print("Duree d'emprunt (jours) : ");
                        int duree = scanner.nextInt();
                        boolean ok = gestionEmprunt.emprunter(idEtu, idLivre, duree);
                        if (ok) System.out.println("Emprunt reussi.");
                        else System.out.println("Echec de l'emprunt.");
                        break;
                    case 6:
                        System.out.print("ID emprunt : ");
                        int idEmp = scanner.nextInt();
                        boolean retour = gestionEmprunt.retourner(idEmp);
                        if (retour) System.out.println("Retour effectue.");
                        else System.out.println("Emprunt introuvable.");
                        break;
                    case 7:
                        gestionPenalite.getListe().forEach(System.out::println);
                        break;
                    case 8:
                        System.out.print("ID etudiant : ");
                        int idEtuRec = scanner.nextInt();
                        gestionRecommendation.genererRecommandation(idEtuRec);
                        System.out.println("Recommandation generee.");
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
