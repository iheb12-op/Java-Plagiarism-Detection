# Plagiarism Detection System

Application Java (Swing) de **détection de plagiat** entre deux textes, basée sur deux algorithmes programmés **à la main** :

1. **Distance d'édition (Levenshtein)** — programmation dynamique ;
2. **Rabin-Karp** — hachage glissant (*rolling hash*) pour trouver les passages identiques ;
3. **KMP** (bonus) — recherche de motif sans retour en arrière, comparée à Rabin-Karp.

> Projet universitaire — **Sujet 3 : Détection de plagiat** — Cours *Algorithmique avancée* — Année 2026–2027.

## Fonctionnalités

- Deux zones de texte : **texte original** et **texte suspect** (saisie, copier-coller ou chargement d'un fichier `.txt`).
- **Distance d'édition** et **pourcentage de similarité** (formule : `(1 − distance / max(n, m)) × 100`).
- **Rabin-Karp** : liste des passages communs avec leurs **positions**, et **surlignage en jaune** dans les deux textes.
- Part du texte suspect couverte par des passages copiés (« couverture »).
- **Temps d'exécution** de chaque algorithme (mesuré avec `System.nanoTime()`).
- Verdict simple : *Plagiat probable* / *Similarité suspecte* / *Peu de similarité*.
- Bouton **Effacer / Réinitialiser**.
- Programme de **benchmark** reproductible (export CSV) et script de **graphiques**.
- **Corpus de plagiats volontaires** (`tests/corpus/`) avec vérité terrain, et programme d'**évaluation** du taux de détection / faux positifs.
- **Bonus KMP** : implémentation, tests et comparaison avec Rabin-Karp (cas courant et pire cas).

## Technologies

- Java 11 ou plus (développé et testé avec OpenJDK 21), Swing (inclus dans le JDK) ;
- Aucune bibliothèque externe pour les algorithmes ni pour l'interface ;
- Python 3 + `matplotlib` **uniquement** pour tracer les graphiques (facultatif).

## Prérequis

- **JDK** (pas seulement le JRE) version 11 ou supérieure : vérifier avec `javac -version` ;
- Visual Studio Code avec l'extension **Extension Pack for Java** (facultatif mais conseillé) ;
- Python 3 et `pip install matplotlib` (facultatif, pour les graphiques).

## Installation

1. Décompresser l'archive `PlagiarismDetector.zip`.
2. Ouvrir le dossier `PlagiarismDetector` dans VS Code (*Fichier → Ouvrir le dossier*).

## Compilation

Dans le terminal de VS Code, à la racine du projet :

```bash
# Linux / macOS
mkdir -p out
javac -encoding UTF-8 -d out src/*.java
```

```bat
:: Windows (cmd ou PowerShell)
mkdir out
javac -encoding UTF-8 -d out src\*.java
```

## Exécution

```bash
java -cp out Main                 # lance l'application graphique
java -cp out TestAlgorithmes      # lance les 26 tests automatiques
java -cp out Benchmark            # temps selon la taille -> results/performance.csv
java -cp out EvaluationCorpus     # taux de détection sur le corpus -> results/detection_*.csv
java -cp out BenchmarkMotif       # KMP contre Rabin-Karp -> results/recherche_motif.csv
python3 scripts/plot_results.py   # trace les graphiques dans results/
python3 scripts/generer_corpus.py # (re)génère tests/corpus/ (déjà fourni)
```

> Il faut lancer les commandes **depuis la racine du projet** (le benchmark écrit dans `results/` et l'interface ouvre `tests/` par défaut).

## Structure du projet

```
PlagiarismDetector/
├── src/
│   ├── Main.java            Point d'entrée (ouvre la fenêtre)
│   ├── PlagiarismGUI.java   Interface graphique Swing (affichage uniquement)
│   ├── EditDistance.java    Algorithme 1 : distance de Levenshtein
│   ├── RabinKarp.java       Algorithme 2 : Rabin-Karp + passages communs
│   ├── KMP.java             Bonus : algorithme de Knuth-Morris-Pratt
│   ├── Passage.java         Un passage identique (positions, longueur, texte)
│   ├── TextProcessor.java   Lecture de fichiers et normalisation des textes
│   ├── Benchmark.java       Temps selon la taille des textes -> CSV
│   ├── EvaluationCorpus.java Taux de détection sur le corpus -> CSV
│   ├── BenchmarkMotif.java  KMP contre Rabin-Karp (recherche de motif)
│   └── TestAlgorithmes.java 26 tests automatiques
├── simple/                  Versions simples des algorithmes + démo + vérification
├── tests/                   original.txt, copied.txt, modified.txt, unrelated.txt
│   └── corpus/              Corpus de plagiats volontaires + verite_terrain.csv
├── results/                 Mesures (.csv) et graphiques (.png)
├── screenshots/             Captures de l'interface
├── scripts/                 plot_results.py (graphiques), generer_corpus.py (corpus)
├── docs/                    Rapport (source LaTeX + PDF)
├── README.md
└── .gitignore
```

## Exemple d'utilisation

1. Lancer `java -cp out Main`.
2. Cliquer sur **Charger un fichier TXT…** sous « Texte original » et choisir `tests/original.txt`.
3. Charger `tests/modified.txt` sous « Texte suspect ».
4. Cliquer sur **Comparer les documents**.
5. Lire les résultats : distance d'édition, similarité, passages communs surlignés, temps d'exécution.

Résultats obtenus avec `original.txt` / `modified.txt` (fenêtre = 20) : distance d'édition 238, similarité 77,05 %, 13 passages communs couvrant 72,54 % du texte suspect, verdict « Plagiat probable ». Les temps varient d'une machine à l'autre.

## Description des algorithmes

### Distance d'édition (Levenshtein)

Nombre minimal d'insertions, suppressions et substitutions pour transformer un texte A (longueur n) en un texte B (longueur m). On remplit un tableau `D[i][j]` :

- `D[i][0] = i` et `D[0][j] = j` ;
- si `A[i] = B[j]` : `D[i][j] = D[i-1][j-1]` ;
- sinon : `D[i][j] = 1 + min(D[i-1][j-1], D[i-1][j], D[i][j-1])`.

**Complexité** : temps `O(n·m)` ; espace `O(min(n, m))` (deux lignes seulement ; la version avec tableau complet est en `O(n·m)`).

### Rabin-Karp

Au lieu de comparer des fenêtres de *k* caractères lettre par lettre, on compare leurs **hash**. Le hash glisse d'une fenêtre à la suivante en `O(1)` :

`H_nouveau = ((H − c_sortant × B^(k−1)) × B + c_entrant) mod M` (avec `B = 256`, `M = 1 000 000 007`).

Si deux hash sont égaux, on **vérifie les caractères réels** pour éliminer les collisions. Les fenêtres identiques consécutives sont fusionnées en un passage.

**Complexité** : temps moyen `O(n + m)`, pire cas `O(n·m)` (beaucoup de collisions) ; espace `O(n)` pour la table des hash de l'original.

## Choix de conception

- Les textes sont mis en minuscules et les espaces uniformisés. Pour Rabin-Karp, la longueur du texte est conservée, donc les positions affichées correspondent exactement au texte à l'écran.
- Pour la distance d'édition, les espaces multiples sont compactés (la mise en page ne compte pas).
- Seuils du verdict : « Plagiat probable » si couverture ≥ 60 % ou similarité ≥ 85 % ; « Similarité suspecte » si couverture ≥ 20 % ou similarité ≥ 60 %. Ces seuils sont des choix pédagogiques, pas une vérité scientifique.
- **KMP** (bonus) est utilisé dans l'évaluation (détecteur « phrases » et comparaison de recherche de motif) ; l'interface graphique utilise Levenshtein et Rabin-Karp.

## Version simplifiée du code (pour comprendre et expliquer)

Le dossier `simple/` contient des versions **courtes et très commentées** des algorithmes, sans optimisation, pour apprendre et pour la soutenance :

| Fichier | Contenu |
|---|---|
| `LevenshteinSimple.java` | distance d'édition avec le tableau complet, `afficherTableau` pour la démonstration |
| `RabinKarpSimple.java` | `rechercher` (Rabin-Karp classique) et `passagesCommuns` (détection de plagiat simple) |
| `DemoSimple.java` | démonstration : tableau kitten/sitting, similarité, Rabin-Karp, KMP |
| `VerifierSimple.java` | vérifie sur 300 cas aléatoires que le code simple donne les mêmes résultats que le code complet |

KMP (`src/KMP.java`) est déjà court et sert tel quel. Le code complet de `src/` (version à 2 lignes, table de hash, fusion par diagonales) sert aux expériences, car il est plus rapide.

```bash
mkdir -p out
javac -encoding UTF-8 -d out src/*.java simple/*.java
java -cp out DemoSimple
java -cp out VerifierSimple
```

> Sous Windows, si les accents s'affichent mal dans le terminal : `chcp 65001` puis `java -Dfile.encoding=UTF-8 -cp out DemoSimple`.

## Corpus de test et résultats de détection

Le dossier `tests/corpus/` contient 5 textes originaux, 5 textes indépendants sur les mêmes sujets et 30 plagiats volontaires fabriqués par `scripts/generer_corpus.py` (copie exacte, copie + ajouts, copie partielle, phrases réordonnées, synonymes ≈ 37 % des mots, reformulation lourde), soit **55 paires** (30 plagiats, 25 non plagiés) décrites dans `verite_terrain.csv`. Résultats mesurés par `EvaluationCorpus` :

| Méthode (seuil) | Plagiats détectés | Faux positifs | Exactitude | Temps / paire |
|---|---|---|---|---|
| Levenshtein (similarité ≥ 60 %) | 16/30 (53.3 %) | 0/25 | 74.5 % | 2.72 ms |
| Rabin-Karp (couverture ≥ 20 %, k = 20) | 25/30 (83.3 %) | 0/25 | 90.9 % | 0.25 ms |
| KMP sur les phrases (couverture ≥ 20 %) | 20/30 (66.7 %) | 0/25 | 81.8 % | 0.17 ms |

Aucune méthode ne détecte la reformulation lourde ; Levenshtein est sensible à l'ordre des phrases. Le détail par type, l'influence de la fenêtre *k* et du seuil sont dans `results/detection_*.csv` et dans le rapport. Le corpus est petit : ces taux comparent les méthodes mais ne se généralisent pas tels quels à de vrais travaux.

## Limites connues

- La comparaison est **littérale** (caractères) : elle ne détecte pas une reformulation complète ni une traduction.
- La distance d'édition en `O(n·m)` devient lente au-delà d'environ 50 000 caractères par texte.
- Le calcul se fait dans le thread graphique : l'interface se fige brièvement sur de très gros textes.

## Captures d'écran

| Texte modifié | Texte sans rapport |
|---|---|
| ![Texte modifié](screenshots/interface_texte_modifie.png) | ![Texte sans rapport](screenshots/interface_sans_rapport.png) |

## Déclaration d'assistance IA

Ce projet a été réalisé avec l'assistance d'un outil d'intelligence artificielle (Claude, Anthropic) pour la génération du code, du corpus de test, de la documentation et des supports. Voir la déclaration complète dans le rapport.
