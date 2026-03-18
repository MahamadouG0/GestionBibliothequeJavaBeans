package com.biblio.beans;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class EtudiantBean implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int compteur = 0;
    private int id;
    private String matricule;
    private String nom;
    private String prenom;
    private String email;
    private List<Integer> empruntsEnCours;

    public EtudiantBean() {
        this.empruntsEnCours = new ArrayList<>();
    }

    public EtudiantBean(String matricule, String nom, String prenom, String email) {
        this();
        synchronized (EtudiantBean.class) {
            this.id = ++compteur;
        }
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public List<Integer> getEmpruntsEnCours() { return empruntsEnCours; }
    public void setEmpruntsEnCours(List<Integer> empruntsEnCours) { this.empruntsEnCours = empruntsEnCours; }

    public static void setCompteurFromMaxId(List<EtudiantBean> list) {
        int max = 0;
        for (EtudiantBean e : list) if (e.getId() > max) max = e.getId();
        compteur = max;
    }

    @Override
    public String toString() {
        return "Etudiant{id=" + id + ", matricule=" + matricule + ", nom=" + nom + ", prenom=" + prenom + ", email=" + email + "}";
    }
}