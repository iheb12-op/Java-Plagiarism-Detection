import javax.swing.SwingUtilities;

/**
 * Main.java
 * ------------------------------------------------------------
 * Point d'entrée de l'application : ouvre la fenêtre graphique.
 * ------------------------------------------------------------
 */
public class Main {
    public static void main(String[] args) {
        // Les fenêtres Swing doivent être créées dans le "thread graphique"
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                PlagiarismGUI fenetre = new PlagiarismGUI();
                fenetre.setVisible(true);
            }
        });
    }
}
