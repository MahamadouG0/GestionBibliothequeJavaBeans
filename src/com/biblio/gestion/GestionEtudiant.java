package com.biblio.gestion;

import com.biblio.beans.EtudiantBean;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class GestionEtudiant {
    private List<EtudiantBean> etudiants;
    private String fichier = "data/etudiants.ser";
    private GestionPersistance persistance = new GestionPersistance();

//    public GestionEtudiant() {
//        Object obj = persistance.charger(fichier);
//        if (obj instanceof List) {
//            etudiants = (List<EtudiantBean>) obj;
//            EtudiantBean.setCompteurFromMaxId(etudiants);
//        } else {
//            etudiants = new ArrayList<>();
//        }
//    }
    
    // Dans GestionEtudiant.java - ajoutez cette méthode
private void migrerAnciensEtudiants() {
    boolean modification = false;
    for (EtudiantBean e : etudiants) {
        if (e.getMatricule() == null || e.getMatricule().trim().isEmpty()) {
            // Générer un matricule basé sur l'ID
            String matricule = "ETU" + String.format("%05d", e.getId());
            e.setMatricule(matricule);
            modification = true;
            System.out.println("Migration: Étudiant ID " + e.getId() + " reçoit matricule " + matricule);
        }
    }
    
    if (modification) {
        try {
            persister();
            System.out.println("Migration des anciens étudiants terminée.");
        } catch (IOException ex) {
            System.err.println("Erreur lors de la migration: " + ex.getMessage());
        }
    }
}

// Modifiez le constructeur pour appeler la migration
public GestionEtudiant() {
    Object obj = persistance.charger(fichier);
    if (obj instanceof List) {
        etudiants = (List<EtudiantBean>) obj;
        EtudiantBean.setCompteurFromMaxId(etudiants);
        migrerAnciensEtudiants(); // AJOUTEZ CETTE LIGNE
    } else {
        etudiants = new ArrayList<>();
    }
}

    public boolean matriculeExiste(String matricule) {
        return etudiants.stream()
            .anyMatch(e -> e.getMatricule().equalsIgnoreCase(matricule));
    }

    public boolean ajouterEtudiant(String matricule, String nom, String prenom, String email) throws IOException {
        if (matriculeExiste(matricule)) {
            return false;
        }
        EtudiantBean e = new EtudiantBean(matricule, nom, prenom, email);
        etudiants.add(e);
        persister();
        return true;
    }

    public EtudiantBean trouverParId(int id) {
        for (EtudiantBean e : etudiants) {
            if (e.getId() == id) return e;
        }
        return null;
    }

    public EtudiantBean trouverParMatricule(String matricule) {
        return etudiants.stream()
            .filter(e -> e.getMatricule().equalsIgnoreCase(matricule))
            .findFirst()
            .orElse(null);
    }

    public List<EtudiantBean> getListe() {
        return etudiants;
    }

    public void persister() throws IOException {
        persistance.sauvegarder((Serializable) etudiants, fichier);
    }
}