/**
 * EditDistance.java
 * ------------------------------------------------------------
 * ALGORITHME 1 : Distance d'édition (Levenshtein)
 * Programmation dynamique, écrite à la main (aucune bibliothèque).
 *
 * IDÉE : la distance d'édition entre deux textes A et B est le
 * NOMBRE MINIMAL d'opérations pour transformer A en B, parmi :
 *    - insertion d'un caractère
 *    - suppression d'un caractère
 *    - substitution (remplacement) d'un caractère
 *
 * On remplit un tableau D de taille (n+1) x (m+1), où
 *   D[i][j] = distance entre les i premiers caractères de A
 *             et les j premiers caractères de B.
 *
 * Cas de base :  D[i][0] = i   (supprimer i caractères)
 *                D[0][j] = j   (insérer j caractères)
 * Cas général :
 *   D[i][j] = D[i-1][j-1]                      si A[i] == B[j]
 *   D[i][j] = 1 + min( D[i-1][j-1],   (substitution)
 *                      D[i-1][j],     (suppression)
 *                      D[i][j-1] )    (insertion)   sinon
 *
 * COMPLEXITÉ :
 *   Temps  : O(n x m)   (on remplit n x m cases)
 *   Espace : O(min(n,m)) pour calculer() (deux lignes seulement)
 *            O(n x m)    pour calculerAvecMatrice() (tableau complet)
 * ------------------------------------------------------------
 */
public class EditDistance {

    /**
     * Version économe en mémoire : on ne garde que DEUX lignes du tableau,
     * car la ligne i dépend seulement de la ligne i-1.
     */
    public static int calculer(String a, String b) {
        // On met le texte le plus court en "b" pour économiser la mémoire
        // (la distance est symétrique : d(a,b) = d(b,a)).
        if (b.length() > a.length()) {
            String temporaire = a;
            a = b;
            b = temporaire;
        }
        int n = a.length();
        int m = b.length();

        int[] lignePrecedente = new int[m + 1];
        int[] ligneCourante = new int[m + 1];

        // Ligne 0 : transformer "" en b[0..j] demande j insertions
        for (int j = 0; j <= m; j++) {
            lignePrecedente[j] = j;
        }

        for (int i = 1; i <= n; i++) {
            ligneCourante[0] = i; // transformer a[0..i] en "" demande i suppressions

            for (int j = 1; j <= m; j++) {
                int coutSubstitution = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;

                int substitution = lignePrecedente[j - 1] + coutSubstitution;
                int suppression = lignePrecedente[j] + 1;
                int insertion = ligneCourante[j - 1] + 1;

                ligneCourante[j] = Math.min(substitution, Math.min(suppression, insertion));
            }

            // La ligne courante devient la ligne précédente pour le tour suivant
            int[] echange = lignePrecedente;
            lignePrecedente = ligneCourante;
            ligneCourante = echange;
        }
        return lignePrecedente[m];
    }

    /**
     * Version "pédagogique" : construit le tableau complet.
     * Utile pour comprendre l'algorithme et pour vérifier calculer().
     * À éviter sur de très grands textes (mémoire O(n x m)).
     */
    public static int[][] construireMatrice(String a, String b) {
        int n = a.length();
        int m = b.length();
        int[][] d = new int[n + 1][m + 1];

        for (int i = 0; i <= n; i++) {
            d[i][0] = i;
        }
        for (int j = 0; j <= m; j++) {
            d[0][j] = j;
        }

        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {
                int cout = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
                d[i][j] = Math.min(d[i - 1][j - 1] + cout,
                          Math.min(d[i - 1][j] + 1, d[i][j - 1] + 1));
            }
        }
        return d;
    }

    /** Distance d'édition calculée avec le tableau complet. */
    public static int calculerAvecMatrice(String a, String b) {
        int[][] d = construireMatrice(a, b);
        return d[a.length()][b.length()];
    }

    /**
     * Pourcentage de similarité, défini ainsi :
     *     similarité = (1 - distance / max(n, m)) x 100
     * - 100 % : textes identiques (distance = 0)
     * - 0 %   : textes totalement différents (distance = max(n, m))
     * La distance ne dépasse jamais max(n, m), donc le résultat est dans [0, 100].
     */
    public static double calculerSimilarite(int distance, int longueurA, int longueurB) {
        int longueurMax = Math.max(longueurA, longueurB);
        if (longueurMax == 0) {
            return 100.0; // deux textes vides sont identiques
        }
        return (1.0 - (double) distance / longueurMax) * 100.0;
    }
}
