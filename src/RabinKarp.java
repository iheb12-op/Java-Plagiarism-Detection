import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RabinKarp.java
 * ------------------------------------------------------------
 * ALGORITHME 2 : Rabin-Karp (recherche avec hachage glissant)
 * Programmé à la main.
 *
 * IDÉE : comparer deux fenêtres de k caractères lettre par lettre est
 * lent. On compare plutôt leurs "empreintes" (hash), qui sont des
 * nombres. Deux fenêtres identiques ont forcément le même hash.
 *
 * HASH GLISSANT (rolling hash) : le hash d'une fenêtre de k caractères
 * est   H = c0*B^(k-1) + c1*B^(k-2) + ... + c(k-1)   (modulo M)
 * Quand la fenêtre avance d'une lettre, on N'A PAS besoin de tout
 * recalculer :
 *     H_nouveau = ( (H - c_sortant * B^(k-1)) * B + c_entrant ) mod M
 * -> mise à jour en O(1).
 *
 * COLLISIONS : deux fenêtres DIFFÉRENTES peuvent avoir le même hash.
 * Donc quand les hash sont égaux, on VÉRIFIE caractère par caractère.
 * Ainsi le résultat est toujours exact.
 *
 * COMPLEXITÉ (n = taille du texte, m = taille de la fenêtre/motif) :
 *   Temps moyen   : O(n + m)
 *   Pire cas      : O(n x m) (si beaucoup de collisions)
 *   Espace        : O(1) pour rechercher() ; O(n) pour trouverPassagesCommuns()
 * ------------------------------------------------------------
 */
public class RabinKarp {

    private static final long BASE = 256;                    // B : base du hash
    private static final long MODULO_PAR_DEFAUT = 1_000_000_007L; // M : grand nombre premier

    private final long modulo;
    private int nombreCollisions = 0; // hash égaux mais textes différents

    public RabinKarp() {
        this(MODULO_PAR_DEFAUT);
    }

    /** Constructeur avec modulo personnalisé (utile pour tester les collisions). */
    public RabinKarp(long modulo) {
        this.modulo = modulo;
    }

    public int getNombreCollisions() {
        return nombreCollisions;
    }

    // ------------------------------------------------------------
    // Outils internes
    // ------------------------------------------------------------

    /** Calcule B^(k-1) mod M : le poids du caractère le plus à gauche. */
    private long calculerPoids(int tailleFenetre) {
        long poids = 1;
        for (int i = 1; i < tailleFenetre; i++) {
            poids = (poids * BASE) % modulo;
        }
        return poids;
    }

    /** Calcule le hash de texte[debut .. debut+k-1] depuis zéro (méthode de Horner). */
    private long calculerHash(String texte, int debut, int tailleFenetre) {
        long hash = 0;
        for (int i = 0; i < tailleFenetre; i++) {
            hash = (hash * BASE + texte.charAt(debut + i)) % modulo;
        }
        return hash;
    }

    /** Fait glisser le hash d'une position vers la suivante en O(1). */
    private long faireGlisser(long hash, char sortant, char entrant, long poids) {
        long h = (hash - sortant * poids % modulo + modulo) % modulo; // on retire le caractère sortant
        return (h * BASE + entrant) % modulo;                        // on ajoute le caractère entrant
    }

