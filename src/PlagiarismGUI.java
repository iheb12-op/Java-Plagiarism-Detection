import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;

/**
 * PlagiarismGUI.java
 * ------------------------------------------------------------
 * Interface graphique (Java Swing). Cette classe ne fait QUE de
 * l'affichage : les calculs sont délégués à EditDistance et RabinKarp.
 * ------------------------------------------------------------
 */
public class PlagiarismGUI extends JFrame {

    // Couleurs de l'interface
    private static final Color BLEU_FONCE = new Color(30, 58, 95);
    private static final Color GRIS_CLAIR = new Color(245, 247, 250);
    private static final Color SURLIGNAGE = new Color(255, 214, 102);

    // Zones de texte
    private JTextArea zoneOriginal;
    private JTextArea zoneSuspect;
    private JTextArea zoneDetails;

    // Paramètre : taille minimale d'un passage (fenêtre Rabin-Karp)
    private JSpinner choixFenetre;

    // Étiquettes des résultats
    private JLabel valeurDistance;
    private JLabel valeurSimilarite;
    private JLabel valeurPassages;
    private JLabel valeurCouverture;
    private JLabel valeurTempsEdit;
    private JLabel valeurTempsRabinKarp;
    private JLabel verdict;

    public PlagiarismGUI() {
        super("Plagiarism Detection System — Algorithmique avancée");
        choisirApparence();
        construireInterface();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 820);
        setMinimumSize(new Dimension(950, 700));
        setLocationRelativeTo(null); // centre la fenêtre
    }

    /** Essaie d'utiliser le thème "Nimbus" (plus moderne que le thème par défaut). */
    private void choisirApparence() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if (info.getName().equals("Nimbus")) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (Exception e) {
            // Si Nimbus n'est pas disponible, on garde le thème par défaut
        }
    }

    // ------------------------------------------------------------
    // Construction de la fenêtre
    // ------------------------------------------------------------

    private void construireInterface() {
        JPanel contenu = new JPanel(new BorderLayout(10, 10));
        contenu.setBackground(GRIS_CLAIR);
        contenu.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        contenu.add(creerEntete(), BorderLayout.NORTH);

        JPanel centre = new JPanel(new BorderLayout(10, 10));
        centre.setOpaque(false);
        centre.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        centre.add(creerZonesTexte(), BorderLayout.CENTER);
        centre.add(creerBarreCommandes(), BorderLayout.SOUTH);
        contenu.add(centre, BorderLayout.CENTER);

        contenu.add(creerPanneauResultats(), BorderLayout.SOUTH);
        setContentPane(contenu);
    }

    private JPanel creerEntete() {
        JPanel entete = new JPanel(new GridLayout(2, 1));
        entete.setBackground(BLEU_FONCE);
        entete.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel titre = new JLabel("Plagiarism Detection System");
        titre.setFont(new Font("SansSerif", Font.BOLD, 26));
        titre.setForeground(Color.WHITE);

        JLabel sousTitre = new JLabel("Distance d'édition (Levenshtein)  +  Rabin-Karp   |   Sujet 3 — Détection de plagiat");
        sousTitre.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sousTitre.setForeground(new Color(190, 205, 225));

        entete.add(titre);
        entete.add(sousTitre);
        return entete;
    }

    private JPanel creerZonesTexte() {
        zoneOriginal = new JTextArea();
        zoneSuspect = new JTextArea();

        JPanel deuxZones = new JPanel(new GridLayout(1, 2, 12, 0));
        deuxZones.setOpaque(false);
        deuxZones.add(creerPanneauTexte("Texte original", zoneOriginal));
        deuxZones.add(creerPanneauTexte("Texte suspect", zoneSuspect));
        return deuxZones;
    }

    /** Crée un panneau avec une zone de texte et un bouton "Charger un fichier". */
    private JPanel creerPanneauTexte(String titre, final JTextArea zone) {
        zone.setLineWrap(true);
        zone.setWrapStyleWord(true);
        zone.setFont(new Font("SansSerif", Font.PLAIN, 14));
        zone.setMargin(new java.awt.Insets(6, 8, 6, 8));

        JButton boutonCharger = new JButton("Charger un fichier TXT…");
        boutonCharger.addActionListener(e -> chargerFichier(zone));

        JPanel panneau = new JPanel(new BorderLayout(0, 6));
        panneau.setOpaque(false);
        panneau.setBorder(BorderFactory.createTitledBorder(titre));
        panneau.add(new JScrollPane(zone), BorderLayout.CENTER);
        panneau.add(boutonCharger, BorderLayout.SOUTH);
        return panneau;
    }

    private JPanel creerBarreCommandes() {
        JPanel barre = new JPanel();
        barre.setOpaque(false);

        barre.add(new JLabel("Taille minimale d'un passage (Rabin-Karp) :"));
        choixFenetre = new JSpinner(new SpinnerNumberModel(20, 5, 200, 1));
        barre.add(choixFenetre);
        barre.add(new JLabel("caractères      "));

        JButton boutonComparer = new JButton("▶  Comparer les documents");
        boutonComparer.setFont(new Font("SansSerif", Font.BOLD, 14));
        boutonComparer.setBackground(new Color(46, 125, 50));
        boutonComparer.setForeground(Color.WHITE);
        boutonComparer.addActionListener(e -> comparer());
        barre.add(boutonComparer);

        JButton boutonEffacer = new JButton("Effacer / Réinitialiser");
        boutonEffacer.addActionListener(e -> reinitialiser());
        barre.add(boutonEffacer);
        return barre;
    }

    private JPanel creerPanneauResultats() {
        JPanel panneau = new JPanel(new BorderLayout(0, 8));
        panneau.setOpaque(false);
        panneau.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 12, 0, 12),
                BorderFactory.createTitledBorder("Résultats")));

        // Bandeau de verdict
        verdict = new JLabel("Chargez ou collez deux textes, puis cliquez sur « Comparer ».", JLabel.CENTER);
        verdict.setFont(new Font("SansSerif", Font.BOLD, 16));
        verdict.setOpaque(true);
        verdict.setBackground(Color.WHITE);
        verdict.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panneau.add(verdict, BorderLayout.NORTH);

        // Six "cartes" de résultats
        JPanel cartes = new JPanel(new GridLayout(2, 3, 8, 8));
        cartes.setOpaque(false);
        valeurDistance = new JLabel("—", JLabel.CENTER);
        valeurSimilarite = new JLabel("—", JLabel.CENTER);
        valeurPassages = new JLabel("—", JLabel.CENTER);
        valeurCouverture = new JLabel("—", JLabel.CENTER);
        valeurTempsEdit = new JLabel("—", JLabel.CENTER);
        valeurTempsRabinKarp = new JLabel("—", JLabel.CENTER);
        cartes.add(creerCarte("Distance d'édition", valeurDistance));
        cartes.add(creerCarte("Similarité (Levenshtein)", valeurSimilarite));
        cartes.add(creerCarte("Temps Edit Distance", valeurTempsEdit));
        cartes.add(creerCarte("Passages communs (Rabin-Karp)", valeurPassages));
        cartes.add(creerCarte("Part du texte suspect copiée", valeurCouverture));
        cartes.add(creerCarte("Temps Rabin-Karp", valeurTempsRabinKarp));
        panneau.add(cartes, BorderLayout.CENTER);

        // Liste détaillée des passages
        zoneDetails = new JTextArea(6, 40);
        zoneDetails.setEditable(false);
        zoneDetails.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane defilement = new JScrollPane(zoneDetails);
        defilement.setPreferredSize(new Dimension(100, 130));
        panneau.add(defilement, BorderLayout.SOUTH);
        return panneau;
    }

    private JPanel creerCarte(String titre, JLabel valeur) {
        JPanel carte = new JPanel(new BorderLayout());
        carte.setBackground(Color.WHITE);
        carte.setBorder(BorderFactory.createLineBorder(new Color(215, 220, 228)));
        JLabel etiquette = new JLabel(titre, JLabel.CENTER);
        etiquette.setForeground(new Color(95, 105, 120));
        etiquette.setFont(new Font("SansSerif", Font.PLAIN, 12));
        valeur.setFont(new Font("SansSerif", Font.BOLD, 20));
        valeur.setForeground(BLEU_FONCE);
        carte.add(etiquette, BorderLayout.NORTH);
        carte.add(valeur, BorderLayout.CENTER);
        return carte;
    }

    // ------------------------------------------------------------
    // Actions des boutons
    // ------------------------------------------------------------

    /** Ouvre une boîte de dialogue pour choisir un fichier TXT. */
    private void chargerFichier(JTextArea zone) {
        JFileChooser selecteur = new JFileChooser(new File("tests"));
        selecteur.setFileFilter(new FileNameExtensionFilter("Fichiers texte (*.txt)", "txt"));
        if (selecteur.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                zone.setText(TextProcessor.lireFichier(selecteur.getSelectedFile()));
                zone.setCaretPosition(0);
            } catch (IOException erreur) {
                JOptionPane.showMessageDialog(this, "Impossible de lire le fichier :\n" + erreur.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /** Lance la comparaison des deux textes avec les deux algorithmes. */
    private void comparer() {
        String texteOriginal = zoneOriginal.getText();
        String texteSuspect = zoneSuspect.getText();
        if (texteOriginal.trim().isEmpty() || texteSuspect.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez renseigner les deux textes avant de comparer.",
                    "Textes manquants", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int tailleFenetre = (Integer) choixFenetre.getValue();
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        // --- Algorithme 1 : distance d'édition ---
        String originalCompact = TextProcessor.normaliserEtCompacter(texteOriginal);
        String suspectCompact = TextProcessor.normaliserEtCompacter(texteSuspect);
        long debut = System.nanoTime();
        int distance = EditDistance.calculer(originalCompact, suspectCompact);
        double tempsEditMs = (System.nanoTime() - debut) / 1_000_000.0;
        double similarite = EditDistance.calculerSimilarite(distance,
                originalCompact.length(), suspectCompact.length());

        // --- Algorithme 2 : Rabin-Karp ---
        String originalNorm = TextProcessor.normaliser(texteOriginal);
        String suspectNorm = TextProcessor.normaliser(texteSuspect);
        RabinKarp rabinKarp = new RabinKarp();
        debut = System.nanoTime();
        List<Passage> passages = rabinKarp.trouverPassagesCommuns(originalNorm, suspectNorm, tailleFenetre);
        double tempsRkMs = (System.nanoTime() - debut) / 1_000_000.0;
        double couverture = RabinKarp.calculerCouverture(passages, suspectNorm.length());

        afficherResultats(distance, similarite, tempsEditMs, passages, couverture, tempsRkMs, tailleFenetre,
                rabinKarp.getNombreCollisions());
        surlignerPassages(passages);
        setCursor(Cursor.getDefaultCursor());
    }

    private void afficherResultats(int distance, double similarite, double tempsEditMs,
                                   List<Passage> passages, double couverture, double tempsRkMs,
                                   int tailleFenetre, int collisions) {
        valeurDistance.setText(String.valueOf(distance));
        valeurSimilarite.setText(formater(similarite) + " %");
        valeurTempsEdit.setText(formater(tempsEditMs) + " ms");
        valeurPassages.setText(String.valueOf(passages.size()));
        valeurCouverture.setText(formater(couverture) + " %");
        valeurTempsRabinKarp.setText(formater(tempsRkMs) + " ms");

        // Verdict simple, basé sur deux seuils (voir README)
        if (couverture >= 60 || similarite >= 85) {
            verdict.setText("Plagiat probable : une grande partie du texte est identique ou très proche.");
            verdict.setBackground(new Color(255, 205, 210));
        } else if (couverture >= 20 || similarite >= 60) {
            verdict.setText("Similarité suspecte : des passages identiques ont été trouvés.");
            verdict.setBackground(new Color(255, 236, 179));
        } else {
            verdict.setText("Peu de similarité : pas d'indice fort de plagiat.");
            verdict.setBackground(new Color(200, 230, 201));
        }

        StringBuilder details = new StringBuilder();
        details.append("Fenêtre Rabin-Karp : ").append(tailleFenetre).append(" caractères | ");
        details.append("fausses alertes de hash (collisions) détectées : ").append(collisions).append("\n");
        if (passages.isEmpty()) {
            details.append("Aucun passage commun de ").append(tailleFenetre).append(" caractères ou plus.\n");
        }
        int numero = 1;
        for (Passage p : passages) {
            String extrait = p.getTexte().replace('\n', ' ');
            if (extrait.length() > 90) {
                extrait = extrait.substring(0, 90) + "…";
            }
            details.append(String.format("#%d  original[%d..%d]  suspect[%d..%d]  (%d car.)  \"%s\"%n",
                    numero, p.getPositionOriginal(), p.getFinOriginal() - 1,
                    p.getPositionSuspect(), p.getFinSuspect() - 1, p.getLongueur(), extrait));
            numero++;
        }
        zoneDetails.setText(details.toString());
        zoneDetails.setCaretPosition(0);
    }

    /** Surligne en jaune les passages communs dans les deux zones de texte. */
    private void surlignerPassages(List<Passage> passages) {
        effacerSurlignage();
        try {
            Highlighter surligneurOriginal = zoneOriginal.getHighlighter();
            Highlighter surligneurSuspect = zoneSuspect.getHighlighter();
            DefaultHighlighter.DefaultHighlightPainter peintre =
                    new DefaultHighlighter.DefaultHighlightPainter(SURLIGNAGE);
            for (Passage p : passages) {
                surligneurOriginal.addHighlight(p.getPositionOriginal(), p.getFinOriginal(), peintre);
                surligneurSuspect.addHighlight(p.getPositionSuspect(), p.getFinSuspect(), peintre);
            }
        } catch (BadLocationException erreur) {
            // Ne devrait pas arriver : les positions viennent du même texte
        }
    }

    private void effacerSurlignage() {
        zoneOriginal.getHighlighter().removeAllHighlights();
        zoneSuspect.getHighlighter().removeAllHighlights();
    }

    /** Remet l'application à zéro. */
    private void reinitialiser() {
        zoneOriginal.setText("");
        zoneSuspect.setText("");
        zoneDetails.setText("");
        effacerSurlignage();
        valeurDistance.setText("—");
        valeurSimilarite.setText("—");
        valeurPassages.setText("—");
        valeurCouverture.setText("—");
        valeurTempsEdit.setText("—");
        valeurTempsRabinKarp.setText("—");
        verdict.setText("Chargez ou collez deux textes, puis cliquez sur « Comparer ».");
        verdict.setBackground(Color.WHITE);
        choixFenetre.setValue(20);
    }

    private String formater(double valeur) {
        return String.format(Locale.FRANCE, "%.2f", valeur);
    }
}
