"""
generer_corpus.py
Génère le petit corpus de test avec PLAGIATS VOLONTAIRES (tests/corpus/).
Reproductible : graine fixe, dictionnaire de synonymes fixe.
Usage : python3 scripts/generer_corpus.py
Les textes ORIGINAUX et INDÉPENDANTS sont écrits à la main ci-dessous ;
les plagiats sont fabriqués automatiquement à partir des originaux.
"""
import csv
import os
import random
import re

DOSSIER = os.path.join("tests", "corpus")

ORIGINAUX = [
"La programmation dynamique est une méthode qui permet de résoudre un problème complexe en le découpant en sous-problèmes plus simples. Chaque sous-problème est résolu une seule fois, puis son résultat est conservé dans un tableau pour être réutilisé. Cette technique évite de répéter les mêmes calculs et réduit fortement le temps d'exécution. Le calcul de la suite de Fibonacci est un exemple classique, car chaque terme dépend des deux termes précédents. Le problème du sac à dos et la recherche du plus court chemin utilisent aussi cette idée. Pour appliquer la méthode, il faut d'abord trouver une relation de récurrence, puis choisir l'ordre dans lequel remplir le tableau. Enfin, on lit la solution finale dans la dernière case. La programmation dynamique est très importante en algorithmique, car elle transforme beaucoup de problèmes exponentiels en problèmes polynomiaux.",
"Le protocole TCP assure une communication fiable entre deux machines connectées à un réseau. Avant d'échanger des données, le client et le serveur établissent une connexion grâce à une procédure en trois étapes appelée poignée de main. Chaque segment envoyé est numéroté, ce qui permet au récepteur de remettre les données dans le bon ordre. Lorsqu'un segment n'est pas confirmé dans un délai donné, l'émetteur le retransmet automatiquement. Le protocole contrôle aussi le débit grâce à une fenêtre glissante, afin de ne pas saturer le récepteur. En cas de congestion du réseau, la vitesse d'émission est réduite puis augmentée progressivement. Ces mécanismes expliquent pourquoi TCP est utilisé pour le web, le courrier électronique et le transfert de fichiers.",
"Le chiffrement symétrique utilise la même clé pour chiffrer et pour déchiffrer un message. Il est très rapide, ce qui le rend adapté aux grandes quantités de données, mais il pose le problème de l'échange sécurisé de la clé. Le chiffrement asymétrique résout cette difficulté grâce à deux clés différentes, une clé publique que tout le monde peut connaître et une clé privée gardée secrète. Un message chiffré avec la clé publique ne peut être lu qu'avec la clé privée correspondante. En pratique, les systèmes modernes combinent les deux approches : la cryptographie asymétrique sert à échanger une clé de session, puis le chiffrement symétrique protège la suite de la communication. C'est le principe utilisé par le protocole TLS lors d'une connexion sécurisée à un site web.",
"La mémoire cache est une mémoire très rapide située entre le processeur et la mémoire principale. Elle conserve les données et les instructions utilisées récemment afin de réduire le temps d'accès. Lorsque le processeur trouve l'information dans le cache, on parle de succès, sinon on parle d'échec et la donnée doit être chargée depuis la mémoire principale. Le principe de localité explique l'efficacité du cache : un programme a tendance à réutiliser les mêmes données et à accéder à des adresses voisines. Les processeurs modernes possèdent plusieurs niveaux de cache, appelés L1, L2 et L3, dont la taille augmente mais dont la vitesse diminue. Une bonne organisation des boucles dans un programme peut donc améliorer nettement ses performances.",
"L'ordonnancement est la tâche du système d'exploitation qui décide quel processus doit s'exécuter sur le processeur à un instant donné. Comme plusieurs processus sont prêts en même temps, le système doit choisir un ordre d'exécution équitable et efficace. L'algorithme du premier arrivé, premier servi est simple mais peut faire attendre longtemps les petits processus. L'algorithme du tourniquet donne à chaque processus un quantum de temps, puis passe au suivant, ce qui améliore la réactivité du système. D'autres algorithmes utilisent des priorités, avec le risque de famine pour les processus de faible priorité. Pour évaluer un algorithme, on mesure notamment le temps d'attente moyen et le temps de réponse des processus.",
]

