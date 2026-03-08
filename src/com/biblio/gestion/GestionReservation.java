package com.biblio.gestion;

import com.biblio.beans.ReservationBean;
import com.biblio.beans.EtudiantBean;
import com.biblio.beans.LivreBean;
import java.io.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class GestionReservation {
    private List<ReservationBean> reservations;
    private String fichier = "data/reservations.ser";
    private GestionPersistance persistance = new GestionPersistance();
    private GestionEtudiant gestionEtudiant;
    private GestionLivre gestionLivre;

    public GestionReservation(GestionEtudiant ge, GestionLivre gl) {
        this.gestionEtudiant = ge;
        this.gestionLivre = gl;
        Object obj = persistance.charger(fichier);
        if (obj instanceof List) {
            reservations = (List<ReservationBean>) obj;
            ReservationBean.setCompteurFromMaxId(reservations);
        } else {
            reservations = new ArrayList<>();
        }
    }

    // Réserver un livre
    public boolean reserver(int idEtudiant, int idLivre) throws IOException {
        EtudiantBean etu = gestionEtudiant.trouverParId(idEtudiant);
        LivreBean livre = gestionLivre.trouverParId(idLivre);
        
        if (etu == null || livre == null) return false;
        
        // Vérifier si l'étudiant a déjà une réservation active pour ce livre
        boolean existeDeja = reservations.stream()
            .anyMatch(r -> r.getIdEtudiant() == idEtudiant 
                        && r.getIdLivre() == idLivre 
                        && r.isEstActive() 
                        && !r.estExpiree());
        
        if (existeDeja) return false;
        
        // Vérifier le nombre maximum de réservations (3 max)
        long reservationsActives = reservations.stream()
            .filter(r -> r.getIdEtudiant() == idEtudiant)
            .filter(ReservationBean::isEstActive)
            .filter(r -> !r.estExpiree())
            .count();
        
        if (reservationsActives >= 3) return false;
        
        ReservationBean reservation = new ReservationBean(idEtudiant, idLivre);
        reservations.add(reservation);
        persister();
        
        return true;
    }

    // Annuler une réservation
    public boolean annulerReservation(int idReservation) throws IOException {
        ReservationBean r = trouverParId(idReservation);
        if (r != null && r.isEstActive()) {
            r.setEstActive(false);
            persister();
            return true;
        }
        return false;
    }

    // Marquer comme disponible et notifier
    public List<ReservationBean> getReservationsEnAttente(int idLivre) {
        Date now = new Date();
        return reservations.stream()
            .filter(r -> r.getIdLivre() == idLivre)
            .filter(ReservationBean::isEstActive)
            .filter(r -> !r.estExpiree())
            .sorted((r1, r2) -> r1.getDateReservation().compareTo(r2.getDateReservation()))
            .collect(Collectors.toList());
    }

    // Notifier le premier réservant
    public ReservationBean notifierProchainReservant(int idLivre) {
        List<ReservationBean> attente = getReservationsEnAttente(idLivre);
        if (!attente.isEmpty()) {
            ReservationBean premier = attente.get(0);
            premier.setEstNotifie(true);
            return premier;
        }
        return null;
    }

    // Nettoyer les réservations expirées
    public int nettoyerReservationsExpirees() throws IOException {
        Date now = new Date();
        List<ReservationBean> expirees = reservations.stream()
            .filter(ReservationBean::isEstActive)
            .filter(r -> r.estExpiree())
            .collect(Collectors.toList());
        
        for (ReservationBean r : expirees) {
            r.setEstActive(false);
        }
        
        if (!expirees.isEmpty()) {
            persister();
        }
        return expirees.size();
    }

    // Transformer une réservation en emprunt
    public boolean reserverVersEmprunt(int idReservation, int dureeJours) throws IOException {
        ReservationBean r = trouverParId(idReservation);
        if (r == null || !r.isEstActive() || r.estExpiree()) return false;
        
        // La réservation est consommée
        r.setEstActive(false);
        persister();
        
        return true;
    }

    // Obtenir les réservations d'un étudiant
    public List<ReservationBean> getReservationsEtudiant(int idEtudiant) {
        return reservations.stream()
            .filter(r -> r.getIdEtudiant() == idEtudiant)
            .sorted((r1, r2) -> r2.getDateReservation().compareTo(r1.getDateReservation()))
            .collect(Collectors.toList());
    }

    public ReservationBean trouverParId(int id) {
        return reservations.stream()
            .filter(r -> r.getId() == id)
            .findFirst()
            .orElse(null);
    }

    public List<ReservationBean> getListe() {
        return reservations;
    }

    public void persister() throws IOException {
        persistance.sauvegarder((Serializable) reservations, fichier);
    }

    // Statistiques des réservations
    public ReservationStats getStatistiques() {
        Date now = new Date();
        long actives = reservations.stream()
            .filter(ReservationBean::isEstActive)
            .filter(r -> !r.estExpiree())
            .count();
        
        long expirees = reservations.stream()
            .filter(r -> r.estExpiree())
            .count();
        
        long notifiees = reservations.stream()
            .filter(ReservationBean::isEstNotifie)
            .count();

        return new ReservationStats(reservations.size(), actives, expirees, notifiees);
    }

    public static class ReservationStats {
        public final int total;
        public final long actives;
        public final long expirees;
        public final long notifiees;

        public ReservationStats(int total, long actives, long expirees, long notifiees) {
            this.total = total;
            this.actives = actives;
            this.expirees = expirees;
            this.notifiees = notifiees;
        }
    }
}