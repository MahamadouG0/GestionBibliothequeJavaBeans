package com.biblio.beans;

import java.io.Serializable;

public class StatistiqueBean implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int totalEtudiants;
    private int totalLivres;
    private int totalEmpruntsEnCours;
    private int totalPenalitesActives;
    private int livresDisponibles;
    private int empruntsEnRetard;

    public StatistiqueBean() {}

    public int getTotalEtudiants() { return totalEtudiants; }
    public void setTotalEtudiants(int totalEtudiants) { this.totalEtudiants = totalEtudiants; }
    public int getTotalLivres() { return totalLivres; }
    public void setTotalLivres(int totalLivres) { this.totalLivres = totalLivres; }
    public int getTotalEmpruntsEnCours() { return totalEmpruntsEnCours; }
    public void setTotalEmpruntsEnCours(int totalEmpruntsEnCours) { this.totalEmpruntsEnCours = totalEmpruntsEnCours; }
    public int getTotalPenalitesActives() { return totalPenalitesActives; }
    public void setTotalPenalitesActives(int totalPenalitesActives) { this.totalPenalitesActives = totalPenalitesActives; }
    public int getLivresDisponibles() { return livresDisponibles; }
    public void setLivresDisponibles(int livresDisponibles) { this.livresDisponibles = livresDisponibles; }
    public int getEmpruntsEnRetard() { return empruntsEnRetard; }
    public void setEmpruntsEnRetard(int empruntsEnRetard) { this.empruntsEnRetard = empruntsEnRetard; }

    @Override
    public String toString() {
        return String.format("Statistiques{étudiants=%d, livres=%d, emprunts=%d, pénalités=%d, disponibles=%d, retards=%d}",
            totalEtudiants, totalLivres, totalEmpruntsEnCours, totalPenalitesActives, livresDisponibles, empruntsEnRetard);
    }
}