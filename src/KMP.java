import java.util.ArrayList;
import java.util.List;

/**
 * KMP.java  (BONUS)
 * ------------------------------------------------------------
 * Algorithme de Knuth-Morris-Pratt : recherche d'un motif dans un
 * texte SANS jamais revenir en arrière dans le texte.
 *
 * IDÉE : quand une comparaison échoue après avoir reconnu q
 * caractères du motif, on n'a pas besoin de recommencer à zéro :
 * le motif lui-même nous dit combien de caractères sont déjà
 * "bons". Ces informations sont stockées dans la TABLE DES PRÉFIXES.
 *
 * table[i] = longueur du plus long préfixe du motif qui est AUSSI
 *            un suffixe de motif[0..i]   (sans être le motif entier).
 * Exemple : motif "abacaba"  ->  table = [0, 0, 1, 0, 1, 2, 3]
 *
 * COMPLEXITÉ (n = taille du texte, m = taille du motif) :
 *   Temps  : O(n + m) dans TOUS les cas (pas de pire cas quadratique)
 *   Espace : O(m) pour la table
 * ------------------------------------------------------------
 */
public class KMP {

    /** Construit la table des préfixes du motif en O(m). */
    public static int[] construireTable(String motif) {
        int m = motif.length();
        int[] table = new int[m];
        int longueurPrefixe = 0; // longueur du préfixe-suffixe courant
        for (int i = 1; i < m; i++) {
            // Tant que le caractère ne prolonge pas le préfixe, on réduit le préfixe
            while (longueurPrefixe > 0 && motif.charAt(i) != motif.charAt(longueurPrefixe)) {
                longueurPrefixe = table[longueurPrefixe - 1];
            }
            if (motif.charAt(i) == motif.charAt(longueurPrefixe)) {
                longueurPrefixe++;
            }
            table[i] = longueurPrefixe;
        }
        return table;
    }

    /** Renvoie toutes les positions (même chevauchantes) où le motif apparaît dans le texte. */
    public static List<Integer> rechercher(String texte, String motif) {
        List<Integer> positions = new ArrayList<Integer>();
        int n = texte.length();
        int m = motif.length();
        if (m == 0 || m > n) {
            return positions;
        }
        int[] table = construireTable(motif);
        int reconnus = 0; // nombre de caractères du motif déjà reconnus

        for (int i = 0; i < n; i++) {
            // En cas d'échec, on "recule" dans le MOTIF (jamais dans le texte)
            while (reconnus > 0 && texte.charAt(i) != motif.charAt(reconnus)) {
                reconnus = table[reconnus - 1];
            }
            if (texte.charAt(i) == motif.charAt(reconnus)) {
                reconnus++;
            }
            if (reconnus == m) {                 // motif entier reconnu
                positions.add(i - m + 1);
                reconnus = table[reconnus - 1];  // on continue (occurrences chevauchantes)
            }
        }
        return positions;
    }
}
