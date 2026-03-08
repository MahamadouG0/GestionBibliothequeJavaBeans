package com.biblio.config;

import java.awt.Color;
import java.io.*;
import java.util.Properties;

public class Configuration {
    private static final String FICHIER_CONFIG = "bibliotheque.properties";
    private Properties proprietes;
    
    public Configuration() {
        proprietes = new Properties();
        chargerConfiguration();
    }
    
    private void chargerConfiguration() {
        try (InputStream input = new FileInputStream(FICHIER_CONFIG)) {
            proprietes.load(input);
        } catch (FileNotFoundException e) {
            creerConfigurationParDefaut();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void creerConfigurationParDefaut() {
        proprietes.setProperty("bibliotheque.nom", "Bibliothèque Universitaire");
        proprietes.setProperty("bibliotheque.adresse", "Campus Universitaire");
        proprietes.setProperty("bibliotheque.telephone", "+221 33 123 45 67");
        proprietes.setProperty("email.contact", "contact@bibliotheque.edu");
        
        proprietes.setProperty("duree.emprunt.max", "21");
        proprietes.setProperty("nb.emprunts.max", "3");
        proprietes.setProperty("duree.reservation.heures", "48");
        
        proprietes.setProperty("penalite.amende.journaliere", "500");
        proprietes.setProperty("penalite.suspension.jours.retard.1_3", "0");
        proprietes.setProperty("penalite.suspension.jours.retard.4_7", "7");
        proprietes.setProperty("penalite.suspension.jours.retard.8_15", "15");
        proprietes.setProperty("penalite.suspension.jours.retard.15_plus", "30");
        
        proprietes.setProperty("theme.couleur.principale", "41,128,185");
        proprietes.setProperty("theme.couleur.secondaire", "52,73,94");
        proprietes.setProperty("theme.police", "Segoe UI");
        proprietes.setProperty("theme.taille.police", "12");
        
        sauvegarderConfiguration();
    }
    
    public void sauvegarderConfiguration() {
        try (OutputStream output = new FileOutputStream(FICHIER_CONFIG)) {
            proprietes.store(output, "Configuration de la bibliothèque");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public String getString(String cle, String defaut) {
        return proprietes.getProperty(cle, defaut);
    }
    
    public int getInt(String cle, int defaut) {
        try {
            return Integer.parseInt(proprietes.getProperty(cle, String.valueOf(defaut)));
        } catch (NumberFormatException e) {
            return defaut;
        }
    }
    
    public Color getColor(String cle, Color defaut) {
        try {
            String[] rgb = proprietes.getProperty(cle, "").split(",");
            if (rgb.length == 3) {
                return new Color(
                    Integer.parseInt(rgb[0]),
                    Integer.parseInt(rgb[1]),
                    Integer.parseInt(rgb[2])
                );
            }
        } catch (Exception e) {
            // Ignoré
        }
        return defaut;
    }
}