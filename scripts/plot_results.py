"""
plot_results.py
Génère les graphiques à partir des VRAIES mesures de results/performance.csv.
Usage : python3 scripts/plot_results.py
"""
import csv
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

with open("results/performance.csv", encoding="utf-8") as f:
    lignes = list(csv.DictReader(f))

def serie(scenario, colonne):
    return [(int(l["taille_original"]), float(l[colonne])) for l in lignes if l["scenario"] == scenario]

# --- Graphique 1 : temps d'exécution (échelle logarithmique) ---
tailles = [t for t, _ in serie("modifie", "temps_edit_ms")]
edit = [v for _, v in serie("modifie", "temps_edit_ms")]
rk = [v for _, v in serie("modifie", "temps_rabinkarp_ms")]
plt.figure(figsize=(7, 4.5))
plt.loglog(tailles, edit, "o-", label="Edit Distance (Levenshtein)", color="#c0392b")
plt.loglog(tailles, rk, "s-", label="Rabin-Karp", color="#1f77b4")
plt.xlabel("Taille du texte (caractères)")
plt.ylabel("Temps d'exécution (ms)")
plt.title("Temps d'exécution selon la taille (scénario « modifié »)")
plt.grid(True, which="both", alpha=0.3)
plt.legend()
plt.tight_layout()
plt.savefig("results/graphe_temps.png", dpi=150)
plt.close()

# --- Graphique 2 : temps normalisés (vérification de la complexité) ---
fig, axes = plt.subplots(1, 2, figsize=(10, 4.2))
axes[0].plot(tailles, [e / (t * t) * 1e6 for e, t in zip(edit, tailles)], "o-", color="#c0392b")
axes[0].set_title("Edit Distance : temps / n² (ns par case)")
axes[0].set_xlabel("Taille n (caractères)")
axes[0].set_ylabel("temps / n²  (×10⁻⁶ ms)")
axes[0].set_ylim(bottom=0)
axes[0].grid(alpha=0.3)
axes[1].plot(tailles, [r / t * 1e3 for r, t in zip(rk, tailles)], "s-", color="#1f77b4")
axes[1].set_title("Rabin-Karp : temps / n (µs par caractère)")
axes[1].set_xlabel("Taille n (caractères)")
axes[1].set_ylabel("temps / n  (×10⁻³ ms)")
axes[1].set_ylim(bottom=0)
axes[1].grid(alpha=0.3)
plt.tight_layout()
plt.savefig("results/graphe_normalise.png", dpi=150)
plt.close()

# --- Graphique 3 : résultats de détection selon le scénario (plus grande taille) ---
taille_max = max(int(l["taille_original"]) for l in lignes)
scenarios = ["copie", "modifie", "sans_rapport"]
noms = ["Copie", "Modifié (~20 %)", "Sans rapport"]
sim = [float(next(l for l in lignes if l["scenario"] == s and int(l["taille_original"]) == taille_max)["similarite_pct"]) for s in scenarios]
cou = [float(next(l for l in lignes if l["scenario"] == s and int(l["taille_original"]) == taille_max)["couverture_pct"]) for s in scenarios]
x = range(len(scenarios))
plt.figure(figsize=(7, 4.5))
plt.bar([i - 0.2 for i in x], sim, 0.4, label="Similarité Levenshtein (%)", color="#c0392b")
plt.bar([i + 0.2 for i in x], cou, 0.4, label="Couverture Rabin-Karp (%)", color="#1f77b4")
plt.xticks(list(x), noms)
plt.ylabel("Pourcentage")
plt.ylim(0, 110)
plt.title(f"Détection selon le scénario (textes de {taille_max} caractères)")
plt.legend(loc="upper right")
plt.grid(axis="y", alpha=0.3)
plt.tight_layout()
plt.savefig("results/graphe_scenarios.png", dpi=150)
plt.close()


