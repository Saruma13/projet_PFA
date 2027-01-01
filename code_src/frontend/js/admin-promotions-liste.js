/* =========================================================================
   Liste des promotions sous forme de cartes (annees scolaires).
   Un clic sur une carte ouvre l'archive d'avancement de la promotion.
   ========================================================================= */

(function () {
    "use strict";

    const grid = document.getElementById("promoGrid");
    const vide = document.getElementById("promoVide");

    // Affiche "2025/2026" a partir de l'annee de debut.
    function anneeScolaire(p) {
        if (p.anneeAcademique) {
            return p.anneeAcademique + "/" + (p.anneeAcademique + 1);
        }
        return p.libelle;
    }

    function rendre(promotions) {
        grid.innerHTML = "";
        if (!promotions || promotions.length === 0) {
            vide.style.display = "block";
            return;
        }
        // Tri par annee decroissante (la plus recente d'abord)
        promotions.sort(function (a, b) {
            return (b.anneeAcademique || 0) - (a.anneeAcademique || 0);
        });
        promotions.forEach(function (p) {
            const a = document.createElement("a");
            a.className = "promo-card";
            a.href = "/admin-archive-promotion.html?id=" + encodeURIComponent(p.id);
            a.innerHTML = anneeScolaire(p) +
                '<span class="promo-sub">' + (p.libelle || "") + "</span>";
            grid.appendChild(a);
        });
    }

    async function charger() {
        try {
            const promotions = await Admin.api("/admin/promotions");
            rendre(promotions);
        } catch (e) {
            // Mode demo (API indisponible)
            rendre([
                { id: "demo-2025", libelle: "2GINF", anneeAcademique: 2025 },
                { id: "demo-2024", libelle: "2GINF", anneeAcademique: 2024 },
                { id: "demo-2023", libelle: "2GINF", anneeAcademique: 2023 }
            ]);
        }
    }

    charger();
})();
