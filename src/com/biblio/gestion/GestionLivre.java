package com.biblio.gestion;

import com.biblio.beans.LivreBean;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class GestionLivre {
    private List<LivreBean> livres;
    private String fichier = "data/livres.ser";
    private GestionPersistance persistance = new GestionPersistance();

    public GestionLivre() {
        Object obj = persistance.charger(fichier);
        if (obj instanceof List) {
            livres = (List<LivreBean>) obj;
            LivreBean.setCompteurFromMaxId(livres);
        } else {
            livres = new ArrayList<>();
        }
    }

    public void ajouterLivre(String titre, String auteur, String isbn) throws IOException {
    ajouterLivre(titre, auteur, isbn, 1);
            persister();
}

    public LivreBean trouverParId(int id) {
        for (LivreBean l : livres) {
            if (l.getId() == id) return l;
        }
        return null;
    }

    public List<LivreBean> getListe() {
        return livres;
    }

    public void persister() throws IOException {
        persistance.sauvegarder((Serializable) livres, fichier);
    }
    public void ajouterLivre(String titre, String auteur, String isbn, int exemplaires) throws IOException {
    LivreBean l = new LivreBean(titre, auteur, isbn, exemplaires);
    livres.add(l);
    persister();
}
    public boolean supprimerLivre(int id) throws IOException {
    LivreBean livre = trouverParId(id);
    if (livre != null) {
        livres.remove(livre);
        persister();
        return true;
    }
    return false;
}
}