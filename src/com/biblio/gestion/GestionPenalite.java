package com.biblio.gestion;

import com.biblio.beans.PenaliteBean;
import com.biblio.beans.EmpruntBean;
import com.biblio.beans.EtudiantBean;
import java.io.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class GestionPenalite {
    private List<PenaliteBean> penalites;
    private String fichier = "data/penalites.ser";
    private GestionPersistance persistance = new GestionPersistance();
    private static final double MONTANT_AMENDE_PAR_JOUR = 500;

    public GestionPenalite() {
        Object obj = persistance.charger(fichier);
        if (obj instanceof List) {
            penalites = (List<PenaliteBean>) obj;
            PenaliteBean.setCompteurFromMaxId(penalites);
        } else {
            penalites = new ArrayList<>();
        }
    }

    public PenaliteBean appliquerPenaliteRetard(EmpruntBean emprunt, EtudiantBean etudiant) {
        if (emprunt == null || etudiant == null) return null;
        
        Date now = new Date();
        long retardMs = now.getTime() - emprunt.getDateRetourPrevu().getTime();
        int joursRetard = (int) (retardMs / (1000 * 60 * 60 * 24));
        
        if (joursRetard <= 0) return null;
        
        PenaliteBean penalite = null;
        String raison;
        
        if (joursRetard <= 3) {
            return null;
        } else if (joursRetard <= 7) {
            raison = String.format("Retard de %d jours", joursRetard);
            penalite = new PenaliteBean(etudiant.getId(), emprunt.getId(), 7, raison);
        } else if (joursRetard <= 15) {
            raison = String.format("Retard important de %d jours", joursRetard);
            penalite = new PenaliteBean(etudiant.getId(), emprunt.getId(), 15, raison);
            penalite.setType("SUSPENSION_AVEC_AMENDE");
            penalite.setMontant(joursRetard * MONTANT_AMENDE_PAR_JOUR / 2);
        } else {
            raison = String.format("Retard critique de %d jours", joursRetard);
            penalite = new PenaliteBean(etudiant.getId(), emprunt.getId(), 30, raison);
            penalite.setType("SUSPENSION_AVEC_AMENDE");
            penalite.setMontant(joursRetard * MONTANT_AMENDE_PAR_JOUR);
        }
        
        if (penalite != null) {
            penalites.add(penalite);
        }
        return penalite;
    }

    public void ajouterPenalite(int idEtudiant, int dureeJours, String raison) throws IOException {
        PenaliteBean p = new PenaliteBean(idEtudiant, -1, dureeJours, raison);
        penalites.add(p);
        persister();
    }

    public void ajouterAmende(int idEtudiant, double montant, String raison) throws IOException {
        PenaliteBean p = new PenaliteBean(idEtudiant, -1, montant, raison);
        p.setType("AMENDE");
        penalites.add(p);
        persister();
    }

    public boolean estPenalise(int idEtudiant) {
        Date now = new Date();
        return penalites.stream()
            .filter(p -> p.getIdEtudiant() == idEtudiant)
            .anyMatch(p -> {
                if ("AMENDE".equals(p.getType())) {
                    return !p.isEstPaiementEffectue() && now.before(p.getDateFin());
                } else {
                    return now.after(p.getDateDebut()) && now.before(p.getDateFin());
                }
            });
    }

    public List<PenaliteBean> getPenalitesActives(int idEtudiant) {
        Date now = new Date();
        return penalites.stream()
            .filter(p -> p.getIdEtudiant() == idEtudiant)
            .filter(p -> {
                if ("AMENDE".equals(p.getType())) {
                    return !p.isEstPaiementEffectue() && now.before(p.getDateFin());
                } else {
                    return now.after(p.getDateDebut()) && now.before(p.getDateFin());
                }
            })
            .collect(Collectors.toList());
    }

    public List<PenaliteBean> getHistoriqueEtudiant(int idEtudiant) {
        return penalites.stream()
            .filter(p -> p.getIdEtudiant() == idEtudiant)
            .sorted((p1, p2) -> p2.getDateDebut().compareTo(p1.getDateDebut()))
            .collect(Collectors.toList());
    }

    public boolean marquerPayee(int idPenalite) throws IOException {
        PenaliteBean p = trouverParId(idPenalite);
        if (p != null && "AMENDE".equals(p.getType())) {
            p.setEstPaiementEffectue(true);
            persister();
            return true;
        }
        return false;
    }

    public int nettoyerPenalitesExpirees() throws IOException {
        Date now = new Date();
        List<PenaliteBean> aSupprimer = penalites.stream()
            .filter(p -> {
                if ("AMENDE".equals(p.getType())) {
                    return p.isEstPaiementEffectue() || now.after(p.getDateFin());
                } else {
                    return now.after(p.getDateFin());
                }
            })
            .collect(Collectors.toList());
        
        penalites.removeAll(aSupprimer);
        if (!aSupprimer.isEmpty()) {
            persister();
        }
        return aSupprimer.size();
    }

    public PenaliteStats getStatistiques() {
        return new PenaliteStats(penalites);
    }

    public PenaliteBean trouverParId(int id) {
        return penalites.stream()
            .filter(p -> p.getId() == id)
            .findFirst()
            .orElse(null);
    }

    public List<PenaliteBean> getListe() {
        return penalites;
    }

    public void persister() throws IOException {
        persistance.sauvegarder((Serializable) penalites, fichier);
    }

    public static class PenaliteStats {
        public final int total;
        public final long actives;
        public final long suspendues;
        public final long amendes;
        public final long payees;
        public final double totalAmendes;
        public final double montantRecu;

        public PenaliteStats(List<PenaliteBean> penalites) {
            this.total = penalites.size();
            Date now = new Date();
            
            this.actives = penalites.stream()
                .filter(p -> {
                    if ("AMENDE".equals(p.getType())) {
                        return !p.isEstPaiementEffectue() && now.before(p.getDateFin());
                    } else {
                        return now.after(p.getDateDebut()) && now.before(p.getDateFin());
                    }
                }).count();
            
            this.suspendues = penalites.stream()
                .filter(p -> !"AMENDE".equals(p.getType()))
                .count();
            
            this.amendes = penalites.stream()
                .filter(p -> "AMENDE".equals(p.getType()))
                .count();
            
            this.payees = penalites.stream()
                .filter(p -> "AMENDE".equals(p.getType()) && p.isEstPaiementEffectue())
                .count();
            
            this.totalAmendes = penalites.stream()
                .filter(p -> "AMENDE".equals(p.getType()))
                .mapToDouble(PenaliteBean::getMontant)
                .sum();
            
            this.montantRecu = penalites.stream()
                .filter(p -> "AMENDE".equals(p.getType()) && p.isEstPaiementEffectue())
                .mapToDouble(PenaliteBean::getMontant)
                .sum();
        }
    }
}