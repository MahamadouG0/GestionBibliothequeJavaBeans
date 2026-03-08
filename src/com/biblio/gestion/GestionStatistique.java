package com.biblio.gestion;

import com.biblio.beans.StatistiqueBean;

public class GestionStatistique {

    private GestionEtudiant gestionEtudiant;
    private GestionLivre gestionLivre;
    private GestionEmprunt gestionEmprunt;
    private GestionPenalite gestionPenalite;

    public GestionStatistique(GestionEtudiant ge, GestionLivre gl, GestionEmprunt ge2, GestionPenalite gp) {
        this.gestionEtudiant = ge;
        this.gestionLivre = gl;
        this.gestionEmprunt = ge2;
        this.gestionPenalite = gp;
    }

    public StatistiqueBean calculerStatistiques() {
        StatistiqueBean stats = new StatistiqueBean();
        stats.setTotalEtudiants(gestionEtudiant.getListe().size());
        stats.setTotalLivres(gestionLivre.getListe().size());
        long empruntsEnCours = gestionEmprunt.getListe().stream()
                .filter(e -> e.getDateRetourEffectif() == null)
                .count();
        stats.setTotalEmpruntsEnCours((int) empruntsEnCours);
        long penalitesActives = gestionPenalite.getListe().stream()
                .filter(p -> p.estEnCours())
                .count();
        stats.setTotalPenalitesActives((int) penalitesActives);
        return stats;
    }
}