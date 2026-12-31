"""Trace les courbes de contrôle (une image par produit, plus une vue d'ensemble).

Usage, après generer.py (nécessite matplotlib) :
    python data/generateur/courbes.py
"""

import csv
from collections import defaultdict
from datetime import date
from pathlib import Path

import matplotlib

matplotlib.use("Agg")
import matplotlib.dates as mdates
import matplotlib.pyplot as plt

from generer import FETES, MARCHES, PLUIES, PREMIER_LUNDI, DERNIER_LUNDI, PRODUITS, SORTIE

DOSSIER = Path(__file__).resolve().parent / "courbes"
COULEURS = ["#2a78d6", "#eb6834", "#1baf7a"]
FOND, ENCRE, ENCRE_2, GRILLE = "#fcfcfb", "#0b0b0b", "#52514e", "#e1e0d9"
NOMS_FETES = {"noel": "Noël", "tabaski": "Tabaski", "rentree": "Rentrée"}


def lire():
    series = defaultdict(lambda: ([], []))
    with open(SORTIE, encoding="utf-8") as f:
        for l in csv.DictReader(f):
            x, y = series[l["produit"], l["marche"]]
            x.append(date.fromisoformat(l["semaine"]))
            y.append(int(l["prix_fcfa"]))
    return series


def tracer(ax, series, produit, noms_fetes=True):
    ax.set_facecolor(FOND)
    for annee in range(PREMIER_LUNDI.year, DERNIER_LUNDI.year + 1):
        for (d, f) in PLUIES:
            if date(annee, *f) < PREMIER_LUNDI:
                continue
            ax.axvspan(date(annee, *d), date(annee, *f), color="#e8eef5", lw=0, zorder=0)
    for fete, dates in FETES.items():
        for d in dates:
            if PREMIER_LUNDI <= d <= DERNIER_LUNDI:
                ax.axvline(d, color="#898781", lw=0.8, ls=(0, (3, 3)), zorder=1)
                if noms_fetes:
                    ax.annotate(NOMS_FETES[fete], (d, 1), xycoords=("data", "axes fraction"),
                                xytext=(0, 4), textcoords="offset points", rotation=40,
                                ha="left", va="bottom", fontsize=8, color=ENCRE_2)
    for marche, couleur in zip(MARCHES, COULEURS):
        ax.plot(*series[produit, marche], color=couleur, lw=1.6, label=marche.capitalize(), zorder=3)
    ax.grid(axis="y", color=GRILLE, lw=0.8)
    ax.set_axisbelow(True)
    ax.spines[["top", "right", "left"]].set_visible(False)
    ax.spines["bottom"].set_color("#c3c2b7")
    ax.tick_params(colors=ENCRE_2, length=0, labelsize=9)
    ax.set_xlim(PREMIER_LUNDI, DERNIER_LUNDI)
    ax.xaxis.set_major_locator(mdates.MonthLocator(bymonth=(1, 7)))
    ax.xaxis.set_major_formatter(mdates.DateFormatter("%m/%Y"))


def titre(produit):
    return f"{produit.replace('_', ' ').capitalize()} (FCFA / {PRODUITS[produit]['unite']})"


def main():
    DOSSIER.mkdir(exist_ok=True)
    series = lire()
    note = "Prix fictifs. Bandes : saisons des pluies. Pointillés : fêtes."

    for produit in PRODUITS:
        fig, ax = plt.subplots(figsize=(10, 5), facecolor=FOND)
        tracer(ax, series, produit)
        fig.subplots_adjust(left=0.07, right=0.95, top=0.76, bottom=0.17)
        fig.text(0.07, 0.93, titre(produit), fontsize=14, weight="bold", color=ENCRE)
        fig.text(0.07, 0.03, note, fontsize=9, color=ENCRE_2)
        fig.legend(*ax.get_legend_handles_labels(), loc="upper right", ncols=3,
                   bbox_to_anchor=(0.95, 0.985), frameon=False, labelcolor=ENCRE_2)
        fig.savefig(DOSSIER / f"{produit}.png", dpi=130, facecolor=FOND)
        plt.close(fig)

    fig, axes = plt.subplots(4, 2, figsize=(11, 13), facecolor=FOND)
    for ax, produit in zip(axes.flat, PRODUITS):
        tracer(ax, series, produit, noms_fetes=False)
        ax.set_title(titre(produit), loc="left", fontsize=11, weight="bold", color=ENCRE)
    fig.legend(*axes.flat[0].get_legend_handles_labels(), loc="upper left", ncols=3,
               frameon=False, labelcolor=ENCRE_2, fontsize=11)
    fig.text(0.02, 0.01, note + " (Tabaski, rentrée, Noël)", fontsize=10, color=ENCRE_2)
    fig.tight_layout(rect=(0, 0.03, 1, 0.96), h_pad=2)
    fig.savefig(DOSSIER / "vue_ensemble.png", dpi=130, facecolor=FOND)
    print(f"Courbes écrites dans {DOSSIER}")


if __name__ == "__main__":
    main()
