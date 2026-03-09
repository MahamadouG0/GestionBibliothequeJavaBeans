package com.biblio.gestion;

import com.biblio.beans.*;
import java.util.List;

public class GestionStatistique {
    private GestionEtudiant gestionEtudiant;
    private GestionLivre gestionLivre;
    private GestionEmprunt gestionEmprunt;
    private GestionPenalite gestionPenalite;

    public GestionStatistique(GestionEtudiant ge, GestionLivre gl, 
                              GestionEmprunt ge2, GestionPenalite gp) {
        this.gestionEtudiant = ge;
        this.gestionLivre = gl;
        this.gestionEmprunt = ge2;
        this.gestionPenalite = gp;
    }

    public StatistiqueBean calculerStatistiques() {
        StatistiqueBean stats = new StatistiqueBean();
        
        // Statistiques de base
        stats.setTotalEtudiants(gestionEtudiant.getListe().size());
        stats.setTotalLivres(gestionLivre.getListe().size());
        
        // Emprunts en cours
        long empruntsEnCours = gestionEmprunt.getListe().stream()
            .filter(e -> e.getDateRetourEffectif() == null)
            .count();
        stats.setTotalEmpruntsEnCours((int) empruntsEnCours);
        
        // Pénalités actives
        long penalitesActives = gestionPenalite.getListe().stream()
            .filter(PenaliteBean::estEnCours)
            .count();
        stats.setTotalPenalitesActives((int) penalitesActives);
        
        // Livres disponibles
        long livresDisponibles = gestionLivre.getListe().stream()
            .filter(LivreBean::isDisponible)
            .count();
        stats.setLivresDisponibles((int) livresDisponibles);
        
        // Emprunts en retard
        long empruntsEnRetard = gestionEmprunt.getEmpruntsEnRetard().size();
        stats.setEmpruntsEnRetard((int) empruntsEnRetard);
        
        return stats;
    }
}