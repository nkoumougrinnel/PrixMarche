"""Génère data/prix_synthetiques.csv : des prix fictifs, hebdomadaires.

Usage (aucune dépendance à installer) :
    python data/generateur/generer.py

prix = prix de départ (ajusté au marché)
       + tendance lente + saisons des pluies + fêtes + bruit aléatoire

Les prix sont fictifs. Leur niveau de fin de période est calé sur les relevés
réels de Mokolo (data/releves/releves_mokolo.csv).
"""

import csv
import math
import random
from datetime import date, timedelta
from pathlib import Path

# --- Réglages (format commun : data/README.md) ------------------------------

GRAINE = 42
# 156 semaines : 104 pour l'entraînement, 52 pour le test.
PREMIER_LUNDI = date(2023, 11, 20)
DERNIER_LUNDI = date(2026, 11, 9)
SORTIE = Path(__file__).resolve().parents[1] / "prix_synthetiques.csv"

COLONNES = ["semaine", "produit", "marche", "prix_fcfa", "unite", "source"]
SOURCE = "synthetique"

# Niveau de prix de chaque marché (1.00 = référence).
MARCHES = {"mokolo": 1.00, "mfoundi": 1.04, "essos": 0.96}

# depart : FCFA par unité. Les autres valeurs sont des parts du prix de départ :
# tendance = hausse par an ; pluies, noel, tabaski, rentree = effet au plus fort ;
# bruit = écart-type.
PRODUITS = {
    "tomate":      dict(unite="kg", depart=560, tendance=0.04, pluies=0.35, noel=0.22, tabaski=0.15, rentree=0.05, bruit=0.040),
    "plantain":    dict(unite="regime", depart=1090, tendance=0.05, pluies=-0.15, noel=0.20, tabaski=0.06, rentree=0.08, bruit=0.030),
    "riz":         dict(unite="kg", depart=500, tendance=0.03, pluies=0.04, noel=0.10, tabaski=0.08, rentree=0.09, bruit=0.012),
    "huile_palme": dict(unite="litre", depart=840, tendance=0.04, pluies=-0.10, noel=0.12, tabaski=0.06, rentree=0.09, bruit=0.018),
    "oignon":      dict(unite="kg", depart=530, tendance=0.04, pluies=0.20, noel=0.15, tabaski=0.25, rentree=0.05, bruit=0.030),
    "arachide":    dict(unite="kg", depart=770, tendance=0.04, pluies=-0.12, noel=0.12, tabaski=0.06, rentree=0.08, bruit=0.020),
    "macabo":      dict(unite="kg", depart=370, tendance=0.04, pluies=0.12, noel=0.10, tabaski=0.04, rentree=0.08, bruit=0.025),
    "poisson":     dict(unite="kg", depart=2040, tendance=0.03, pluies=0.08, noel=0.18, tabaski=0.05, rentree=0.06, bruit=0.020),
}

# Saisons des pluies (mois, jour) : petite puis grande.
PLUIES = [((3, 15), (6, 30)), ((9, 1), (11, 15))]

# Tabaski suit le calendrier lunaire : une date par année (à un jour près).
FETES = {
    "noel": [date(a, 12, 25) for a in range(2023, 2028)],
    "tabaski": [date(2024, 6, 16), date(2025, 6, 6), date(2026, 5, 27)],
    "rentree": [date(2024, 9, 9), date(2025, 9, 8), date(2026, 9, 7)],
}

PAS_ARRONDI = 5  # FCFA


# --- Calcul -----------------------------------------------------------------

def lundis():
    jour = PREMIER_LUNDI
    while jour <= DERNIER_LUNDI:
        yield jour
        jour += timedelta(weeks=1)


def effet_pluies(jour):
    """0 hors saison, montée douce jusqu'à 1 au milieu de la saison."""
    for (m1, j1), (m2, j2) in PLUIES:
        debut, fin = date(jour.year, m1, j1), date(jour.year, m2, j2)
        if debut <= jour <= fin:
            return math.sin(math.pi * (jour - debut).days / (fin - debut).days) ** 2
    return 0.0


def effet_fete(jour, dates):
    """Monte pendant les 3 semaines avant la fête, retombe en 2 semaines."""
    effet = 0.0
    for fete in dates:
        ecart = (jour - fete).days
        largeur = 21 if ecart < 0 else 14
        effet = max(effet, 1 - abs(ecart) / largeur)
    return effet


def serie(produit, marche):
    """Prix hebdomadaires d'un produit sur un marché."""
    p = PRODUITS[produit]
    depart = p["depart"] * MARCHES[marche]
    # Un tirage par série : ajouter un produit ne change pas les autres.
    alea = random.Random(f"{GRAINE}-{produit}-{marche}")
    for jour in lundis():
        annees = (jour - PREMIER_LUNDI).days / 365.25
        tendance = depart * p["tendance"] * annees
        pluies = depart * p["pluies"] * effet_pluies(jour)
        fetes = depart * sum(p[f] * effet_fete(jour, d) for f, d in FETES.items())
        bruit = depart * alea.gauss(0, p["bruit"])
        prix = depart + tendance + pluies + fetes + bruit
        yield jour, int(round(prix / PAS_ARRONDI) * PAS_ARRONDI)


def lignes():
    toutes = [
        {
            "semaine": jour.isoformat(),
            "produit": produit,
            "marche": marche,
            "prix_fcfa": prix,
            "unite": PRODUITS[produit]["unite"],
            "source": SOURCE,
        }
        for produit in PRODUITS
        for marche in MARCHES
        for jour, prix in serie(produit, marche)
    ]
    return sorted(toutes, key=lambda l: (l["semaine"], l["produit"], l["marche"]))


def main():
    donnees = lignes()
    with open(SORTIE, "w", newline="", encoding="utf-8") as f:
        sortie = csv.DictWriter(f, fieldnames=COLONNES, lineterminator="\n")
        sortie.writeheader()
        sortie.writerows(donnees)
    print(f"{len(donnees)} lignes écrites dans {SORTIE}")


if __name__ == "__main__":
    main()
