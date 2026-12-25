/**
 * Passage.java
 * ------------------------------------------------------------
 * Représente UN passage identique trouvé dans les deux textes.
 * C'est une simple "boîte" qui contient des informations :
 *   - où commence le passage dans le texte original
 *   - où commence le passage dans le texte suspect
 *   - sa longueur (en caractères)
 *   - le texte du passage lui-même
 * ------------------------------------------------------------
 */
public class Passage {

    private final int positionOriginal; // position de départ dans le texte original
    private final int positionSuspect;  // position de départ dans le texte suspect
    private int longueur;               // nombre de caractères du passage
    private String texte;               // contenu du passage

    public Passage(int positionOriginal, int positionSuspect, int longueur) {
        this.positionOriginal = positionOriginal;
        this.positionSuspect = positionSuspect;
        this.longueur = longueur;
        this.texte = "";
    }

    public int getPositionOriginal() { return positionOriginal; }
    public int getPositionSuspect()  { return positionSuspect; }
    public int getLongueur()         { return longueur; }
    public String getTexte()         { return texte; }

    public void setLongueur(int longueur) { this.longueur = longueur; }
    public void setTexte(String texte)    { this.texte = texte; }

    /** Position de fin (exclue) dans le texte original. */
    public int getFinOriginal() { return positionOriginal + longueur; }

    /** Position de fin (exclue) dans le texte suspect. */
    public int getFinSuspect() { return positionSuspect + longueur; }
}