# ============================================================
# Corpus de plagiats volontaires (results/detection_*.csv)
# ============================================================
import os
if os.path.exists("results/detection_par_type.csv"):
    par_type = list(csv.DictReader(open("results/detection_par_type.csv", encoding="utf-8")))
    types = ["copie", "ajout", "partielle", "reordonne", "synonymes", "reformulation"]
    noms_types = ["Copie", "Copie +\najout", "Copie\npartielle", "Phrases\nréordonnées", "Synonymes\n(~37 %)", "Reformulation\nlourde"]
    methodes = [("Levenshtein", "#c0392b", "Levenshtein (sim ≥ 60 %)"),
                ("Rabin-Karp", "#1f77b4", "Rabin-Karp (couv. ≥ 20 %)"),
                ("KMP (phrases)", "#2ca02c", "KMP phrases (couv. ≥ 20 %)")]
    plt.figure(figsize=(9, 4.5))
    largeur = 0.26
    for idx, (m, couleur, etiquette) in enumerate(methodes):
        valeurs = [float(next(r for r in par_type if r["type"] == t and r["methode"] == m)["taux_pct"]) for t in types]
        plt.bar([i + (idx - 1) * largeur for i in range(len(types))], valeurs, largeur, label=etiquette, color=couleur)
    plt.xticks(range(len(types)), noms_types, fontsize=9)
    plt.ylabel("Taux de détection (%)")
    plt.ylim(0, 112)
    plt.title("Taux de détection par type de plagiat (5 documents par type)")
    plt.legend(loc="upper right", fontsize=8)
    plt.grid(axis="y", alpha=0.3)
    plt.tight_layout()
    plt.savefig("results/graphe_detection_types.png", dpi=150)
    plt.close()

    seuils = list(csv.DictReader(open("results/detection_seuils.csv", encoding="utf-8")))
    fig, axes = plt.subplots(1, 2, figsize=(10, 4.2))
    for m, couleur, etiquette in methodes:
        s = [r for r in seuils if r["methode"] == m]
        x = [float(r["seuil_pct"]) for r in s]
        axes[0].plot(x, [float(r["taux_detection_pct"]) for r in s], "o-", ms=3, color=couleur, label=m)
        axes[1].plot(x, [float(r["taux_faux_positifs_pct"]) for r in s], "o-", ms=3, color=couleur, label=m)
    axes[0].set_title("Taux de détection selon le seuil")
    axes[1].set_title("Taux de faux positifs selon le seuil")
    for a in axes:
        a.set_xlabel("Seuil de décision sur le score (%)")
        a.set_ylabel("%")
        a.grid(alpha=0.3)
        a.legend(fontsize=8)
    plt.tight_layout()
    plt.savefig("results/graphe_seuils.png", dpi=150)
    plt.close()

# ============================================================
# Bonus KMP : recherche d'un motif (results/recherche_motif.csv)
# ============================================================
if os.path.exists("results/recherche_motif.csv"):
    motif = list(csv.DictReader(open("results/recherche_motif.csv", encoding="utf-8")))
    fig, axes = plt.subplots(1, 2, figsize=(10, 4.2))
    for a, sc, titre in [(axes[0], "aleatoire", "Texte aléatoire, motif de 50 caractères"),
                         (axes[1], "pire_cas", "Pire cas : texte aaaa…a, motif a^(n/10)")]:
        s = [r for r in motif if r["scenario"] == sc]
        x = [int(r["taille_texte"]) for r in s]
        a.loglog(x, [float(r["temps_kmp_ms"]) for r in s], "o-", color="#2ca02c", label="KMP")
        a.loglog(x, [float(r["temps_rabinkarp_ms"]) for r in s], "s-", color="#1f77b4", label="Rabin-Karp")
        a.set_title(titre, fontsize=10)
        a.set_xlabel("Taille du texte n (caractères)")
        a.set_ylabel("Temps (ms)")
        a.grid(True, which="both", alpha=0.3)
        a.legend()
    plt.tight_layout()
    plt.savefig("results/graphe_motif.png", dpi=150)
    plt.close()

print("Graphiques générés dans results/")
