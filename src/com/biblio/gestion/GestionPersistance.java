package com.biblio.gestion;

import java.io.*;

public class GestionPersistance {

    public boolean sauvegarder(Serializable objet, String fichier) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fichier))) {
            oos.writeObject(objet);
            return true;
        } catch (IOException e) {
            System.err.println("Erreur sauvegarde : " + e.getMessage());
            return false;
        }
    }

    public Object charger(String fichier) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fichier))) {
            return ois.readObject();
        } catch (FileNotFoundException e) {
            // Fichier pas encore créé, c'est normal
            return null;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erreur chargement : " + e.getMessage());
            return null;
        }
    }
}