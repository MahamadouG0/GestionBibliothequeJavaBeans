package com.biblio.beans;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

public class EmpruntBean implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int compteur = 0;
    private int id;
    private int idEtudiant;
    private int idLivre;
    private Date dateEmprunt;
    private Date dateRetourPrevu;
    private Date dateRetourEffectif;

    public EmpruntBean() {}

    public EmpruntBean(int idEtudiant, int idLivre, int dureeJours) {
        synchronized (EmpruntBean.class) {
            this.id = ++compteur;
        }
        this.idEtudiant = idEtudiant;
        this.idLivre = idLivre;
        this.dateEmprunt = new Date();
        this.dateRetourPrevu = new Date(dateEmprunt.getTime() + dureeJours * 24L * 3600 * 1000);
        this.dateRetourEffectif = null;
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdEtudiant() { return idEtudiant; }
    public void setIdEtudiant(int idEtudiant) { this.idEtudiant = idEtudiant; }
    public int getIdLivre() { return idLivre; }
    public void setIdLivre(int idLivre) { this.idLivre = idLivre; }
    public Date getDateEmprunt() { return dateEmprunt; }
    public void setDateEmprunt(Date dateEmprunt) { this.dateEmprunt = dateEmprunt; }
    public Date getDateRetourPrevu() { return dateRetourPrevu; }
    public void setDateRetourPrevu(Date dateRetourPrevu) { this.dateRetourPrevu = dateRetourPrevu; }
    public Date getDateRetourEffectif() { return dateRetourEffectif; }
    public void setDateRetourEffectif(Date dateRetourEffectif) { this.dateRetourEffectif = dateRetourEffectif; }

    public boolean isEstEnRetard() {
        if (dateRetourEffectif == null) return new Date().after(dateRetourPrevu);
        else return dateRetourEffectif.after(dateRetourPrevu);
    }

    public long getJoursRetard() {
        Date ref = (dateRetourEffectif != null) ? dateRetourEffectif : new Date();
        if (ref.after(dateRetourPrevu)) {
            return (ref.getTime() - dateRetourPrevu.getTime()) / (1000 * 60 * 60 * 24);
        }
        return 0;
    }

    public long calculerJoursRetard() { return getJoursRetard(); }

    public static void setCompteurFromMaxId(List<EmpruntBean> list) {
        int max = 0;
        for (EmpruntBean e : list) if (e.getId() > max) max = e.getId();
        compteur = max;
    }

    @Override
    public String toString() {
        return "Emprunt{id=" + id + ", etu=" + idEtudiant + ", livre=" + idLivre + "}";
    }
}