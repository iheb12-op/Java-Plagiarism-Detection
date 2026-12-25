import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * BenchmarkMotif.java  (évaluation du BONUS KMP)
 * ------------------------------------------------------------
 * Compare KMP et Rabin-Karp pour la recherche d'UN motif dans un texte.
 * Deux scénarios :
 *  - "aleatoire" : texte aléatoire sur 4 lettres, motif de 50 caractères
 *                  pris dans le texte (cas courant)
 *  - "pire_cas"  : texte "aaaa...a", motif "aaa...a" de taille n/10 :
 *                  presque toutes les fenêtres ont le même hash ET sont
 *                  vraiment égales -> Rabin-Karp vérifie chaque fenêtre
 *                  en O(m), donc O(n x m) au total.
 * Résultats -> results/recherche_motif.csv
 * Lancer : java -cp out BenchmarkMotif
 * ------------------------------------------------------------
 */
public class BenchmarkMotif {

    private static final int NB_REPETITIONS = 5;

    private static String texteAleatoire(int taille, long graine) {
        Random hasard = new Random(graine);
        char[] lettres = new char[taille];
        for (int i = 0; i < taille; i++) {
            lettres[i] = (char) ('a' + hasard.nextInt(4));
        }
        return new String(lettres);
    }

    private static String repeter(char c, int fois) {
        char[] lettres = new char[fois];
        Arrays.fill(lettres, c);
        return new String(lettres);
    }

    private static double mediane(double[] valeurs) {
        double[] copie = valeurs.clone();
        Arrays.sort(copie);
        return copie[copie.length / 2];
    }

    private static void mesurer(PrintWriter sortie, String scenario, String texte, String motif) {
        // exécution à blanc
        KMP.rechercher(texte, motif);
        new RabinKarp().rechercher(texte, motif);

        double[] tempsKmp = new double[NB_REPETITIONS];
        double[] tempsRk = new double[NB_REPETITIONS];
        int nbKmp = 0, nbRk = 0, collisions = 0;
        for (int r = 0; r < NB_REPETITIONS; r++) {
            long debut = System.nanoTime();
            List<Integer> trouveesKmp = KMP.rechercher(texte, motif);
            tempsKmp[r] = (System.nanoTime() - debut) / 1_000_000.0;
            nbKmp = trouveesKmp.size();

            RabinKarp rk = new RabinKarp();
            debut = System.nanoTime();
            List<Integer> trouveesRk = rk.rechercher(texte, motif);
            tempsRk[r] = (System.nanoTime() - debut) / 1_000_000.0;
            nbRk = trouveesRk.size();
            collisions = rk.getNombreCollisions();
        }
        if (nbKmp != nbRk) {
            System.out.println("ATTENTION : KMP et Rabin-Karp ne donnent pas le même nombre d'occurrences !");
        }
        String ligne = String.format(Locale.US, "%s,%d,%d,%d,%.4f,%.4f,%d", scenario, texte.length(),
                motif.length(), nbKmp, mediane(tempsKmp), mediane(tempsRk), collisions);
        sortie.println(ligne);
        System.out.println(ligne);
    }

    public static void main(String[] args) throws IOException {
        new File("results").mkdirs();
        PrintWriter sortie = new PrintWriter(new FileWriter("results/recherche_motif.csv"));
        sortie.println("scenario,taille_texte,taille_motif,nb_occurrences,temps_kmp_ms,temps_rabinkarp_ms,collisions_rk");

        int[] taillesAleatoires = {10000, 50000, 100000, 500000, 1000000};
        for (int n : taillesAleatoires) {
            String texte = texteAleatoire(n, 5);
            String motif = texte.substring(n / 2, n / 2 + 50);
            mesurer(sortie, "aleatoire", texte, motif);
        }
        int[] taillesPireCas = {10000, 20000, 50000, 100000};
        for (int n : taillesPireCas) {
            mesurer(sortie, "pire_cas", repeter('a', n), repeter('a', n / 10));
        }
        sortie.close();
        System.out.println("Mesures enregistrees dans results/recherche_motif.csv");
    }
}
