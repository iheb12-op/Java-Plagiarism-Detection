import java.util.List;
import java.util.Random;

/**
 * TestAlgorithmes.java
 * ------------------------------------------------------------
 * Petits tests automatiques (sans JUnit, pour rester simple).
 * Lancer :  java -cp out TestAlgorithmes
 * ------------------------------------------------------------
 */
public class TestAlgorithmes {

    private static int reussis = 0;
    private static int echoues = 0;

    private static void verifier(String nom, boolean condition) {
        if (condition) {
            reussis++;
            System.out.println("[OK]     " + nom);
        } else {
            echoues++;
            System.out.println("[ECHEC]  " + nom);
        }
    }

    private static String chaineAleatoire(Random hasard, int taille, String alphabet) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < taille; i++) {
            sb.append(alphabet.charAt(hasard.nextInt(alphabet.length())));
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        System.out.println("=== Tests Edit Distance ===");
        verifier("kitten -> sitting = 3", EditDistance.calculer("kitten", "sitting") == 3);
        verifier("flaw -> lawn = 2", EditDistance.calculer("flaw", "lawn") == 2);
        verifier("textes identiques = 0", EditDistance.calculer("abc", "abc") == 0);
        verifier("vide -> abc = 3", EditDistance.calculer("", "abc") == 3);
        verifier("abc -> vide = 3", EditDistance.calculer("abc", "") == 3);
        verifier("vide -> vide = 0", EditDistance.calculer("", "") == 0);
        verifier("symetrie d(a,b) = d(b,a)",
                EditDistance.calculer("dimanche", "lundi") == EditDistance.calculer("lundi", "dimanche"));
        verifier("similarite identiques = 100", EditDistance.calculerSimilarite(0, 10, 10) == 100.0);
        verifier("similarite totalement differents = 0", EditDistance.calculerSimilarite(6, 6, 3) == 0.0);

        Random hasard = new Random(1);
        boolean toutesEgales = true;
        for (int essai = 0; essai < 200; essai++) {
            String a = chaineAleatoire(hasard, hasard.nextInt(30), "abc");
            String b = chaineAleatoire(hasard, hasard.nextInt(30), "abc");
            if (EditDistance.calculer(a, b) != EditDistance.calculerAvecMatrice(a, b)) {
                toutesEgales = false;
            }
        }
        verifier("version 2 lignes == version matrice (200 essais aleatoires)", toutesEgales);

        System.out.println();
        System.out.println("=== Tests Rabin-Karp ===");
        RabinKarp rk = new RabinKarp();
        List<Integer> positions = rk.rechercher("abracadabra", "abra");
        verifier("abra dans abracadabra -> positions 0 et 7",
                positions.size() == 2 && positions.get(0) == 0 && positions.get(1) == 7);
        verifier("motif absent -> aucune position", rk.rechercher("abracadabra", "xyz").isEmpty());
        verifier("motif plus long que le texte -> aucune position", rk.rechercher("ab", "abc").isEmpty());

        // Comparaison avec indexOf de Java (modulo normal puis modulo minuscule -> beaucoup de collisions)
        long[] modulos = {1_000_000_007L, 7L};
        for (long modulo : modulos) {
            RabinKarp rkTest = new RabinKarp(modulo);
            boolean correct = true;
            for (int essai = 0; essai < 200; essai++) {
                String texte = chaineAleatoire(hasard, 60, "ab");
                String motif = chaineAleatoire(hasard, 1 + hasard.nextInt(5), "ab");
                List<Integer> trouvees = rkTest.rechercher(texte, motif);
                int attendu = 0;
                for (int i = texte.indexOf(motif); i >= 0; i = texte.indexOf(motif, i + 1)) {
                    attendu++;
                }
                if (trouvees.size() != attendu) {
                    correct = false;
                }
            }
            verifier("resultats exacts avec modulo " + modulo + " (collisions detectees: "
                    + rkTest.getNombreCollisions() + ")", correct);
        }

        String original = "le chat dort sur le canape rouge pendant la nuit";
        String suspect = "hier, le chat dort sur le canape rouge mais pas ailleurs";
        List<Passage> passages = new RabinKarp().trouverPassagesCommuns(original, suspect, 10);
        verifier("un passage commun trouve", passages.size() == 1);
        verifier("passage = \"le chat dort sur le canape rouge \"",
                passages.size() == 1 && passages.get(0).getTexte().equals("le chat dort sur le canape rouge "));
        verifier("positions correctes (orig 0, suspect 6)",
                passages.size() == 1 && passages.get(0).getPositionOriginal() == 0
                        && passages.get(0).getPositionSuspect() == 6);
        verifier("textes sans rapport -> aucun passage",
                new RabinKarp().trouverPassagesCommuns("aaaaaaaaaaaa", "bbbbbbbbbbbb", 5).isEmpty());
        verifier("couverture de 100 % pour un texte copie",
                RabinKarp.calculerCouverture(new RabinKarp().trouverPassagesCommuns(original, original, 10),
                        original.length()) == 100.0);

        System.out.println();
        System.out.println("=== Tests KMP (bonus) ===");
        int[] tableAttendue = {0, 0, 1, 0, 1, 2, 3};
        verifier("table des prefixes de abacaba = [0,0,1,0,1,2,3]",
                java.util.Arrays.equals(KMP.construireTable("abacaba"), tableAttendue));
        verifier("table des prefixes de aaaa = [0,1,2,3]",
                java.util.Arrays.equals(KMP.construireTable("aaaa"), new int[] {0, 1, 2, 3}));
        List<Integer> posKmp = KMP.rechercher("abracadabra", "abra");
        verifier("KMP : abra dans abracadabra -> 0 et 7",
                posKmp.size() == 2 && posKmp.get(0) == 0 && posKmp.get(1) == 7);
        verifier("KMP : occurrences chevauchantes (aa dans aaaa -> 3)", KMP.rechercher("aaaa", "aa").size() == 3);
        verifier("KMP : motif absent -> aucune position", KMP.rechercher("abracadabra", "xyz").isEmpty());
        boolean kmpCorrect = true;
        for (int essai = 0; essai < 300; essai++) {
            String texte = chaineAleatoire(hasard, 80, "ab");
            String motif = chaineAleatoire(hasard, 1 + hasard.nextInt(6), "ab");
            List<Integer> a = KMP.rechercher(texte, motif);
            List<Integer> b = new RabinKarp().rechercher(texte, motif);
            int attendu = 0;
            for (int i = texte.indexOf(motif); i >= 0; i = texte.indexOf(motif, i + 1)) {
                attendu++;
            }
            if (a.size() != attendu || !a.equals(b)) {
                kmpCorrect = false;
            }
        }
        verifier("KMP == Rabin-Karp == indexOf (300 essais aleatoires)", kmpCorrect);

        System.out.println();
        System.out.println("Resultat : " + reussis + " reussis, " + echoues + " echoues.");
        if (echoues > 0) {
            System.exit(1);
        }
    }
}
