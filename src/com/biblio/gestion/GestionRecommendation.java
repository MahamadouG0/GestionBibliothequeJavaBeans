package com.biblio.gestion;

import com.biblio.beans.RecommendationBean;
import com.biblio.beans.EmpruntBean;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class GestionRecommendation {
    private List<RecommendationBean> recommandations;
    private String fichier = "data/recommandations.ser";
    private GestionPersistance persistance = new GestionPersistance();
    private GestionEmprunt gestionEmprunt;
    private GestionLivre gestionLivre;

    public GestionRecommendation(GestionEmprunt ge, GestionLivre gl) {
        this.gestionEmprunt = ge;
        this.gestionLivre = gl;
        Object obj = persistance.charger(fichier);
        if (obj instanceof List) {
            recommandations = (List<RecommendationBean>) obj;
            RecommendationBean.setCompteurFromMaxId(recommandations);
        } else {
            recommandations = new ArrayList<>();
        }
    }

    public void genererRecommandation(int idEtudiant) throws IOException {
        // Récupérer les livres les plus empruntés (par exemple top 5)
        Map<Integer, Long> freq = gestionEmprunt.getListe().stream()
                .collect(Collectors.groupingBy(EmpruntBean::getIdLivre, Collectors.counting()));
        List<Integer> topLivres = freq.entrySet().stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        RecommendationBean rec = new RecommendationBean(idEtudiant, topLivres);
        recommandations.add(rec);
        persister();
    }

    public List<RecommendationBean> getRecommandationsPourEtudiant(int idEtudiant) {
        return recommandations.stream()
                .filter(r -> r.getIdEtudiant() == idEtudiant)
                .collect(Collectors.toList());
    }

    public void persister() throws IOException {
        persistance.sauvegarder((Serializable) recommandations, fichier);
    }
    
    public List<RecommendationBean> getListe() {
    return recommandations;
}

public RecommendationBean trouverParId(int id) {
    for (RecommendationBean r : recommandations) {
        if (r.getId() == id) return r;
    }
    return null;
}
}