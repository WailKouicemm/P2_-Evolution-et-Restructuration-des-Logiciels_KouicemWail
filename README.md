# TP2: Analyse de Couplage et Clustering

Ce projet est un outil d'analyse statique de code Java développé dans le cadre du TP2. Il se concentre sur l'analyse du couplage entre les classes et l'identification de modules fonctionnels via un algorithme de clustering hiérarchique. L'outil intègre deux moteurs d'analyse : **Eclipse JDT** et **Spoon**.

## Fonctionnalités

### 1. Graphe d'Appel
Construction d'un graphe d'appel statique pour identifier les relations entre les méthodes et les classes.
- Support de l'analyse via **JDT** ou **Spoon**.

### 2. Graphe de Couplage Pondéré
Calcul de la métrique de couplage entre chaque paire de classes :
- `Coupling(A, B) = (Appels(A->B) + Appels(B->A)) / Total des appels`
- Génération d'un graphe pondéré représentant ces relations.

### 3. Clustering Hiérarchique
Regroupement des classes en clusters basés sur leur couplage :
- Algorithme ascendant : fusion itérative des clusters les plus fortement couplés.
- Construction d'un dendrogramme.

### 4. Identification de Modules
Identification automatique des modules logiciels :
- Sélection des clusters dont le **couplage interne moyen** dépasse un seuil configurable (`CP`).
- Contrainte : Le nombre de modules ne doit pas dépasser la moitié du nombre total de classes.

## Prérequis

- Java 17 ou supérieur
- Maven 3.6+

## Installation

Cloner le dépôt et compiler le projet avec Maven :

```bash
git clone <url-du-repo>
cd TP2
mvn clean package
```

## Utilisation

### Interface Graphique (GUI)

C'est la méthode recommandée pour visualiser les résultats.

**Lancer via Maven :**
```bash
mvn exec:java -Dexec.mainClass="tp2.gui.StatsGUI"
```

**Lancer via le JAR exécutable :**
```bash
java -jar target/tp2-ast-1.0-SNAPSHOT.jar
```

**Guide d'utilisation :**
1.  Cliquez sur **"Select Project Directory"** pour choisir le dossier du code source à analyser.
2.  Choisissez la méthode d'analyse : **JDT** ou **Spoon**.
3.  Cliquez sur **"Analyze"**.
4.  Allez dans l'onglet **"Coupling & Clustering"**.
5.  Le graphe de couplage s'affiche.
6.  Entrez une valeur pour le seuil **CP** (ex: `0.1` ou `0.3`) et cliquez sur **"Identify Modules"**.
7.  Les modules identifiés s'affichent en bas.

### Ligne de Commande (CLI)

Pour une analyse rapide sans interface graphique (utilise JDT par défaut) :

```bash
java -jar target/tp2-ast-1.0-SNAPSHOT.jar <chemin-du-projet>
```
*Note : Si aucun argument n'est fourni, l'interface graphique se lance.*

## Structure du Projet

-   `src/main/java/tp2/` :
    -   `graph/` : Structures de graphes (`CallGraph`, `Cluster`) et analyseurs (`CouplingAnalyzer`, `ClusteringAnalyzer`).
    -   `spoon/` : Implémentation spécifique à Spoon (`SpoonParser`, `SpoonCouplingAnalyzer`).
    -   `gui/` : Interface graphique (`StatsGUI`, `CouplingPanel`).
    -   `Parser.java` : Point d'entrée principal.

## Auteurs

-   [Kouicem Wail]
