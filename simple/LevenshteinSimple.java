/**
 * LevenshteinSimple.java  —  VERSION SIMPLE pour comprendre et expliquer.
 *
 * Distance d'édition = nombre minimal d'opérations pour transformer
 * le mot A en le mot B. Opérations permises (coût 1 chacune) :
 *    - ajouter une lettre
 *    - supprimer une lettre
 *    - remplacer une lettre par une autre
 *
 * On remplit un TABLEAU "d" :
 *    d[i][j] = distance entre les i premières lettres de A
 *              et les j premières lettres de B.
 * La réponse est dans la dernière case : d[n][m].
 */
public class LevenshteinSimple {

    /** Calcule le tableau complet. (Simple, mais utilise n x m cases de mémoire.) */
    public static int[][] construireTableau(String a, String b) {
        int n = a.length();
        int m = b.length();
        int[][] d = new int[n + 1][m + 1];

        // 1) Première colonne : passer de i lettres à "rien" = i suppressions
        for (int i = 0; i <= n; i++) {
            d[i][0] = i;
        }
        // 2) Première ligne : passer de "rien" à j lettres = j ajouts
        for (int j = 0; j <= m; j++) {
            d[0][j] = j;
        }

        // 3) Toutes les autres cases
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {

                // Si les deux dernières lettres sont égales : coût 0, sinon coût 1
                int cout;
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    cout = 0;
                } else {
                    cout = 1;
                }

                int remplacer = d[i - 1][j - 1] + cout; // case en diagonale
                int supprimer = d[i - 1][j] + 1;        // case du dessus
                int ajouter = d[i][j - 1] + 1;          // case de gauche

                // On garde la meilleure des trois possibilités
                d[i][j] = Math.min(remplacer, Math.min(supprimer, ajouter));
            }
        }
        return d;
    }

    /** La distance d'édition = la dernière case du tableau. */
    public static int distance(String a, String b) {
        int[][] d = construireTableau(a, b);
        return d[a.length()][b.length()];
    }

    /** Similarité en pourcentage : 100 % = textes identiques. */
    public static double similarite(String a, String b) {
        int plusLong = Math.max(a.length(), b.length());
        if (plusLong == 0) {
            return 100.0;
        }
        return (1.0 - (double) distance(a, b) / plusLong) * 100.0;
    }

    /** Affiche le tableau (pratique pour la démonstration avec de petits mots). */
    public static void afficherTableau(String a, String b) {
        int[][] d = construireTableau(a, b);
        System.out.print("      ");
        for (int j = 0; j < b.length(); j++) {
            System.out.print(b.charAt(j) + "  ");
        }
        System.out.println();
        for (int i = 0; i <= a.length(); i++) {
            System.out.print((i == 0 ? " " : String.valueOf(a.charAt(i - 1))) + " ");
            for (int j = 0; j <= b.length(); j++) {
                System.out.print(d[i][j] + "  ");
            }
            System.out.println();
        }
    }
}