INDEPENDANTS = [
"Quand un problème contient des sous-problèmes identiques qui reviennent souvent, il serait absurde de les recalculer à chaque fois. L'idée consiste à mémoriser les valeurs déjà obtenues dans une table. Ainsi, au lieu d'un nombre exponentiel d'opérations, on se contente d'un nombre polynomial. Un étudiant rencontre cette notion en étudiant la distance entre deux mots ou le rendu de monnaie. La difficulté principale est d'écrire correctement la formule qui relie une case du tableau à ses voisines. Une fois cette formule trouvée, deux boucles imbriquées suffisent souvent à remplir toute la structure et à obtenir la réponse recherchée.",
"Sur Internet, les paquets peuvent se perdre, arriver en désordre ou être dupliqués. TCP corrige ces défauts à la place de l'application. Il commence par ouvrir une session entre les deux extrémités, puis il surveille chaque octet transmis grâce à des accusés de réception. Si une confirmation tarde trop, la donnée est renvoyée. L'émetteur adapte également sa cadence à la capacité du destinataire et à l'état du chemin emprunté. Cette fiabilité a un coût en latence, ce qui explique que certaines applications temps réel préfèrent le protocole UDP, plus léger mais sans garantie de livraison.",
"Protéger la confidentialité d'une information revient à la rendre illisible pour toute personne non autorisée. Avec un algorithme à clé partagée comme AES, l'expéditeur et le destinataire doivent posséder le même secret, ce qui complique la distribution. Les algorithmes à clé publique, comme RSA, évitent cet écueil : chacun publie une clé de chiffrement et conserve une clé de déchiffrement. Comme ces calculs sont lents, on les réserve à l'établissement d'un secret commun, et l'essentiel des données circule ensuite chiffré par un algorithme rapide. Cette architecture hybride se retrouve dans la plupart des navigateurs.",
"Un processeur exécute des milliards d'opérations par seconde, mais la mémoire vive ne peut pas suivre ce rythme. Pour masquer cet écart, les constructeurs placent près des cœurs de petites zones de stockage ultra rapides. Quand une donnée demandée s'y trouve déjà, la lecture est presque instantanée ; dans le cas contraire, le processeur attend. Les programmes qui parcourent un tableau case après case profitent bien de ce mécanisme, alors que des accès dispersés le rendent inutile. C'est pourquoi l'ordre des boucles imbriquées peut changer le temps de calcul d'un facteur important.",
"Sur une machine qui n'a qu'un seul cœur, des dizaines de programmes semblent tourner en parallèle alors qu'un seul s'exécute réellement à chaque instant. Le noyau alterne très vite entre eux, en suivant une politique de choix appelée ordonnancement. Une politique naïve traite les tâches dans l'ordre de leur apparition, mais un long calcul bloque alors toutes les autres. En découpant le temps en petites tranches et en servant chaque tâche à tour de rôle, on rend l'ensemble plus fluide pour l'utilisateur. Les systèmes temps réel, eux, imposent des échéances strictes que l'ordonnanceur doit absolument respecter.",
]

SYNONYMES = {
 "méthode":"technique","permet":"autorise","résoudre":"traiter","problème":"cas","problèmes":"cas","complexe":"compliqué",
 "simples":"faciles","chaque":"tout","résolu":"traité","seule":"unique","résultat":"valeur","conservé":"gardé","tableau":"table",
 "réutilisé":"réemployé","technique":"procédé","évite":"empêche","répéter":"refaire","mêmes":"identiques","calculs":"opérations",
 "réduit":"diminue","fortement":"nettement","temps":"durée","exécution":"traitement","exemple":"cas","classique":"traditionnel",
 "terme":"élément","termes":"éléments","dépend":"repose","précédents":"antérieurs","utilisent":"emploient","aussi":"également",
 "idée":"principe","appliquer":"employer","trouver":"déterminer","choisir":"fixer","ordre":"séquence","remplir":"compléter",
 "enfin":"finalement","lit":"récupère","solution":"réponse","finale":"définitive","dernière":"ultime","case":"cellule",
 "importante":"essentielle","transforme":"convertit","beaucoup":"nombre","assure":"garantit","fiable":"sûre",
 "communication":"échange","machines":"ordinateurs","connectées":"reliées","données":"informations","établissent":"créent",
 "connexion":"liaison","procédure":"séquence","étapes":"phases","appelée":"nommée","appelés":"nommés","segment":"bloc",
 "envoyé":"transmis","numéroté":"indexé","récepteur":"destinataire","remettre":"replacer","bon":"juste","confirmé":"acquitté",
 "délai":"intervalle","donné":"fixé","émetteur":"expéditeur","retransmet":"renvoie","automatiquement":"d'office",
 "contrôle":"régule","débit":"flux","saturer":"surcharger","congestion":"engorgement","vitesse":"rythme","réduite":"diminuée",
 "augmentée":"accrue","progressivement":"graduellement","mécanismes":"dispositifs","expliquent":"justifient","utilisé":"employé",
 "courrier":"message","transfert":"envoi","chiffrement":"cryptage","utilise":"emploie","même":"identique","clé":"clef",
 "clés":"clefs","chiffrer":"crypter","déchiffrer":"décrypter","message":"texte","rapide":"efficace","grandes":"vastes",
 "quantités":"volumes","adapté":"approprié","pose":"soulève","échange":"transfert","sécurisé":"protégé","résout":"règle",
 "difficulté":"obstacle","différentes":"distinctes","connaître":"consulter","gardée":"conservée","secrète":"confidentielle",
 "lu":"consulté","correspondante":"associée","pratique":"réalité","modernes":"actuels","systèmes":"dispositifs",
 "combinent":"associent","approches":"méthodes","protège":"sécurise","suite":"reste","principe":"fondement","très":"fort",
 "située":"placée","principale":"centrale","conserve":"garde","instructions":"commandes","utilisées":"employées",
 "récemment":"dernièrement","réduire":"diminuer","accès":"consultation","trouve":"repère","information":"donnée",
 "succès":"réussite","échec":"défaut","chargée":"copiée","localité":"proximité","explique":"justifie","efficacité":"performance",
 "programme":"logiciel","tendance":"propension","réutiliser":"réemployer","accéder":"atteindre","adresses":"emplacements",
 "voisines":"proches","possèdent":"disposent de","niveaux":"étages","taille":"capacité","augmente":"croît","diminue":"baisse",
 "organisation":"disposition","boucles":"itérations","améliorer":"accroître","performances":"rendements",
 "ordonnancement":"planification","tâche":"mission","décide":"détermine","processus":"tâche","exécuter":"tourner",
 "instant":"moment","prêts":"disponibles","équitable":"juste","efficace":"performant","algorithme":"procédé","simple":"élémentaire",
 "attendre":"patienter","longtemps":"durablement","petits":"courts","donne":"accorde","quantum":"quota","passe":"bascule",
 "améliore":"accroît","autres":"divers","priorités":"préférences","risque":"danger","famine":"privation","faible":"basse",
 "évaluer":"jauger","mesure":"calcule","notamment":"surtout","plusieurs":"divers","afin":"pour","donc":"ainsi",
}

