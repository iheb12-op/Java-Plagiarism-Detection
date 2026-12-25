import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * TextProcessor.java
 * ------------------------------------------------------------
 * Responsabilité : préparer les textes avant de les comparer.
 *  - lire un fichier TXT
 *  - mettre en minuscules et uniformiser les espaces
 * ------------------------------------------------------------
 */
public class TextProcessor {

    /** Lit un fichier texte (encodage UTF-8) et renvoie son contenu. */
    public static String lireFichier(File fichier) throws IOException {
        return new String(Files.readAllBytes(fichier.toPath()), StandardCharsets.UTF_8);
    }

    /**
     * Normalise un texte SANS changer sa longueur :
     *  - chaque lettre devient minuscule (A -> a)
     *  - chaque espace, tabulation ou retour à la ligne devient un espace simple
     * Comme la longueur ne change pas, les positions trouvées par
     * Rabin-Karp correspondent exactement aux positions dans la zone de texte.
     */
    public static String normaliser(String texte) {
        StringBuilder resultat = new StringBuilder(texte.length());
        for (int i = 0; i < texte.length(); i++) {
            char c = texte.charAt(i);
            if (Character.isWhitespace(c)) {
                resultat.append(' ');
            } else {
                resultat.append(Character.toLowerCase(c));
            }
        }
        return resultat.toString();
    }

    /**
     * Normalise ET compacte : remplace les suites d'espaces par un seul
     * espace et enlève les espaces au début et à la fin.
     * Utilisé pour la distance d'édition (où la mise en page ne compte pas).
     */
    public static String normaliserEtCompacter(String texte) {
        return normaliser(texte).replaceAll(" +", " ").trim();
    }

    /** Compte le nombre de mots d'un texte (mots séparés par des espaces). */
    public static int compterMots(String texte) {
        String propre = normaliserEtCompacter(texte);
        if (propre.isEmpty()) {
            return 0;
        }
        return propre.split(" ").length;
    }
}
