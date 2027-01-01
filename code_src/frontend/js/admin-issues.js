/* =========================================================================
   Page de suivi des issues (admin) : tableau de toutes les issues de l'annee
   avec leur statut, filtrables par statut.
   ========================================================================= */

(function () {
    "use strict";

    const tbody = document.getElementById("issuesBody");
    const filtres = document.getElementById("issueFiltres");

    let toutes = [];
    let filtreActif = "ALL";

    const STATUTS = {
        OPEN: "Ouverte", IN_PROGRESS: "En cours", BLOCKED: "Bloquée", DONE: "Résolue"
    };
    const PRIORITES = {
        LOW: "Basse", MEDIUM: "Moyenne", HIGH: "Haute", CRITICAL: "Critique"
    };

    function formaterDate(iso) {
        if (!iso) { return "-"; }
        return new Date(iso).toLocaleDateString("fr-FR");
    }

    function rendre() {
        const liste = (filtreActif === "ALL")
            ? toutes
            : toutes.filter(function (i) { return i.statut === filtreActif; });

        tbody.innerHTML = "";
        if (!liste || liste.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" class="table-vide">Aucune issue.</td></tr>';
            return;
        }
        liste.forEach(function (i) {
            const tr = document.createElement("tr");
            tr.innerHTML =
                '<td><strong>' + i.titre + '</strong>' +
                    (i.description ? '<br><small>' + i.description + '</small>' : '') + '</td>' +
                '<td>' + (i.groupeNom || "-") + '</td>' +
                '<td>' + (i.declarant || "-") + '</td>' +
                '<td>' + (PRIORITES[i.priorite] || i.priorite || "-") + '</td>' +
                '<td><span class="issue-badge issue-' + i.statut + '">' +
                    (STATUTS[i.statut] || i.statut) + '</span></td>' +
                '<td>' + formaterDate(i.dateCreation) + '</td>';
            tbody.appendChild(tr);
        });
    }

    filtres.addEventListener("click", function (e) {
        const btn = e.target.closest(".filtre-btn");
        if (!btn) { return; }
        filtreActif = btn.getAttribute("data-statut");
        filtres.querySelectorAll(".filtre-btn").forEach(function (b) {
            b.classList.toggle("actif", b === btn);
        });
        rendre();
    });

    async function charger() {
        try {
            toutes = await Admin.api("/admin/issues");
            rendre();
        } catch (e) {
            tbody.innerHTML = '<tr><td colspan="6" class="table-vide">' +
                (e.message || "Erreur de chargement") + '</td></tr>';
        }
    }

    charger();
})();
