/* =========================================================================
   Archive d'avancement d'une promotion donnee.
   L'id de la promotion est passe dans l'URL : ?id=...
   ========================================================================= */

(function () {
    "use strict";

    const params = new URLSearchParams(window.location.search);
    const promotionId = params.get("id");

    if (!promotionId) {
        window.location.href = "/admin-promotions-liste.html";
        return;
    }

    function anneeScolaire(p) {
        if (p && p.anneeAcademique) {
            return p.anneeAcademique + "/" + (p.anneeAcademique + 1);
        }
        return p ? p.libelle : "";
    }

    function rendreStats(s) {
        document.getElementById("statEtudiants").textContent = s.etudiants;
        document.getElementById("statEncadrants").textContent = s.encadrants;
        document.getElementById("statProjetsActifs").textContent = s.projetsActifs;
        document.getElementById("statEnAttente").textContent = s.enAttente;
        document.getElementById("statEnRetard").textContent = s.enRetard;
        document.getElementById("statValides").textContent = s.valides;
    }

    function rendreAvancement(rows) {
        const container = document.getElementById("avancementList");
        const vide = document.getElementById("avancementVide");
        container.innerHTML = "";
        if (!rows || rows.length === 0) {
            vide.style.display = "block";
            return;
        }
        vide.style.display = "none";
        rows.forEach(function (r) {
            const div = document.createElement("div");
            div.className = "avancement-row";
            div.innerHTML =
                '<span><strong>' + r.groupe + '</strong></span>' +
                '<span>' + r.encadrant + '</span>' +
                '<div class="progress-track"><div class="progress-fill" style="width:' + r.pourcentage + '%"></div></div>' +
                '<span class="avancement-pct">' + r.pourcentage + ' %</span>';
            container.appendChild(div);
        });
    }

    async function chargerTitre() {
        try {
            const promos = await Admin.api("/admin/promotions");
            const p = promos.find(function (x) { return x.id === promotionId; });
            if (p) {
                const titre = anneeScolaire(p);
                document.getElementById("promoTitre").textContent = "Promotion " + titre;
                document.getElementById("archiveTitre").textContent = "Archive " + titre;
            }
        } catch (e) {
            // titre par defaut conserve
        }
    }

    async function charger() {
        await chargerTitre();
        try {
            const stats = await Admin.api("/admin/promotions/" + promotionId + "/stats");
            rendreStats(stats);
        } catch (e) {
            rendreStats({ etudiants: 0, encadrants: 0, projetsActifs: 0, enAttente: 0, enRetard: 0, valides: 0 });
        }
        try {
            const av = await Admin.api("/admin/promotions/" + promotionId + "/avancement");
            rendreAvancement(av);
        } catch (e) {
            rendreAvancement([]);
        }
    }

    document.getElementById("exportBtn").addEventListener("click", async function () {
        const btn = this;
        const ancien = btn.textContent;
        btn.disabled = true;
        btn.textContent = "Export...";
        try {
            const response = await fetch(
                Admin.API_BASE + "/admin/promotions/" + promotionId + "/export",
                { headers: { "Authorization": "Bearer " + Admin.getToken() } });
            if (!response.ok) {
                throw new Error("Echec de l'export (" + response.status + ")");
            }
            let nomFichier = "archive-promotion.csv";
            const dispo = response.headers.get("Content-Disposition");
            if (dispo) {
                const m = dispo.match(/filename="?([^"]+)"?/);
                if (m) { nomFichier = m[1]; }
            }
            const blob = await response.blob();
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement("a");
            a.href = url;
            a.download = nomFichier;
            document.body.appendChild(a);
            a.click();
            a.remove();
            window.URL.revokeObjectURL(url);
        } catch (e) {
            alert("Impossible d'exporter l'archive : " + e.message);
        } finally {
            btn.disabled = false;
            btn.textContent = ancien;
        }
    });

    charger();
})();
