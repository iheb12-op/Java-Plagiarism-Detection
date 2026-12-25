import java.util.List;

/**
 * DemoSimple.java — petite démonstration des versions simples.
 * Lancer :  java -cp out DemoSimple
 */
public class DemoSimple {

    public static void main(String[] args) {
        System.out.println("=== 1) Distance d'édition : kitten -> sitting ===");
        LevenshteinSimple.afficherTableau("kitten", "sitting");
        System.out.println("Distance = " + LevenshteinSimple.distance("kitten", "sitting")
                + "  (remplacer k par s, remplacer e par i, ajouter g)");
        System.out.println();

        String a = "le chat dort sur le canape";
        String b = "le chat dort sur le tapis";
        System.out.println("=== 2) Similarité ===");
        System.out.println("A = \"" + a + "\"");
        System.out.println("B = \"" + b + "\"");
        System.out.printf("Distance = %d, similarité = %.2f %%%n",
                LevenshteinSimple.distance(a, b), LevenshteinSimple.similarite(a, b));
        System.out.println();

        System.out.println("=== 3) Rabin-Karp : chercher \"abra\" dans \"abracadabra\" ===");
        System.out.println("Positions : " + RabinKarpSimple.rechercher("abracadabra", "abra"));
        System.out.println();

        System.out.println("=== 4) Rabin-Karp : passages communs (k = 10) ===");
        String original = "la programmation dynamique evite de refaire les memes calculs";
        String suspect = "dit-on que la programmation dynamique evite de refaire les calculs";
        List<int[]> passages = RabinKarpSimple.passagesCommuns(original, suspect, 10);
        for (int[] p : passages) {
            System.out.println("original[" + p[0] + ".." + (p[0] + p[2] - 1) + "]  suspect[" + p[1] + ".."
                    + (p[1] + p[2] - 1) + "]  : \"" + suspect.substring(p[1], p[1] + p[2]) + "\"");
        }
        System.out.println();

        System.out.println("=== 5) KMP : chercher \"abra\" dans \"abracadabra\" ===");
        System.out.println("Table des préfixes de abacaba : " + java.util.Arrays.toString(KMP.construireTable("abacaba")));
        System.out.println("Positions : " + KMP.rechercher("abracadabra", "abra"));
    }
}
