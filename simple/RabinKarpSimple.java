import java.util.ArrayList;
import java.util.List;

/**
 * RabinKarpSimple.java  —  VERSION SIMPLE pour comprendre et expliquer.
 *
 * Problème : trouver un MOTIF dans un TEXTE.
 * Méthode "naïve" : comparer le motif lettre par lettre à chaque position (lent).
 * Idée de Rabin-Karp : donner à chaque morceau de texte un NUMÉRO (le "hash").
 *    - Deux morceaux identiques ont toujours le même numéro.
 *    - Si les numéros sont différents, les morceaux sont différents -> on passe vite.
 *    - Si les numéros sont égaux, on VÉRIFIE les lettres (car deux morceaux
 *      différents peuvent avoir le même numéro : c'est une "collision").
 *
 * Hash GLISSANT : on ne recalcule pas tout quand la fenêtre avance d'une lettre.
 *    nouveau = (ancien - lettreQuiSort * puissance) * BASE + lettreQuiEntre
 */
public class RabinKarpSimple {

    private static final long BASE = 256;           // "taille de l'alphabet"
    private static final long MODULO = 1_000_000_007L; // grand nombre premier (garde les nombres petits)

    /** Renvoie toutes les positions où le motif apparaît dans le texte. */
    public static List<Integer> rechercher(String texte, String motif) {
        List<Integer> positions = new ArrayList<Integer>();
        int n = texte.length();
        int m = motif.length();
        if (m == 0 || m > n) {
            return positions;
        }

        // puissance = BASE^(m-1) : le "poids" de la première lettre de la fenêtre
        long puissance = 1;
        for (int i = 1; i < m; i++) {
            puissance = (puissance * BASE) % MODULO;
        }

        // Hash du motif et hash de la première fenêtre du texte
        long hashMotif = 0;
        long hashFenetre = 0;
        for (int i = 0; i < m; i++) {
            hashMotif = (hashMotif * BASE + motif.charAt(i)) % MODULO;
            hashFenetre = (hashFenetre * BASE + texte.charAt(i)) % MODULO;
        }

        // On fait glisser la fenêtre sur tout le texte
        for (int i = 0; i + m <= n; i++) {

            // Numéros égaux ? Alors on vérifie vraiment les lettres
            if (hashFenetre == hashMotif && memesLettres(texte, i, motif)) {
                positions.add(i);
            }

            // Passer à la fenêtre suivante (si elle existe)
            if (i + m < n) {
                long lettreQuiSort = texte.charAt(i);
                long lettreQuiEntre = texte.charAt(i + m);
                hashFenetre = (hashFenetre - lettreQuiSort * puissance % MODULO + MODULO) % MODULO;
                hashFenetre = (hashFenetre * BASE + lettreQuiEntre) % MODULO;
            }
        }
        return positions;
    }

    /** Vérifie que texte[debut ... debut+m-1] est EXACTEMENT égal au motif. */
    private static boolean memesLettres(String texte, int debut, String motif) {
        for (int i = 0; i < motif.length(); i++) {
            if (texte.charAt(debut + i) != motif.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Détection de plagiat (version simple) : trouve les passages d'au moins
     * k lettres communs à l'original et au suspect.
     *
     * Pour chaque morceau de k lettres du suspect, on le cherche dans l'original
     * avec rechercher(). Les morceaux qui se suivent sont regroupés en un passage.
     * Chaque passage est un tableau {positionOriginal, positionSuspect, longueur}.
     */
    public static List<int[]> passagesCommuns(String original, String suspect, int k) {
        List<int[]> passages = new ArrayList<int[]>();
        boolean passageEnCours = false;
        int debutOriginal = 0;
        int debutSuspect = 0;
        int longueur = 0;
        int dernierOriginal = 0; // position (dans l'original) du dernier morceau trouvé

        for (int i = 0; i + k <= suspect.length(); i++) {
            String morceau = suspect.substring(i, i + k);
            List<Integer> trouves = rechercher(original, morceau);

            if (trouves.isEmpty()) {
                // Ce morceau n'existe pas dans l'original : le passage en cours est fini
                if (passageEnCours) {
                    passages.add(new int[] {debutOriginal, debutSuspect, longueur});
                    passageEnCours = false;
                }
            } else if (passageEnCours && trouves.contains(dernierOriginal + 1)) {
                // Le morceau continue le passage précédent : on l'allonge d'une lettre
                longueur++;
                dernierOriginal++;
            } else {
                // Nouveau passage
                if (passageEnCours) {
                    passages.add(new int[] {debutOriginal, debutSuspect, longueur});
                }
                passageEnCours = true;
                debutOriginal = trouves.get(0);
                debutSuspect = i;
                longueur = k;
                dernierOriginal = debutOriginal;
            }
        }
        if (passageEnCours) {
            passages.add(new int[] {debutOriginal, debutSuspect, longueur});
        }
        return passages;
    }
}
