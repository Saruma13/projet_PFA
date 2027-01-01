/* =========================================================================
   Calendrier mensuel (JavaScript pur).
   - Mois courant, navigation precedent / suivant / aujourd'hui.
   - Semaine commencant le lundi, jour courant mis en evidence.
   - Affiche les ECHEANCES des livrables (deadlines) sur les jours concernes.
     L'endpoint depend du role de l'utilisateur connecte.
   ========================================================================= */

(function () {
    "use strict";

    const MOIS = [
        "Janvier", "Fevrier", "Mars", "Avril", "Mai", "Juin",
        "Juillet", "Aout", "Septembre", "Octobre", "Novembre", "Decembre"
    ];

    const grid = document.getElementById("calendarGrid");
    const label = document.getElementById("calendarMonth");

    let courant = new Date();
    courant.setDate(1);

    // Echeances indexees par date "AAAA-MM-JJ" -> liste de libelles
    let echeancesParJour = {};

    function token() { return localStorage.getItem("token"); }

    function roleCourant() {
        try {
            const u = JSON.parse(localStorage.getItem("utilisateur") || "null");
            return u ? u.role : null;
        } catch (e) { return null; }
    }

    function endpointEcheances() {
        switch (roleCourant()) {
            case "ADMIN": return "/api/admin/echeances";
            case "ENCADRANT": return "/api/encadrant/echeances";
            case "ETUDIANT": return "/api/etudiant/echeances";
            default: return null;
        }
    }

    function cleDate(annee, mois, jour) {
        const m = String(mois + 1).padStart(2, "0");
        const j = String(jour).padStart(2, "0");
        return annee + "-" + m + "-" + j;
    }

    async function chargerEcheances() {
        const url = endpointEcheances();
        if (!url) { return; }
        try {
            const response = await fetch(url, {
                headers: { "Authorization": "Bearer " + token() }
            });
            if (!response.ok) { return; }
            const echeances = await response.json();
            echeancesParJour = {};
            (echeances || []).forEach(function (e) {
                if (!e.dateLimite) { return; }
                // dateLimite est au format "AAAA-MM-JJ"
                const cle = e.dateLimite;
                if (!echeancesParJour[cle]) { echeancesParJour[cle] = []; }
                const libelle = e.titre + (e.groupeNom ? " (" + e.groupeNom + ")" : "");
                echeancesParJour[cle].push(libelle);
            });
        } catch (e) {
            // pas d'echeances disponibles
        }
    }

    function estMemeJour(a, b) {
        return a.getFullYear() === b.getFullYear()
            && a.getMonth() === b.getMonth()
            && a.getDate() === b.getDate();
    }

    function rendre() {
        const annee = courant.getFullYear();
        const mois = courant.getMonth();
        const aujourdhui = new Date();

        label.textContent = MOIS[mois] + " " + annee;
        grid.innerHTML = "";

        let premierJour = new Date(annee, mois, 1).getDay();
        premierJour = (premierJour === 0) ? 6 : premierJour - 1;
        const nbJours = new Date(annee, mois + 1, 0).getDate();

        for (let i = 0; i < premierJour; i++) {
            const vide = document.createElement("div");
            vide.className = "calendar-day empty";
            grid.appendChild(vide);
        }

        for (let jour = 1; jour <= nbJours; jour++) {
            const cell = document.createElement("div");
            cell.className = "calendar-day";

            const dateCell = new Date(annee, mois, jour);
            const jourSemaine = dateCell.getDay();
            if (jourSemaine === 0 || jourSemaine === 6) {
                cell.classList.add("weekend");
            }
            if (estMemeJour(dateCell, aujourdhui)) {
                cell.classList.add("today");
            }

            const numero = document.createElement("span");
            numero.className = "cal-num";
            numero.textContent = jour;
            cell.appendChild(numero);

            // Echeances de ce jour
            const cle = cleDate(annee, mois, jour);
            const items = echeancesParJour[cle];
            if (items && items.length > 0) {
                cell.classList.add("a-echeance");
                cell.title = "Echeance(s) :\n- " + items.join("\n- ");

                const pastille = document.createElement("span");
                pastille.className = "echeance-dot";
                pastille.textContent = items.length;
                cell.appendChild(pastille);

                // Petit libelle du premier livrable
                const tag = document.createElement("span");
                tag.className = "echeance-tag";
                tag.textContent = items[0].length > 14 ? items[0].substring(0, 14) + "..." : items[0];
                cell.appendChild(tag);
            }

            grid.appendChild(cell);
        }
    }

    document.getElementById("prevMonth").addEventListener("click", function () {
        courant.setMonth(courant.getMonth() - 1);
        rendre();
    });
    document.getElementById("nextMonth").addEventListener("click", function () {
        courant.setMonth(courant.getMonth() + 1);
        rendre();
    });
    document.getElementById("todayBtn").addEventListener("click", function () {
        courant = new Date();
        courant.setDate(1);
        rendre();
    });

    // Charge les echeances puis dessine
    chargerEcheances().then(rendre);
})();
