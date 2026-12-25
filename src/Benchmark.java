import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Benchmark.java
 * ------------------------------------------------------------
 * Test expérimental reproductible : mesure le temps des deux
 * algorithmes pour des textes de tailles croissantes et écrit les
 * mesures dans results/performance.csv.
 *
 * Reproductibilité : les textes sont générés avec des graines
 * (seeds) fixes -> les mêmes textes à chaque exécution.
 * Les TEMPS, eux, dépendent de la machine.
 *
 * Lancer :  java -cp out Benchmark
 * ------------------------------------------------------------
 */
public class Benchmark {

    private static final int[] TAILLES = {100, 500, 1000, 5000, 10000, 20000};
    private static final String[] SCENARIOS = {"copie", "modifie", "sans_rapport"};
    private static final int NB_REPETITIONS = 5;   // on répète chaque mesure et on garde la médiane
    private static final int TAILLE_FENETRE = 20;  // taille minimale d'un passage pour Rabin-Karp

    private static final String[] VOCABULAIRE = {
        "algorithme", "donnee", "reseau", "securite", "texte", "mot", "phrase", "document",
        "programme", "fonction", "variable", "tableau", "boucle", "condition", "memoire",
        "processeur", "serveur", "client", "message", "paquet", "protocole", "adresse",
        "analyse", "complexite", "temps", "espace", "methode", "classe", "objet", "fichier",
        "comparaison", "similarite", "distance", "hachage", "fenetre", "position", "resultat",
        "mesure", "graphique", "rapport", "projet", "etudiant", "cours", "exemple", "test",
        "erreur", "solution", "probleme", "calcul", "valeur", "chaine", "lettre", "suite",
        "ordre", "taille", "debut", "fin", "copie", "origine", "source"
    };

    /** Génère un texte de "taille" caractères avec des mots tirés au hasard. */
    private static String genererTexte(int taille, long graine) {
        Random hasard = new Random(graine);
        StringBuilder sb = new StringBuilder();
        while (sb.length() < taille) {
            sb.append(VOCABULAIRE[hasard.nextInt(VOCABULAIRE.length)]).append(' ');
        }
        return sb.substring(0, taille);
    }

    /** Remplace environ 20 % des mots du texte par d'autres mots. */
    private static String modifierTexte(String texte, long graine) {
        Random hasard = new Random(graine);
        String[] mots = texte.split(" ");
        for (int i = 0; i < mots.length; i++) {
            if (hasard.nextInt(100) < 20) {
                mots[i] = VOCABULAIRE[hasard.nextInt(VOCABULAIRE.length)];
            }
        }
        String resultat = String.join(" ", mots);
        return resultat.length() > texte.length() ? resultat.substring(0, texte.length()) : resultat;
    }

    private static double mediane(double[] valeurs) {
        double[] copie = valeurs.clone();
        Arrays.sort(copie);
        return copie[copie.length / 2];
    }

    public static void main(String[] args) throws IOException {
        File dossier = new File("results");
        dossier.mkdirs();
        File fichierCsv = new File(dossier, "performance.csv");
        RabinKarp rabinKarp = new RabinKarp();

        // Échauffement de la JVM (évite de fausser les premières mesures)
        String chauffe1 = genererTexte(2000, 1);
        String chauffe2 = modifierTexte(chauffe1, 2);
        for (int i = 0; i < 3; i++) {
            EditDistance.calculer(chauffe1, chauffe2);
            rabinKarp.trouverPassagesCommuns(chauffe1, chauffe2, TAILLE_FENETRE);
        }

        PrintWriter ecriture = new PrintWriter(new FileWriter(fichierCsv));
        ecriture.println("taille_original,taille_suspect,scenario,distance_edition,similarite_pct,"
                + "temps_edit_ms,temps_rabinkarp_ms,nb_passages,couverture_pct,collisions");

        System.out.println("Benchmark en cours (taille de fenetre Rabin-Karp = " + TAILLE_FENETRE
                + ", " + NB_REPETITIONS + " repetitions, mediane)...");

        for (int taille : TAILLES) {
            String original = genererTexte(taille, 42);
            for (String scenario : SCENARIOS) {
                String suspect;
                if (scenario.equals("copie")) {
                    suspect = original;
                } else if (scenario.equals("modifie")) {
                    suspect = modifierTexte(original, 7);
                } else {
                    suspect = genererTexte(taille, 999);
                }

                double[] tempsEdit = new double[NB_REPETITIONS];
                double[] tempsRk = new double[NB_REPETITIONS];
                int distance = 0;
                List<Passage> passages = null;
                int collisions = 0;

                // Une exécution à blanc (non mesurée) pour que la JVM optimise le code
                EditDistance.calculer(original, suspect);
                new RabinKarp().trouverPassagesCommuns(original, suspect, TAILLE_FENETRE);

                for (int r = 0; r < NB_REPETITIONS; r++) {
                    long debut = System.nanoTime();
                    distance = EditDistance.calculer(original, suspect);
                    tempsEdit[r] = (System.nanoTime() - debut) / 1_000_000.0;

                    RabinKarp rk = new RabinKarp();
                    debut = System.nanoTime();
                    passages = rk.trouverPassagesCommuns(original, suspect, TAILLE_FENETRE);
                    tempsRk[r] = (System.nanoTime() - debut) / 1_000_000.0;
                    collisions = rk.getNombreCollisions();
                }

                double similarite = EditDistance.calculerSimilarite(distance, original.length(), suspect.length());
                double couverture = RabinKarp.calculerCouverture(passages, suspect.length());

                String ligne = String.format(Locale.US, "%d,%d,%s,%d,%.2f,%.4f,%.4f,%d,%.2f,%d",
                        original.length(), suspect.length(), scenario, distance, similarite,
                        mediane(tempsEdit), mediane(tempsRk), passages.size(), couverture, collisions);
                ecriture.println(ligne);
                System.out.println(ligne);
            }
        }
        ecriture.close();
        System.out.println("Mesures enregistrees dans " + fichierCsv.getPath());
    }
}
