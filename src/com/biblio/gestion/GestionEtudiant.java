package com.biblio.gestion;

import com.biblio.beans.EtudiantBean;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class GestionEtudiant {
    private List<EtudiantBean> etudiants;
    private String fichier = "data/etudiants.ser";
    private GestionPersistance persistance = new GestionPersistance();

    public GestionEtudiant() {
        Object obj = persistance.charger(fichier);
        if (obj instanceof List) {
            etudiants = (List<EtudiantBean>) obj;
            EtudiantBean.setCompteurFromMaxId(etudiants);
        } else {
            etudiants = new ArrayList<>();
        }
    }

    public void ajouterEtudiant(String nom, String prenom, String email) throws IOException {
        EtudiantBean e = new EtudiantBean(nom, prenom, email);
        etudiants.add(e);
        persister();
    }

    public EtudiantBean trouverParId(int id) {
        for (EtudiantBean e : etudiants) {
            if (e.getId() == id) return e;
        }
        return null;
    }

    public List<EtudiantBean> getListe() {
        return etudiants;
    }

    public void persister() throws IOException {
        persistance.sauvegarder((Serializable) etudiants, fichier);
    }

    // Autres méthodes : modifier, supprimer, etc.
    public boolean supprimerEtudiant(int id) throws IOException {
    EtudiantBean etu = trouverParId(id);
    if (etu != null) {
        // Vérifier qu'il n'a pas d'emprunts en cours
        if (!etu.getEmpruntsEnCours().isEmpty()) {
            return false; // ou lever une exception
        }
        etudiants.remove(etu);
        persister();
        return true;
    }
    return false;
}
}