package com.biblio.gestion;

import com.biblio.beans.EmpruntBean;
import com.biblio.beans.EtudiantBean;
import com.biblio.beans.LivreBean;
import com.biblio.beans.PenaliteBean;
import java.io.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class GestionEmprunt {
    private List<EmpruntBean> emprunts;
    private String fichier = "data/emprunts.ser";
    private GestionPersistance persistance = new GestionPersistance();
    private GestionEtudiant gestionEtudiant;
    private GestionLivre gestionLivre;
    private GestionPenalite gestionPenalite;

    public GestionEmprunt(GestionEtudiant ge, GestionLivre gl, GestionPenalite gp) {
        this.gestionEtudiant = ge;
        this.gestionLivre = gl;
        this.gestionPenalite = gp;
        Object obj = persistance.charger(fichier);
        if (obj instanceof List) {
            emprunts = (List<EmpruntBean>) obj;
            EmpruntBean.setCompteurFromMaxId(emprunts);
        } else {
            emprunts = new ArrayList<>();
        }
    }

//    public boolean emprunter(int idEtudiant, int idLivre, int dureeJours) throws IOException {
//        EtudiantBean etu = gestionEtudiant.trouverParId(idEtudiant);
//        LivreBean livre = gestionLivre.trouverParId(idLivre);
//        
//        if (etu == null || livre == null) {
//            return false;
//        }
//        
//        if (!livre.isDisponible()) {
//            return false;
//        }
//        
//
//if (gestionPenalite.estPenalise(idEtudiant)) {
//    List<PenaliteBean> penalites = gestionPenalite.getPenalitesActives(idEtudiant);
//    String types = penalites.stream()
//        .map(p -> p.getLibelleType())
//        .collect(Collectors.joining(", "));
//    System.out.println("Étudiant pénalisé : " + types);
//    return false;
//}
//        
//        long empruntsEnCours = getEmpruntsEnCoursEtudiant(idEtudiant).count();
//        if (empruntsEnCours >= 3) {
//            return false;
//        }
//
//        EmpruntBean e = new EmpruntBean(idEtudiant, idLivre, dureeJours);
//        emprunts.add(e);
//        
//        livre.setDisponible(false);
//        etu.getEmpruntsEnCours().add(e.getId());
//        
//        persister();
//        gestionLivre.persister();
//        gestionEtudiant.persister();
//        
//        return true;
//    }
public boolean emprunter(int idEtudiant, int idLivre, int dureeJours) throws IOException {
    EtudiantBean etu = gestionEtudiant.trouverParId(idEtudiant);
    LivreBean livre = gestionLivre.trouverParId(idLivre);
    
    if (etu == null || livre == null) {
        System.out.println("Etudiant ou livre inexistant.");
        return false;
    }
    
    // Vérifier si l'étudiant a déjà emprunté ce même livre
    boolean dejaEmprunte = false;
    for (int idEmprunt : etu.getEmpruntsEnCours()) {
        EmpruntBean empruntExistant = trouverParId(idEmprunt);
        if (empruntExistant != null && empruntExistant.getIdLivre() == idLivre) {
            dejaEmprunte = true;
            break;
        }
    }
    
    if (dejaEmprunte) {
        System.out.println("L'etudiant a deja emprunte ce livre !");
        return false;
    }
    
    // Vérifier la disponibilité des exemplaires
    if (!livre.isDisponible()) {
        System.out.println("Aucun exemplaire disponible de ce livre.");
        return false;
    }
    
    // Vérifier les pénalités
    if (gestionPenalite.estPenalise(idEtudiant)) {
        List<PenaliteBean> penalites = gestionPenalite.getPenalitesActives(idEtudiant);
        String types = penalites.stream()
            .map(p -> p.getLibelleType())
            .collect(Collectors.joining(", "));
        System.out.println("Etudiant penalise : " + types);
        return false;
    }
    
    // Vérifier le nombre maximum d'emprunts (3 maximum)
    long empruntsEnCours = getEmpruntsEnCoursEtudiant(idEtudiant).count();
    if (empruntsEnCours >= 3) {
        System.out.println("L'etudiant a deja 3 emprunts en cours maximum.");
        return false;
    }

    // Créer l'emprunt
    EmpruntBean e = new EmpruntBean(idEtudiant, idLivre, dureeJours);
    emprunts.add(e);
    
    // Mettre à jour les états
    livre.emprunterExemplaire();
    etu.getEmpruntsEnCours().add(e.getId());
    
    // Sauvegarder
    persister();
    gestionLivre.persister();
    gestionEtudiant.persister();
    
    return true;
}
//    public boolean retourner(int idEmprunt) throws IOException {
//        EmpruntBean e = trouverParId(idEmprunt);
//        if (e == null || e.getDateRetourEffectif() != null) {
//            return false;
//        }
//
//        e.setDateRetourEffectif(new Date());
//        
//        LivreBean livre = gestionLivre.trouverParId(e.getIdLivre());
//        if (livre != null) {
//            livre.setDisponible(true);
//        }
//
//        EtudiantBean etu = gestionEtudiant.trouverParId(e.getIdEtudiant());
//        if (etu != null) {
//            etu.getEmpruntsEnCours().remove((Integer) idEmprunt);
//        }
//
//        if (e.isEstEnRetard()) {
//            PenaliteBean penalite = gestionPenalite.appliquerPenaliteRetard(e, etu);
//            if (penalite != null) {
//                gestionPenalite.persister();
//            }
//        }
//
//        persister();
//        gestionLivre.persister();
//        gestionEtudiant.persister();
//        gestionPenalite.persister();
//
//        return true;
//    }
public boolean retourner(int idEmprunt) throws IOException {
    EmpruntBean e = trouverParId(idEmprunt);
    if (e == null || e.getDateRetourEffectif() != null) {
        return false;
    }

    e.setDateRetourEffectif(new Date());
    
    // Rendre l'exemplaire disponible
    LivreBean livre = gestionLivre.trouverParId(e.getIdLivre());
    if (livre != null) {
        livre.retournerExemplaire();
    }

    // Retirer de la liste de l'étudiant
    EtudiantBean etu = gestionEtudiant.trouverParId(e.getIdEtudiant());
    if (etu != null) {
        etu.getEmpruntsEnCours().remove((Integer) idEmprunt);
    }

    // Vérifier le retard et appliquer pénalité si nécessaire
    if (e.isEstEnRetard()) {
        PenaliteBean penalite = gestionPenalite.appliquerPenaliteRetard(e, etu);
        if (penalite != null) {
            gestionPenalite.persister();
        }
    }

    // Sauvegarder tout
    persister();
    gestionLivre.persister();
    gestionEtudiant.persister();
    gestionPenalite.persister();

    return true;
}
    public boolean prolongerEmprunt(int idEmprunt, int joursSupplementaires) throws IOException {
        EmpruntBean e = trouverParId(idEmprunt);
        if (e == null || e.getDateRetourEffectif() != null) {
            return false;
        }
        
        Date nouvelleDate = new Date(e.getDateRetourPrevu().getTime() + 
            joursSupplementaires * 24L * 3600 * 1000);
        e.setDateRetourPrevu(nouvelleDate);
        
        persister();
        return true;
    }

    public List<EmpruntBean> getEmpruntsEnRetard() {
        Date now = new Date();
        return emprunts.stream()
            .filter(e -> e.getDateRetourEffectif() == null)
            .filter(e -> e.getDateRetourPrevu().before(now))
            .collect(Collectors.toList());
    }

    public EmpruntBean trouverParId(int id) {
        return emprunts.stream()
            .filter(e -> e.getId() == id)
            .findFirst()
            .orElse(null);
    }

    private java.util.stream.Stream<EmpruntBean> getEmpruntsEnCoursEtudiant(int idEtudiant) {
        return emprunts.stream()
            .filter(e -> e.getIdEtudiant() == idEtudiant)
            .filter(e -> e.getDateRetourEffectif() == null);
    }

    public List<EmpruntBean> getListe() {
        return emprunts;
    }

    public void persister() throws IOException {
        persistance.sauvegarder((Serializable) emprunts, fichier);
    }
}