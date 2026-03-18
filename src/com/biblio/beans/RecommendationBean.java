package com.biblio.beans;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

public class RecommendationBean implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int compteur = 0;
    private int id;
    private int idEtudiant;
    private List<Integer> livresRecommandes; // ids des livres
    private Date dateGeneration;

    public RecommendationBean() {}

    public RecommendationBean(int idEtudiant, List<Integer> livresRecommandes) {
        synchronized (RecommendationBean.class) {
            this.id = ++compteur;
        }
        this.idEtudiant = idEtudiant;
        this.livresRecommandes = livresRecommandes;
        this.dateGeneration = new Date();
    }

    // Getters/Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdEtudiant() { return idEtudiant; }
    public void setIdEtudiant(int idEtudiant) { this.idEtudiant = idEtudiant; }

    public List<Integer> getLivresRecommandes() { return livresRecommandes; }
    public void setLivresRecommandes(List<Integer> livresRecommandes) { this.livresRecommandes = livresRecommandes; }

    public Date getDateGeneration() { return dateGeneration; }
    public void setDateGeneration(Date dateGeneration) { this.dateGeneration = dateGeneration; }

    public static void setCompteurFromMaxId(List<RecommendationBean> list) {
        int max = 0;
        for (RecommendationBean r : list) {
            if (r.getId() > max) max = r.getId();
        }
        compteur = max;
    }

    @Override
    public String toString() {
        return "Recommendation{id=" + id + ", etu=" + idEtudiant + ", nbLivres=" + livresRecommandes.size() + "}";
    }
}