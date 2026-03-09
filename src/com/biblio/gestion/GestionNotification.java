package com.biblio.gestion;

import com.biblio.beans.EtudiantBean;
import com.biblio.beans.LivreBean;
import com.biblio.beans.EmpruntBean;
import com.biblio.beans.PenaliteBean;
import java.util.List;
import java.util.ArrayList;

public class GestionNotification {
    private GestionEtudiant gestionEtudiant;
    private GestionLivre gestionLivre;
    private List<String> historiqueNotifications;
    
    public enum TypeNotification {
        RETARD_EMPRUNT,
        PENALITE_APPLIQUEE,
        RESERVATION_DISPONIBLE,
        RAPPEL_RETOUR,
        FIN_PENALITE,
        BIENVENUE_ETUDIANT
    }

    public GestionNotification(GestionEtudiant ge, GestionLivre gl) {
        this.gestionEtudiant = ge;
        this.gestionLivre = gl;
        this.historiqueNotifications = new ArrayList<>();
    }

    public void verifierEtEnvoyerRappels(GestionEmprunt gestionEmprunt, GestionPenalite gestionPenalite) {
        // Récupérer les emprunts en retard
        List<EmpruntBean> retards = gestionEmprunt.getEmpruntsEnRetard();
        
        for (EmpruntBean e : retards) {
            notifierRetard(e);
        }
        
        // Vérifier les pénalités qui se terminent bientôt
        for (PenaliteBean p : gestionPenalite.getListe()) {
            if (p.estEnCours()) {
                long joursRestants = p.getJoursRestants();
                if (joursRestants == 1) {
                    EtudiantBean etu = gestionEtudiant.trouverParId(p.getIdEtudiant());
                    if (etu != null) {
                        String message = "Votre pénalité se termine demain. Vous pourrez à nouveau emprunter.";
                        envoyerNotification(etu, TypeNotification.FIN_PENALITE, message);
                    }
                }
            }
        }
        
        System.out.println("🔔 Rappels envoyés : " + retards.size() + " retard(s) notifié(s)");
    }

    public void afficherHistorique() {
        if (historiqueNotifications.isEmpty()) {
            System.out.println("📭 Aucune notification dans l'historique.");
            return;
        }
        
        System.out.println("\n📋 HISTORIQUE DES NOTIFICATIONS");
        System.out.println("════════════════════════════════");
        for (String notif : historiqueNotifications) {
            System.out.println(notif);
        }
    }

    public void notifierRetard(EmpruntBean emprunt) {
        EtudiantBean etu = gestionEtudiant.trouverParId(emprunt.getIdEtudiant());
        LivreBean livre = gestionLivre.trouverParId(emprunt.getIdLivre());
        
        if (etu == null || livre == null) return;
        
        String message = String.format(
            "RAPPEL DE RETARD\n\n" +
            "Bonjour %s %s,\n\n" +
            "Votre emprunt du livre \"%s\" est en retard.\n" +
            "Date de retour prévue: %s\n" +
            "Nombre de jours de retard: %d\n\n" +
            "Veuillez retourner ce livre dès que possible.",
            etu.getPrenom(), etu.getNom(),
            livre.getTitre(),
            emprunt.getDateRetourPrevu(),
            emprunt.getJoursRetard()
        );
        
        envoyerNotification(etu, TypeNotification.RETARD_EMPRUNT, message);
    }

    public void notifierPenalite(PenaliteBean penalite) {
        EtudiantBean etu = gestionEtudiant.trouverParId(penalite.getIdEtudiant());
        if (etu == null) return;
        
        String message = String.format(
            "PÉNALITÉ APPLIQUÉE\n\n" +
            "Bonjour %s %s,\n\n" +
            "Une pénalité vous a été appliquée :\n\n" +
            "Type: %s\n" +
            "Raison: %s\n" +
            "Date de début: %s\n" +
            "Date de fin: %s\n" +
            "%s\n\n" +
            "Pendant cette période, vous ne pourrez pas emprunter de livres.",
            etu.getPrenom(), etu.getNom(),
            penalite.getLibelleType(),
            penalite.getRaison(),
            penalite.getDateDebut(),
            penalite.getDateFin(),
            penalite.getMontant() > 0 ? "Montant: " + penalite.getMontant() + " FCFA" : ""
        );
        
        envoyerNotification(etu, TypeNotification.PENALITE_APPLIQUEE, message);
    }

    public void notifierBienvenue(EtudiantBean etu) {
        String message = String.format(
            "BIENVENUE À LA BIBLIOTHÈQUE\n\n" +
            "Bonjour %s %s,\n\n" +
            "Votre inscription à la bibliothèque universitaire a été validée.\n" +
            "Vous pouvez maintenant emprunter jusqu'à 3 livres.",
            etu.getPrenom(), etu.getNom()
        );
        
        envoyerNotification(etu, TypeNotification.BIENVENUE_ETUDIANT, message);
    }

    private void envoyerNotification(EtudiantBean etu, TypeNotification type, String message) {
        // Simulation d'envoi (console)
        System.out.println("\n" + "=".repeat(50));
        System.out.println("📧 NOTIFICATION POUR: " + etu.getEmail());
        System.out.println("TYPE: " + type);
        System.out.println("-".repeat(50));
        System.out.println(message);
        System.out.println("=".repeat(50) + "\n");
        
        // Sauvegarde dans l'historique
        String historique = String.format("[%s] %s - %s",
            new java.util.Date(),
            etu.getEmail(),
            type
        );
        historiqueNotifications.add(historique);
    }

    public List<String> getHistoriqueNotifications() {
        return historiqueNotifications;
    }
}