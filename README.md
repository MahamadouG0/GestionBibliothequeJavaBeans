# 📚 BibliothèqueJavaBeans - Phase 2

**Projet de Gestion de Bibliothèque Universitaire**

Ce projet, représentant la **Phase 2** du travail pratique, a été réalisé dans le cadre du module **IF911 : Programmation Orientée Composants** (Année 2025-2026). Il s'agit d'une application Java complète permettant la gestion administrative d'une bibliothèque universitaire.

## 👤 Auteur

*   **Mahamadou GARBA ZAKOU**

## 🚀 Fonctionnalités

L'application offre deux modes d'utilisation : une interface graphique riche (Swing) et une interface console complète.

### Interface Graphique (GUI)
*   **Tableau de bord moderne** : Visualisation en temps réel des statistiques (emprunts, retards, livres disponibles) avec graphiques.
*   **Gestion des Étudiants** : Inscription, modification, suppression, historique.
*   **Gestion du Catalogue** : Ajout de livres, suivi des exemplaires, état de disponibilité.
*   **Système d'Emprunts** : Prêt de livres, retours, prolongation, détection automatique des retards.
*   **Pénalités & Amendes** : Gestion des suspensions et des amendes financières pour les retards.
*   **Réservations** : Système de file d'attente pour les livres indisponibles.
*   **Rapports** : Génération de statistiques et d'historiques.

### Mode Console
*   Menu textuel complet offrant les mêmes fonctionnalités de gestion pour une utilisation rapide ou sur serveur sans interface graphique.

## 🛠️ Architecture Technique

Le projet respecte les principes de la programmation orientée composants et l'architecture en couches :

*   **Langage** : Java (JDK 8+)
*   **Interface** : Java Swing (Custom Look & Feel)
*   **Build System** : Apache Ant
*   **Persistance** : Sérialisation Java (stockage des données dans des fichiers `.ser`).
*   **Structure** :
    *   `com.biblio.beans` : Objets métiers (POJO/JavaBeans).
    *   `com.biblio.gestion` : Logique métier et gestionnaires de données.
    *   `com.biblio.gui` : Interface utilisateur graphique.
    *   `com.biblio.console` : Interface utilisateur console.
    *   `com.biblio.auth` : Gestion de l'authentification.

# PHASE 2 : Implémentation en JavaBeans (Architecture Composant Classique)
## 📁 STRUCTURE COMPLÈTE DU PROJET `JAVA BEANS`
```
BibliothequeJavaBeans/
├── src/
│   ├── com/biblio/beans/
│   │   ├── EtudiantBean.java
│   │   ├── LivreBean.java
│   │   ├── EmpruntBean.java
│   │   ├── PenaliteBean.java
│   │   ├── RecommendationBean.java
│   │   └── StatistiqueBean.java
│   ├── com/biblio/gestion/
│   │   ├── GestionEtudiant.java
│   │   ├── GestionLivre.java
│   │   ├── GestionEmprunt.java
│   │   ├── GestionPenalite.java
│   │   ├── GestionPersistance.java
│   │   └── BibliothequeManager.java (pour coordonner)
│   └── com/biblio/main/
│       └── Main.java
├── lib/ (pour les JARs)
└── data/ (pour les fichiers .ser)
```

## 📦 Installation et Exécution

### Prérequis
*   Java Development Kit (JDK) installé.
*   Apache Ant (ou via un IDE comme NetBeans/IntelliJ).

### Compilation et Lancement

Ce projet est structuré pour être ouvert directement dans **NetBeans IDE**.

**Via la ligne de commande (Ant) :**

1.  Compiler le projet :
    ```bash
    ant compile
    ```
2.  Lancer l'interface graphique :
    ```bash
    ant run
    ```
    *(Ou exécuter la classe `com.biblio.gui.BibliothequeGUI`)*

3.  Lancer le mode console :
    Exécuter la classe `com.biblio.console.BibliothequeConsole`.

## 🔐 Accès 

L'application dispose d'un module d'authentification.
*   L'utilisateur par défaut est configuré en tant qu'administrateur.

---

## 🖼️ Aperçus de l'Interface Graphique

Voici quelques captures d'écran de l'application.


### Tableau de Bord Principal
![Tableau de Bord Principal](screenshots/TableauDeBord.png)

### Gestion des Livres
![Gestion des Livres](screenshots/GestionLivres.png)

### Gestion des Étudiants
![Gestion des Étudiants](screenshots/GestionEtudiants.png)

### Gestion penalité
![Gestion penalité](screenshots/GestionPenalites.png)


### Recommandations
![Recommandations](screenshots/Recommandations.png)


### Details De Recommandation 
![Details De Recommandation](screenshots/DetailsDeRecommandation.png)

### Statistiques
![Statistiques](screenshots/StatistiquesDeLaBibliotheque.png)

---
