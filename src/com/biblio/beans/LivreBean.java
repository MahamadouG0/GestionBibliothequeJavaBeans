package com.biblio.beans;

import java.io.Serializable;
import java.util.List;

public class LivreBean implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int compteur = 0;
    private int id;
    private String titre;
    private String auteur;
    private String isbn;
    private int exemplairesTotal;
    private int exemplairesDisponibles;
    private int nbEmprunts;

    public LivreBean() {
        this.exemplairesTotal = 1;
        this.exemplairesDisponibles = 1;
        this.nbEmprunts = 0;
    }

    public LivreBean(String titre, String auteur, String isbn) {
        this(titre, auteur, isbn, 1);
    }

    public LivreBean(String titre, String auteur, String isbn, int exemplaires) {
        this();
        synchronized (LivreBean.class) {
            this.id = ++compteur;
        }
        this.titre = titre;
        this.auteur = auteur;
        this.isbn = isbn;
        this.exemplairesTotal = exemplaires;
        this.exemplairesDisponibles = exemplaires;
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getAuteur() { return auteur; }
    public void setAuteur(String auteur) { this.auteur = auteur; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public int getExemplairesTotal() { return exemplairesTotal; }
    public void setExemplairesTotal(int exemplairesTotal) { this.exemplairesTotal = exemplairesTotal; }
    public int getExemplairesDisponibles() { return exemplairesDisponibles; }
    public void setExemplairesDisponibles(int exemplairesDisponibles) { this.exemplairesDisponibles = exemplairesDisponibles; }
    public boolean isDisponible() { return exemplairesDisponibles > 0; }
    public int getNbEmprunts() { return nbEmprunts; }
    public void setNbEmprunts(int nbEmprunts) { this.nbEmprunts = nbEmprunts; }
    public void incrementerNbEmprunts() { this.nbEmprunts++; }

    public boolean emprunterExemplaire() {
        if (exemplairesDisponibles > 0) {
            exemplairesDisponibles--;
            nbEmprunts++;
            return true;
        }
        return false;
    }

    public boolean retournerExemplaire() {
        if (exemplairesDisponibles < exemplairesTotal) {
            exemplairesDisponibles++;
            return true;
        }
        return false;
    }

    public static void setCompteurFromMaxId(List<LivreBean> list) {
        int max = 0;
        for (LivreBean l : list) if (l.getId() > max) max = l.getId();
        compteur = max;
    }

    @Override
    public String toString() {
        return String.format("Livre{id=%d, titre=%s, auteur=%s, dispo=%d/%d, emprunts=%d}",
            id, titre, auteur, exemplairesDisponibles, exemplairesTotal, nbEmprunts);
    }
}