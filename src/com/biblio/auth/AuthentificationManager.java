package com.biblio.auth;

import java.io.Serializable;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Date;

public class AuthentificationManager implements Serializable {
    private static final long serialVersionUID = 1L;
    private Map<String, Utilisateur> utilisateurs;
    private Utilisateur utilisateurConnecte;
    
    public enum Role {
        ADMIN("Administrateur"),
        BIBLIOTHECAIRE("Bibliothécaire"),
        ETUDIANT("Étudiant");
        
        private String libelle;
        Role(String libelle) { this.libelle = libelle; }
        public String getLibelle() { return libelle; }
    }

    public AuthentificationManager() {
        this.utilisateurs = new HashMap<>();
        // Créer un admin par défaut
        creerUtilisateurParDefaut();
    }

    private void creerUtilisateurParDefaut() {
        try {
            String motDePasseHash = hashMotDePasse("admin123");
            Utilisateur admin = new Utilisateur("admin", motDePasseHash, Role.ADMIN, "Administrateur", "Système");
            utilisateurs.put("admin", admin);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
    }

    public boolean connexion(String identifiant, String motDePasse) {
        try {
            Utilisateur user = utilisateurs.get(identifiant);
            if (user != null && user.verifierMotDePasse(motDePasse)) {
                utilisateurConnecte = user;
                user.setDerniereConnexion(new java.util.Date());
                return true;
            }
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void deconnexion() {
        utilisateurConnecte = null;
    }

    public boolean estConnecte() {
        return utilisateurConnecte != null;
    }

    public boolean aRole(Role role) {
        return utilisateurConnecte != null && utilisateurConnecte.getRole() == role;
    }

    public String hashMotDePasse(String motDePasse) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(motDePasse.getBytes());
        return Base64.getEncoder().encodeToString(hash);
    }

    // Classe interne Utilisateur
    public static class Utilisateur implements Serializable {
        private String identifiant;
        private String motDePasseHash;
        private Role role;
        private String nom;
        private String prenom;
        private String email;
        private Date dateCreation;
        private Date derniereConnexion;
        private boolean actif;

        public Utilisateur(String identifiant, String motDePasseHash, Role role, String nom, String prenom) {
            this.identifiant = identifiant;
            this.motDePasseHash = motDePasseHash;
            this.role = role;
            this.nom = nom;
            this.prenom = prenom;
            this.dateCreation = new Date();
            this.actif = true;
        }

        public boolean verifierMotDePasse(String motDePasse) throws NoSuchAlgorithmException {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String hash = Base64.getEncoder().encodeToString(digest.digest(motDePasse.getBytes()));
            return this.motDePasseHash.equals(hash);
        }

        // Getters et Setters
        public String getIdentifiant() { return identifiant; }
        public Role getRole() { return role; }
        public String getNomComplet() { return prenom + " " + nom; }
        public Date getDerniereConnexion() { return derniereConnexion; }
        public void setDerniereConnexion(Date derniereConnexion) { this.derniereConnexion = derniereConnexion; }
    }
}