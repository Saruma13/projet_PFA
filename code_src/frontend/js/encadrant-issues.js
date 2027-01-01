/* =========================================================================
   Page "Traitement d'issues" pour l'encadrant.
   Chaque issue affiche son libelle, son statut, et deux actions :
   - marquer "Done" (coche verte)
   - marquer "In progress" (icone de traitement)
   ========================================================================= */

(function () {
    "use strict";

    const conteneur = document.getElementById("issuesListe");

    // Libelle lisible du statut
    function libelleStatut(statut) {
        switch (statut) {
            case "DONE": return "Done";
            case "IN_PROGRESS": return "In progress";
            case "BLOCKED": return "Bloquée";
            case "OPEN": return "Ouverte";
            default: return statut || "";
        }
    }

    function rendre(issues) {
        conteneur.innerHTML = "";
        if (!issues || issues.length === 0) {
            conteneur.innerHTML = '<p class="table-vide">Aucune issue signalée sur vos groupes.</p>';
            return;
        }
        issues.forEach(function (i) {
            const ligne = document.createElement("div");
            ligne.className = "issue-ligne";

            const groupe = i.groupeNom ? " (" + i.groupeNom + ")" : "";
            const libelle = document.createElement("span");
            libelle.className = "issue-libelle";
            libelle.innerHTML = "<strong>" + i.titre + "</strong>" + groupe +
                (i.description ? " : " + i.description : "");

            const statutTxt = document.createElement("span");
            statutTxt.className = "issue-statut-txt";
            statutTxt.textContent = libelleStatut(i.statut);

            // Bouton "Done"
            const btnDone = document.createElement("button");
            btnDone.className = "issue-action issue-done" + (i.statut === "DONE" ? " actif" : "");
            btnDone.title = "Marquer comme résolue (Done)";
            btnDone.innerHTML = '<i class="bi bi-check-circle' + (i.statut === "DONE" ? "-fill" : "") + '"></i>';
            btnDone.addEventListener("click", function () { changer(i.id, "DONE"); });

            // Bouton "In progress"
            const btnProg = document.createElement("button");
            btnProg.className = "issue-action issue-progress" + (i.statut === "IN_PROGRESS" ? " actif" : "");
            btnProg.title = "Marquer en cours (In progress)";
            btnProg.innerHTML = '<i class="bi bi-arrow-repeat"></i>';
            btnProg.addEventListener("click", function () { changer(i.id, "IN_PROGRESS"); });

            ligne.appendChild(libelle);
            ligne.appendChild(statutTxt);
            ligne.appendChild(btnDone);
            ligne.appendChild(btnProg);
            conteneur.appendChild(ligne);
        });
    }

    async function charger() {
        try {
            const issues = await Encadrant.api("/encadrant/issues");
            rendre(issues);
        } catch (e) {
            conteneur.innerHTML = '<p class="table-vide">' + (e.message || "Erreur de chargement") + '</p>';
        }
    }

    async function changer(id, statut) {
        try {
            await Encadrant.api("/encadrant/issues/" + id + "/statut",
                { method: "POST", body: { statut: statut } });
            charger();
        } catch (e) {
            alert("Échec : " + e.message);
        }
    }

    charger();
})();