    /** Vérifie "vraiment" l'égalité de deux morceaux de texte (anti-collision). */
    private boolean memesCaracteres(String a, int debutA, String b, int debutB, int longueur) {
        for (int i = 0; i < longueur; i++) {
            if (a.charAt(debutA + i) != b.charAt(debutB + i)) {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------
    // Rabin-Karp classique : chercher UN motif dans UN texte
    // ------------------------------------------------------------

    /** Renvoie toutes les positions où le motif apparaît dans le texte. */
    public List<Integer> rechercher(String texte, String motif) {
        List<Integer> positions = new ArrayList<Integer>();
        int n = texte.length();
        int m = motif.length();
        if (m == 0 || m > n) {
            return positions;
        }

        long poids = calculerPoids(m);
        long hashMotif = calculerHash(motif, 0, m);
        long hashFenetre = calculerHash(texte, 0, m);

        for (int i = 0; i + m <= n; i++) {
            if (hashFenetre == hashMotif) {
                if (memesCaracteres(texte, i, motif, 0, m)) {
                    positions.add(i);        // vrai match
                } else {
                    nombreCollisions++;      // fausse alerte
                }
            }
            if (i + m < n) {
                hashFenetre = faireGlisser(hashFenetre, texte.charAt(i), texte.charAt(i + m), poids);
            }
        }
        return positions;
    }

    // ------------------------------------------------------------
    // Détection de plagiat : passages communs aux deux documents
    // ------------------------------------------------------------

    /**
     * Trouve les passages identiques (d'au moins tailleFenetre caractères)
     * entre le texte original et le texte suspect.
     *
     * Méthode :
     *  1. On calcule le hash de CHAQUE fenêtre du texte original
     *     (et on les range dans une table : hash -> positions).
     *  2. On fait glisser une fenêtre sur le texte suspect.
     *     Si son hash existe dans la table, on vérifie le texte réel.
     *  3. Les fenêtres qui se suivent sont fusionnées en un seul passage maximal.
     */
    public List<Passage> trouverPassagesCommuns(String original, String suspect, int tailleFenetre) {
        List<Passage> passages = new ArrayList<Passage>();
        int n = original.length();
        int m = suspect.length();
        if (tailleFenetre <= 0 || n < tailleFenetre || m < tailleFenetre) {
            return passages;
        }

        long poids = calculerPoids(tailleFenetre);

        // Étape 1 : table des hash de toutes les fenêtres de l'original
        Map<Long, List<Integer>> tableOriginal = new HashMap<Long, List<Integer>>();
        long hash = calculerHash(original, 0, tailleFenetre);
        for (int i = 0; i + tailleFenetre <= n; i++) {
            List<Integer> liste = tableOriginal.get(hash);
            if (liste == null) {
                liste = new ArrayList<Integer>();
                tableOriginal.put(hash, liste);
            }
            liste.add(i);
            if (i + tailleFenetre < n) {
                hash = faireGlisser(hash, original.charAt(i), original.charAt(i + tailleFenetre), poids);
            }
        }

        // Étape 2 : on glisse sur le texte suspect
        // "enCours" retient les passages qu'on est en train d'agrandir.
        // Clé = diagonale (positionOriginal - positionSuspect) : deux fenêtres
        // consécutives appartiennent au même passage si elles ont la même diagonale.
        Map<Integer, Passage> enCours = new HashMap<Integer, Passage>();
        hash = calculerHash(suspect, 0, tailleFenetre);

        for (int i = 0; i + tailleFenetre <= m; i++) {
            Map<Integer, Passage> nouveauEnCours = new HashMap<Integer, Passage>();
            List<Integer> candidats = tableOriginal.get(hash);

            if (candidats != null) {
                for (int j : candidats) {
                    // Étape 3 : vérification réelle (gestion des collisions)
                    if (memesCaracteres(original, j, suspect, i, tailleFenetre)) {
                        int diagonale = j - i;
                        Passage passage = enCours.get(diagonale);
                        if (passage != null) {
                            passage.setLongueur(passage.getLongueur() + 1); // on agrandit
                        } else {
                            passage = new Passage(j, i, tailleFenetre);     // nouveau passage
                            passages.add(passage);
                        }
                        nouveauEnCours.put(diagonale, passage);
                    } else {
                        nombreCollisions++;
                    }
                }
            }
            enCours = nouveauEnCours;

            if (i + tailleFenetre < m) {
                hash = faireGlisser(hash, suspect.charAt(i), suspect.charAt(i + tailleFenetre), poids);
            }
        }

        // On remplit le texte de chaque passage
        for (Passage p : passages) {
            p.setTexte(suspect.substring(p.getPositionSuspect(), p.getFinSuspect()));
        }
        return passages;
    }

    /**
     * Pourcentage du texte suspect couvert par les passages trouvés.
     * C'est un indicateur direct de "quelle part du texte est copiée".
     */
    public static double calculerCouverture(List<Passage> passages, int longueurSuspect) {
        if (longueurSuspect == 0) {
            return 0.0;
        }
        boolean[] couvert = new boolean[longueurSuspect];
        for (Passage p : passages) {
            for (int i = p.getPositionSuspect(); i < p.getFinSuspect(); i++) {
                couvert[i] = true;
            }
        }
        int nombreCouverts = 0;
        for (int i = 0; i < longueurSuspect; i++) {
            if (couvert[i]) {
                nombreCouverts++;
            }
        }
        return 100.0 * nombreCouverts / longueurSuspect;
    }
}
