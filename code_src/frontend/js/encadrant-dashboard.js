/* =========================================================================
   Tableau de bord encadrant : deux graphiques (Chart.js).
   - "Progression par groupe" : courbes valide / corrige / pas soumis.
   - "Statut general" : camembert (corrige / a reviser / issues).
   Donnees recuperees via l'API, avec repli sur des donnees de demo.
   ========================================================================= */

(function () {
    "use strict";

    const ROSE = "#e8675a";
    const BLEU = "#4285f4";
    const VIOLET = "#9b6dde";
    const ORANGE = "#f5a623";

    // ---- Donnees de demonstration (conformes a la maquette) ----
    const DEMO_PROGRESSION = {
        groupes: ["groupe 1", "groupe 2", "groupe 3", "groupe 4", "groupe 5"],
        valide:    [2, 4, 5, 7, 14],
        corrige:   [1, 5, 6, 8, 10],
        pasSoumis: [8, 11, 13, 10, 4]
    };
    const DEMO_STATUT = {
        corrige: 57.9,
        aReviser: 26.3,
        issues: 15.8
    };

    let chartProg = null;
    let chartStat = null;

    function dessinerProgression(d) {
        const ctx = document.getElementById("chartProgression");
        if (chartProg) { chartProg.destroy(); }
        chartProg = new Chart(ctx, {
            type: "line",
            data: {
                labels: d.groupes,
                datasets: [
                    { label: "validé",    data: d.valide,    borderColor: BLEU,   backgroundColor: BLEU,   tension: 0.3 },
                    { label: "corrigé",   data: d.corrige,   borderColor: VIOLET, backgroundColor: VIOLET, tension: 0.3 },
                    { label: "pas soumis", data: d.pasSoumis, borderColor: ORANGE, backgroundColor: ORANGE, tension: 0.3 }
                ]
            },
            options: {
                responsive: true,
                plugins: { legend: { position: "top" } },
                scales: { y: { beginAtZero: true } }
            }
        });
    }

    function dessinerStatut(d) {
        const ctx = document.getElementById("chartStatut");
        if (chartStat) { chartStat.destroy(); }
        chartStat = new Chart(ctx, {
            type: "pie",
            data: {
                labels: ["corrigé", "à réviser", "issues"],
                datasets: [{
                    data: [d.corrige, d.aReviser, d.issues],
                    backgroundColor: [BLEU, VIOLET, ORANGE]
                }]
            },
            options: {
                responsive: true,
                plugins: {
                    legend: { position: "bottom" },
                    tooltip: {
                        callbacks: {
                            label: function (c) { return c.label + " : " + c.parsed + " %"; }
                        }
                    }
                }
            }
        });
    }

    async function charger() {
        try {
            const prog = await Encadrant.api("/encadrant/dashboard/progression");
            dessinerProgression(prog);
        } catch (e) {
            dessinerProgression(DEMO_PROGRESSION);
        }
        try {
            const stat = await Encadrant.api("/encadrant/dashboard/statut");
            dessinerStatut(stat);
        } catch (e) {
            dessinerStatut(DEMO_STATUT);
        }
    }

    charger();
})();
