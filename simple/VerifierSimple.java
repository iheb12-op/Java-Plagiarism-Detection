import java.util.List;
import java.util.Random;

/**
 * VerifierSimple.java — vérifie que les versions SIMPLES donnent les mêmes
 * résultats que les versions COMPLÈTES (src/) sur des textes aléatoires.
 * Lancer :  java -cp out VerifierSimple
 */
public class VerifierSimple {

    private static String aleatoire(Random hasard, int taille, String alphabet) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < taille; i++) {
            sb.append(alphabet.charAt(hasard.nextInt(alphabet.length())));
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        Random hasard = new Random(3);
        boolean distanceOk = true, rechercheOk = true, passagesOk = true;

        for (int essai = 0; essai < 300; essai++) {
            String a = aleatoire(hasard, hasard.nextInt(40), "abc");
            String b = aleatoire(hasard, hasard.nextInt(40), "abc");
            if (LevenshteinSimple.distance(a, b) != EditDistance.calculer(a, b)) {
                distanceOk = false;
            }

            String texte = aleatoire(hasard, 80, "ab");
            String motif = aleatoire(hasard, 1 + hasard.nextInt(6), "ab");
            List<Integer> simple = RabinKarpSimple.rechercher(texte, motif);
            if (!simple.equals(KMP.rechercher(texte, motif)) || !simple.equals(new RabinKarp().rechercher(texte, motif))) {
                rechercheOk = false;
            }

            // Passages communs : on compare la part du suspect couverte
            String original = aleatoire(hasard, 60, "abc");
            String suspect = aleatoire(hasard, 60, "abc");
            int k = 4;
            boolean[] couvert = new boolean[suspect.length()];
            for (int[] p : RabinKarpSimple.passagesCommuns(original, suspect, k)) {
                for (int i = p[1]; i < p[1] + p[2]; i++) couvert[i] = true;
            }
            int nbSimple = 0;
            for (boolean c : couvert) if (c) nbSimple++;
            double couvertureSimple = 100.0 * nbSimple / suspect.length();
            double couvertureComplete = RabinKarp.calculerCouverture(
                    new RabinKarp().trouverPassagesCommuns(original, suspect, k), suspect.length());
            if (Math.abs(couvertureSimple - couvertureComplete) > 1e-9) {
                passagesOk = false;
            }
        }
        System.out.println("Distance d'édition simple == complète : " + (distanceOk ? "OK" : "ECHEC"));
        System.out.println("Recherche RK simple == KMP == RK complet : " + (rechercheOk ? "OK" : "ECHEC"));
        System.out.println("Passages communs simple == complet (couverture) : " + (passagesOk ? "OK" : "ECHEC"));
        if (!(distanceOk && rechercheOk && passagesOk)) {
            System.exit(1);
        }
    }
}
