package com.biblio.beans;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

public class PenaliteBean implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int compteur = 0;
    private int id;
    private int idEtudiant;
    private int idEmprunt;
    private Date dateDebut;
    private Date dateFin;
    private String raison;
    private String type;
    private double montant;
    private boolean estPaiementEffectue;
    private String commentaire;

    public PenaliteBean() {}

    public PenaliteBean(int idEtudiant, int idEmprunt, int dureeJours, String raison) {
        synchronized (PenaliteBean.class) {
            this.id = ++compteur;
        }
        this.idEtudiant = idEtudiant;
        this.idEmprunt = idEmprunt;
        this.dateDebut = new Date();
        this.dateFin = new Date(dateDebut.getTime() + dureeJours * 24L * 3600 * 1000);
        this.raison = raison;
        this.type = "SUSPENSION";
        this.estPaiementEffectue = false;
        this.montant = 0;
    }

    public PenaliteBean(int idEtudiant, int idEmprunt, double montant, String raison) {
        synchronized (PenaliteBean.class) {
            this.id = ++compteur;
        }
        this.idEtudiant = idEtudiant;
        this.idEmprunt = idEmprunt;
        this.dateDebut = new Date();
        this.dateFin = new Date(dateDebut.getTime() + 30L * 24 * 3600 * 1000);
        this.raison = raison;
        this.type = "AMENDE";
        this.montant = montant;
        this.estPaiementEffectue = false;
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdEtudiant() { return idEtudiant; }
    public void setIdEtudiant(int idEtudiant) { this.idEtudiant = idEtudiant; }
    public int getIdEmprunt() { return idEmprunt; }
    public void setIdEmprunt(int idEmprunt) { this.idEmprunt = idEmprunt; }
    public Date getDateDebut() { return dateDebut; }
    public void setDateDebut(Date dateDebut) { this.dateDebut = dateDebut; }
    public Date getDateFin() { return dateFin; }
    public void setDateFin(Date dateFin) { this.dateFin = dateFin; }
    public String getRaison() { return raison; }
    public void setRaison(String raison) { this.raison = raison; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }
    public boolean isEstPaiementEffectue() { return estPaiementEffectue; }
    public void setEstPaiementEffectue(boolean estPaiementEffectue) { this.estPaiementEffectue = estPaiementEffectue; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }

    public boolean estEnCours() {
        Date now = new Date();
        if ("AMENDE".equals(type)) return !estPaiementEffectue && now.before(dateFin);
        else return now.after(dateDebut) && now.before(dateFin);
    }

    public long getJoursRestants() {
        if (!estEnCours()) return 0;
        return (dateFin.getTime() - new Date().getTime()) / (1000 * 60 * 60 * 24);
    }

    public String getLibelleType() {
        if ("SUSPENSION".equals(type)) return "Suspension";
        if ("AMENDE".equals(type)) return "Amende";
        if ("SUSPENSION_AVEC_AMENDE".equals(type)) return "Suspension + Amende";
        return type;
    }

    public String getStatut() {
        if ("AMENDE".equals(type)) {
            if (estPaiementEffectue) return "Payée";
            if (new Date().after(dateFin)) return "Expirée";
            return "En attente";
        } else {
            if (estEnCours()) return "Active";
            if (new Date().after(dateFin)) return "Terminée";
            return "À venir";
        }
    }

    public static void setCompteurFromMaxId(List<PenaliteBean> list) {
        int max = 0;
        for (PenaliteBean p : list) if (p.getId() > max) max = p.getId();
        compteur = max;
    }

    @Override
    public String toString() {
        return String.format("Pénalité{id=%d, étudiant=%d, type=%s, statut=%s}",
            id, idEtudiant, getLibelleType(), getStatut());
    }
}