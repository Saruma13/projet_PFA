/* =========================================================================
   Tableau de bord administrateur : charge les statistiques et l'avancement
   par groupe depuis l'API. En cas d'API indisponible (visualisation seule),
   des donnees de demonstration sont affichees.
   ========================================================================= */

(function () {
    "use strict";

    // Donnees de demonstration (utilisees si l'API n'est pas joignable)
    const DEMO_STATS = {
        etudiants: 100,
        encadrants: 10,
        projetsActifs: 15,
        enAttente: 6,
        enRetard: 2,
        valides: 7
    };
    const DEMO_AVANCEMENT = [
        { groupe: "G1", encadrant: "Pr. nom1", pourcentage: 54 },
        { groupe: "G2", encadrant: "Pr. nom2", pourcentage: 100 },
        { groupe: "G3", encadrant: "Pr. nom3", pourcentage: 67 }
    ];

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
        container.innerHTML = "";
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

    async function charger() {
        try {
            const stats = await Admin.api("/admin/dashboard/stats");
            rendreStats(stats);
        } catch (e) {
            console.warn("Stats indisponibles, donnees de demo utilisees.", e.message);
            rendreStats(DEMO_STATS);
        }
        try {
            const av = await Admin.api("/admin/dashboard/avancement");
            rendreAvancement(av && av.length ? av : DEMO_AVANCEMENT);
        } catch (e) {
            rendreAvancement(DEMO_AVANCEMENT);
        }
    }

    document.getElementById("exportBtn").addEventListener("click", async function () {
        const btn = this;
        const ancien = btn.textContent;
        btn.disabled = true;
        btn.textContent = "Export...";
        try {
            const response = await fetch(Admin.API_BASE + "/admin/dashboard/export", {
                headers: { "Authorization": "Bearer " + Admin.getToken() }
            });
            if (!response.ok) {
                throw new Error("Echec de l'export (" + response.status + ")");
            }
            // Recupere le nom de fichier propose par le serveur
            let nomFichier = "rapport-avancement.csv";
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
            alert("Impossible d'exporter le rapport : " + e.message);
        } finally {
            btn.disabled = false;
            btn.textContent = ancien;
        }
    });

    charger();
})();
