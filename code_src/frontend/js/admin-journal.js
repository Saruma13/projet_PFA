/* =========================================================================
   Page de tracabilite (admin) : journal des actions (qui a fait quoi et quand).
   Source : GET /api/admin/journal
   ========================================================================= */

(function () {
    "use strict";

    const tbody = document.getElementById("journalBody");
    const recherche = document.getElementById("journalSearch");

    let entrees = [];

    const ROLES = {
        ADMIN: "Administrateur",
        ENCADRANT: "Encadrant",
        ETUDIANT: "Étudiant"
    };

    function formaterDateHeure(iso) {
        if (!iso) { return "-"; }
        const d = new Date(iso);
        return d.toLocaleDateString("fr-FR") + " " +
            d.toLocaleTimeString("fr-FR", { hour: "2-digit", minute: "2-digit" });
    }

    function echapper(s) {
        return (s == null ? "" : String(s))
            .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
    }

    function normaliser(s) {
        return (s || "").toString().toLowerCase()
            .normalize("NFD").replace(/[\u0300-\u036f]/g, "");
    }

    function rendre(liste) {
        tbody.innerHTML = "";
        if (!liste || liste.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="table-vide">Aucune action enregistrée.</td></tr>';
            return;
        }
        liste.forEach(function (e) {
            const tr = document.createElement("tr");
            tr.innerHTML =
                '<td>' + formaterDateHeure(e.date) + '</td>' +
                '<td><strong>' + echapper(e.utilisateurNomComplet) + '</strong>' +
                    (e.utilisateurEmail ? '<br><small>' + echapper(e.utilisateurEmail) + '</small>' : '') + '</td>' +
                '<td>' + echapper(ROLES[e.role] || e.role || "-") + '</td>' +
                '<td>' + echapper(e.action || "-") + '</td>' +
                '<td><small>' + echapper(e.details || "") + '</small></td>';
            tbody.appendChild(tr);
        });
    }

    function filtrer() {
        const q = normaliser(recherche ? recherche.value.trim() : "");
        if (!q) { rendre(entrees); return; }
        const mots = q.split(/\s+/).filter(Boolean);
        const filtrees = entrees.filter(function (e) {
            const cible = normaliser(
                (e.utilisateurNomComplet || "") + " " + (e.utilisateurEmail || "") + " " +
                (e.role || "") + " " + (e.action || "") + " " + (e.details || ""));
            return mots.every(function (m) { return cible.indexOf(m) !== -1; });
        });
        rendre(filtrees);
    }

    if (recherche) {
        recherche.addEventListener("input", filtrer);
    }

    async function charger() {
        try {
            entrees = await Admin.api("/admin/journal");
            rendre(entrees);
        } catch (e) {
            tbody.innerHTML = '<tr><td colspan="5" class="table-vide">' +
                (e.message || "Erreur de chargement") + '</td></tr>';
        }
    }

    charger();
})();
