import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * EvaluationCorpus.java
 * ------------------------------------------------------------
 * Évalue la DÉTECTION sur le corpus de tests/corpus/ (plagiats
 * volontaires + textes non plagiés), dont la "vérité terrain"
 * est écrite dans tests/corpus/verite_terrain.csv.
 *
 * Trois détecteurs sont comparés (chacun donne un SCORE en %) :
 *  1. Levenshtein  : score = similarité d'édition
 *  2. Rabin-Karp   : score = couverture du texte suspect par des passages
 *                    communs d'au moins k = 20 caractères
 *  3. KMP (phrases): score = part du texte suspect formée de phrases
 *                    retrouvées telles quelles dans l'original (recherche KMP)
 * Un détecteur déclare "plagiat" si son score >= un SEUIL (fixé à
 * l'avance : 60 % pour Levenshtein, 20 % pour les deux autres).
 * Une 4e règle, "Combiné", déclare plagiat si Levenshtein OU Rabin-Karp le déclare.
 *
 * Mesures : taux de détection (plagiats trouvés / plagiats réels),
 * taux de faux positifs (non-plagiats déclarés plagiats), précision,
 * exactitude, temps de calcul moyen par paire.
 * Résultats -> results/detection_*.csv
 * Lancer : java -cp out EvaluationCorpus
 * ------------------------------------------------------------
 */
public class EvaluationCorpus {

    private static final String DOSSIER = "tests/corpus/";
    private static final int FENETRE = 20;
    private static final double SEUIL_LEVENSHTEIN = 60.0;
    private static final double SEUIL_COUVERTURE = 20.0;
    private static final int NB_REPETITIONS = 3;
    private static final String[] METHODES = {"Levenshtein", "Rabin-Karp", "KMP (phrases)", "Combine"};

    // Données d'une paire (original, suspect)
    private static class Paire {
        String original, suspect, type;
        boolean plagiat;
        String texteOriginal, texteSuspect;
        double scoreLev, scoreRk, scoreKmp;
        int nbPassages;
        double tempsLev, tempsRk, tempsKmp;
    }

    /** Score KMP : % du texte suspect couvert par des phrases retrouvées dans l'original. */
    private static double scoreKmp(String original, String suspect) {
        String o = TextProcessor.normaliserEtCompacter(original);
        String s = TextProcessor.normaliserEtCompacter(suspect);
        if (s.isEmpty()) {
            return 0.0;
        }
        int caracteresCouverts = 0;
        for (String morceau : s.split("[.!?;:]")) {
            String phrase = morceau.trim();
            if (phrase.length() >= 20 && !KMP.rechercher(o, phrase).isEmpty()) {
                caracteresCouverts += phrase.length();
            }
        }
        return 100.0 * caracteresCouverts / s.length();
    }

    private static double mediane(double[] valeurs) {
        double[] copie = valeurs.clone();
        Arrays.sort(copie);
        return copie[copie.length / 2];
    }

    private static void calculer(Paire p, int fenetre, boolean mesurerTemps) {
        String originalCompact = TextProcessor.normaliserEtCompacter(p.texteOriginal);
        String suspectCompact = TextProcessor.normaliserEtCompacter(p.texteSuspect);
        String originalNorm = TextProcessor.normaliser(p.texteOriginal);
        String suspectNorm = TextProcessor.normaliser(p.texteSuspect);
        int repetitions = mesurerTemps ? NB_REPETITIONS : 1;
        double[] tLev = new double[repetitions], tRk = new double[repetitions], tKmp = new double[repetitions];

        for (int r = 0; r < repetitions; r++) {
            long debut = System.nanoTime();
            int distance = EditDistance.calculer(originalCompact, suspectCompact);
            tLev[r] = (System.nanoTime() - debut) / 1_000_000.0;
            p.scoreLev = EditDistance.calculerSimilarite(distance, originalCompact.length(), suspectCompact.length());

            debut = System.nanoTime();
            List<Passage> passages = new RabinKarp().trouverPassagesCommuns(originalNorm, suspectNorm, fenetre);
            tRk[r] = (System.nanoTime() - debut) / 1_000_000.0;
            p.scoreRk = RabinKarp.calculerCouverture(passages, suspectNorm.length());
            p.nbPassages = passages.size();

            debut = System.nanoTime();
            p.scoreKmp = scoreKmp(p.texteOriginal, p.texteSuspect);
            tKmp[r] = (System.nanoTime() - debut) / 1_000_000.0;
        }
        p.tempsLev = mediane(tLev);
        p.tempsRk = mediane(tRk);
        p.tempsKmp = mediane(tKmp);
    }

    private static double score(Paire p, int methode) {
        if (methode == 0) return p.scoreLev;
        if (methode == 1) return p.scoreRk;
        return p.scoreKmp;
    }

    private static boolean decision(Paire p, int methode) {
        if (methode == 0) return p.scoreLev >= SEUIL_LEVENSHTEIN;
        if (methode == 1) return p.scoreRk >= SEUIL_COUVERTURE;
        if (methode == 2) return p.scoreKmp >= SEUIL_COUVERTURE;
        return p.scoreLev >= SEUIL_LEVENSHTEIN || p.scoreRk >= SEUIL_COUVERTURE;
    }

    private static List<Paire> lireCorpus() throws IOException {
        List<Paire> paires = new ArrayList<Paire>();
        String contenu = TextProcessor.lireFichier(new File(DOSSIER + "verite_terrain.csv"));
        String[] lignes = contenu.split("\r?\n");
        for (int i = 1; i < lignes.length; i++) { // ligne 0 = en-tête
            if (lignes[i].trim().isEmpty()) continue;
            String[] champs = lignes[i].split(",");
            Paire p = new Paire();
            p.original = champs[0];
            p.suspect = champs[1];
            p.type = champs[2];
            p.plagiat = champs[3].trim().equals("1");
            p.texteOriginal = TextProcessor.lireFichier(new File(DOSSIER + p.original));
            p.texteSuspect = TextProcessor.lireFichier(new File(DOSSIER + p.suspect));
            paires.add(p);
        }
        return paires;
    }

    public static void main(String[] args) throws IOException {
        List<Paire> paires = lireCorpus();
        new File("results").mkdirs();
        int nbPlagiats = 0;
        for (Paire p : paires) if (p.plagiat) nbPlagiats++;
        System.out.println("Corpus : " + paires.size() + " paires (" + nbPlagiats + " plagiats, "
                + (paires.size() - nbPlagiats) + " non plagiés)");

        // Échauffement puis calcul chronométré
        for (Paire p : paires) calculer(p, FENETRE, false);
        for (Paire p : paires) calculer(p, FENETRE, true);

        // --- 1. Détail par paire ---
        PrintWriter detail = new PrintWriter(new FileWriter("results/detection_paires.csv"));
        detail.println("original,suspect,type,plagiat,sim_levenshtein,couverture_rk,nb_passages_rk,couverture_kmp,"
                + "temps_lev_ms,temps_rk_ms,temps_kmp_ms");
        for (Paire p : paires) {
            detail.println(String.format(Locale.US, "%s,%s,%s,%d,%.2f,%.2f,%d,%.2f,%.4f,%.4f,%.4f",
                    p.original, p.suspect, p.type, p.plagiat ? 1 : 0, p.scoreLev, p.scoreRk, p.nbPassages,
                    p.scoreKmp, p.tempsLev, p.tempsRk, p.tempsKmp));
        }
        detail.close();

        // --- 2. Résumé global par méthode ---
        PrintWriter global = new PrintWriter(new FileWriter("results/detection_globale.csv"));
        global.println("methode,vrais_positifs,faux_negatifs,faux_positifs,vrais_negatifs,taux_detection_pct,"
                + "taux_faux_positifs_pct,precision_pct,exactitude_pct,temps_moyen_ms");
        System.out.println();
        System.out.println(String.format("%-14s %6s %6s %6s %6s  %9s %9s %9s %9s", "Methode", "VP", "FN", "FP", "VN",
                "Detection", "FauxPos", "Precision", "Exactitude"));
        for (int m = 0; m < METHODES.length; m++) {
            int vp = 0, fn = 0, fp = 0, vn = 0;
            double somme = 0;
            for (Paire p : paires) {
                boolean detecte = decision(p, m);
                if (p.plagiat && detecte) vp++;
                else if (p.plagiat) fn++;
                else if (detecte) fp++;
                else vn++;
                somme += (m == 0 ? p.tempsLev : m == 1 ? p.tempsRk : m == 2 ? p.tempsKmp : p.tempsLev + p.tempsRk);
            }
            double detection = 100.0 * vp / (vp + fn);
            double fauxPositifs = 100.0 * fp / (fp + vn);
            double precision = (vp + fp) == 0 ? 0 : 100.0 * vp / (vp + fp);
            double exactitude = 100.0 * (vp + vn) / paires.size();
            global.println(String.format(Locale.US, "%s,%d,%d,%d,%d,%.2f,%.2f,%.2f,%.2f,%.4f", METHODES[m], vp, fn, fp, vn,
                    detection, fauxPositifs, precision, exactitude, somme / paires.size()));
            System.out.println(String.format(Locale.US, "%-14s %6d %6d %6d %6d  %8.1f%% %8.1f%% %8.1f%% %8.1f%%",
                    METHODES[m], vp, fn, fp, vn, detection, fauxPositifs, precision, exactitude));
        }
        global.close();

        // --- 3. Taux de détection par type de plagiat ---
        String[] types = {"copie", "ajout", "partielle", "reordonne", "synonymes", "reformulation",
                "independant_meme_sujet", "sujet_different"};
        PrintWriter parType = new PrintWriter(new FileWriter("results/detection_par_type.csv"));
        parType.println("type,plagiat,nb_paires,methode,nb_declarees_plagiat,taux_pct,score_moyen_pct");
        System.out.println();
        System.out.println("Taux de paires declarees plagiat, par type (plagiat = detection ; non plagie = faux positif) :");
        for (String type : types) {
            for (int m = 0; m < METHODES.length; m++) {
                int nb = 0, declarees = 0;
                double sommeScores = 0;
                boolean estPlagiat = false;
                for (Paire p : paires) {
                    if (!p.type.equals(type)) continue;
                    nb++;
                    estPlagiat = p.plagiat;
                    if (decision(p, m)) declarees++;
                    if (m < 3) sommeScores += score(p, m);
                }
                parType.println(String.format(Locale.US, "%s,%d,%d,%s,%d,%.2f,%.2f", type, estPlagiat ? 1 : 0, nb,
                        METHODES[m], declarees, 100.0 * declarees / nb, m < 3 ? sommeScores / nb : 0.0));
            }
        }
        parType.close();

        // --- 4. Variation du seuil (courbe détection / faux positifs) ---
        PrintWriter seuils = new PrintWriter(new FileWriter("results/detection_seuils.csv"));
        seuils.println("methode,seuil_pct,taux_detection_pct,taux_faux_positifs_pct");
        for (int m = 0; m < 3; m++) {
            for (int seuil = 5; seuil <= 100; seuil += 5) {
                int vp = 0, np = 0, fp = 0, nn = 0;
                for (Paire p : paires) {
                    boolean detecte = score(p, m) >= seuil;
                    if (p.plagiat) { np++; if (detecte) vp++; } else { nn++; if (detecte) fp++; }
                }
                seuils.println(String.format(Locale.US, "%s,%d,%.2f,%.2f", METHODES[m], seuil, 100.0 * vp / np, 100.0 * fp / nn));
            }
        }
        seuils.close();

        // --- 5. Influence de la taille de fenêtre k de Rabin-Karp (seuil couverture = 20 %) ---
        int[] fenetres = {8, 10, 15, 20, 30, 40};
        PrintWriter fen = new PrintWriter(new FileWriter("results/detection_fenetre.csv"));
        fen.println("fenetre_k,taux_detection_pct,taux_faux_positifs_pct,temps_moyen_ms");
        System.out.println();
        System.out.println("Influence de la fenetre k (Rabin-Karp, seuil de couverture 20 %) :");
        for (int k : fenetres) {
            int vp = 0, np = 0, fp = 0, nn = 0;
            double somme = 0;
            for (Paire p : paires) {
                long debut = System.nanoTime();
                List<Passage> passages = new RabinKarp().trouverPassagesCommuns(
                        TextProcessor.normaliser(p.texteOriginal), TextProcessor.normaliser(p.texteSuspect), k);
                somme += (System.nanoTime() - debut) / 1_000_000.0;
                double couverture = RabinKarp.calculerCouverture(passages, p.texteSuspect.length());
                boolean detecte = couverture >= SEUIL_COUVERTURE;
                if (p.plagiat) { np++; if (detecte) vp++; } else { nn++; if (detecte) fp++; }
            }
            fen.println(String.format(Locale.US, "%d,%.2f,%.2f,%.4f", k, 100.0 * vp / np, 100.0 * fp / nn, somme / paires.size()));
            System.out.println(String.format(Locale.US, "  k = %2d : detection %.1f %%, faux positifs %.1f %%", k,
                    100.0 * vp / np, 100.0 * fp / nn));
        }
        fen.close();
        System.out.println();
        System.out.println("Resultats ecrits dans results/detection_*.csv");
    }
}