def decouper_phrases(texte):
    return [p.strip() + "." for p in texte.strip().rstrip(".").split(". ")]

def synonymes(texte, stats=None):
    def remplace(m):
        mot = m.group(0)
        cle = mot.lower()
        if cle in SYNONYMES:
            nouveau = SYNONYMES[cle]
            if stats is not None:
                stats[0] += 1
            return nouveau.capitalize() if mot[0].isupper() else nouveau
        return mot
    return re.sub(r"[A-Za-zÀ-ÿ]+", remplace, texte)

def compter_mots(t):
    return len(re.findall(r"[A-Za-zÀ-ÿ]+", t))

def reordonner(texte, graine):
    phrases = decouper_phrases(texte)
    random.Random(graine).shuffle(phrases)
    return " ".join(phrases)

def partielle(orig, indep):
    po, pi = decouper_phrases(orig), decouper_phrases(indep)
    sortie, k = [], 0
    for i, p in enumerate(po):
        if i % 2 == 0:
            sortie.append(p)
        else:
            sortie.append(pi[k % len(pi)]); k += 1
    return " ".join(sortie)

def ajout(orig, indep_avant, indep_apres):
    return decouper_phrases(indep_avant)[0] + " " + orig + " " + decouper_phrases(indep_apres)[1]

def reformulation(orig, graine):
    mots = synonymes(orig).split(" ")
    mots = [m for i, m in enumerate(mots) if i % 4 != 3]   # supprime 1 mot sur 4
    return reordonner(" ".join(mots), graine)

def ecrire(nom, texte):
    with open(os.path.join(DOSSIER, nom), "w", encoding="utf-8") as f:
        f.write(texte.strip() + "\n")

os.makedirs(DOSSIER, exist_ok=True)
lignes = []   # (original, suspect, type, plagiat)
print("Mots modifiés par le dictionnaire de synonymes :")
for i, (o, ind) in enumerate(zip(ORIGINAUX, INDEPENDANTS), start=1):
    ecrire(f"original_{i}.txt", o)
    ecrire(f"independant_{i}.txt", ind)
    st = [0]; syn = synonymes(o, st)
    print(f"  document {i} : {st[0]} / {compter_mots(o)} mots = {100*st[0]/compter_mots(o):.0f} %")
    autre1 = INDEPENDANTS[i % 5]; autre2 = INDEPENDANTS[(i + 1) % 5]
    suspects = {
        "copie": o,
        "partielle": partielle(o, ind),
        "synonymes": syn,
        "reordonne": reordonner(o, 100 + i),
        "ajout": ajout(o, autre1, autre2),
        "reformulation": reformulation(o, 200 + i),
    }
    for type_, texte in suspects.items():
        nom = f"suspect_{type_}_{i}.txt"
        ecrire(nom, texte)
        lignes.append((f"original_{i}.txt", nom, type_, 1))
# Cas NON plagiés : même sujet écrit indépendamment, puis sujets différents
for i in range(1, 6):
    lignes.append((f"original_{i}.txt", f"independant_{i}.txt", "independant_meme_sujet", 0))
for i in range(1, 6):
    for j in range(1, 6):
        if i != j:
            lignes.append((f"original_{i}.txt", f"original_{j}.txt", "sujet_different", 0))

with open(os.path.join(DOSSIER, "verite_terrain.csv"), "w", encoding="utf-8", newline="") as f:
    w = csv.writer(f)
    w.writerow(["original", "suspect", "type", "plagiat"])
    w.writerows(lignes)
print(f"{len(lignes)} paires écrites ({sum(l[3] for l in lignes)} plagiats, {sum(1-l[3] for l in lignes)} non plagiés)")
