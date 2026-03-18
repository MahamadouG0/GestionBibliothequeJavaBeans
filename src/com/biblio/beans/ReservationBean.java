package com.biblio.beans;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

public class ReservationBean implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int compteur = 0;
    private int id;
    private int idEtudiant;
    private int idLivre;
    private Date dateReservation;
    private Date dateExpiration;
    private boolean estActive;
    private boolean estNotifie;
    
    public enum StatutReservation {
        EN_ATTENTE("En attente"),
        DISPONIBLE("Livre disponible"),
        EXPIREE("Expirée"),
        ANNULEE("Annulée"),
        TRANSFORMEE("Transformée en emprunt");
        
        private String libelle;
        StatutReservation(String libelle) { this.libelle = libelle; }
        public String getLibelle() { return libelle; }
    }

    public ReservationBean() {}

    public ReservationBean(int idEtudiant, int idLivre) {
        synchronized (ReservationBean.class) {
            this.id = ++compteur;
        }
        this.idEtudiant = idEtudiant;
        this.idLivre = idLivre;
        this.dateReservation = new Date();
        this.dateExpiration = new Date(dateReservation.getTime() + 48 * 3600 * 1000); // 48h
        this.estActive = true;
        this.estNotifie = false;
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdEtudiant() { return idEtudiant; }
    public void setIdEtudiant(int idEtudiant) { this.idEtudiant = idEtudiant; }

    public int getIdLivre() { return idLivre; }
    public void setIdLivre(int idLivre) { this.idLivre = idLivre; }

    public Date getDateReservation() { return dateReservation; }
    public void setDateReservation(Date dateReservation) { this.dateReservation = dateReservation; }

    public Date getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(Date dateExpiration) { this.dateExpiration = dateExpiration; }

    public boolean isEstActive() { return estActive; }
    public void setEstActive(boolean estActive) { this.estActive = estActive; }

    public boolean isEstNotifie() { return estNotifie; }
    public void setEstNotifie(boolean estNotifie) { this.estNotifie = estNotifie; }

    public StatutReservation getStatut() {
        if (!estActive) return StatutReservation.ANNULEE;
        if (new Date().after(dateExpiration)) return StatutReservation.EXPIREE;
        return StatutReservation.EN_ATTENTE;
    }

    public boolean estExpiree() {
        return new Date().after(dateExpiration);
    }

    public static void setCompteurFromMaxId(List<ReservationBean> list) {
        int max = 0;
        for (ReservationBean r : list) {
            if (r.getId() > max) max = r.getId();
        }
        compteur = max;
    }

    @Override
    public String toString() {
        return String.format("Réservation{id=%d, étudiant=%d, livre=%d, statut=%s}",
            id, idEtudiant, idLivre, getStatut().getLibelle());
    }
}