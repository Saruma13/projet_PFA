/* =========================================================================
   Page "Signaler une issue" (etudiant).
   - Zone de texte pour signaler une nouvelle issue.
   - Liste "Etats des issues" avec icone de statut + libelle.
   ========================================================================= */

(function () {
    "use strict";

    const conteneur = document.getElementById("issuesListe");
    const form = document.getElementById("issueForm");
    const signalText = document.getElementById("signalText");
    const priorite = document.getElementById("priorite");
    const feedback = document.getElementById("formFeedback");

    const STATUTS = {
        OPEN: "Ouverte", IN_PROGRESS: "In progress", BLOCKED: "Bloquee", DONE: "Done"
    };
    // Icone + classe couleur selon le statut
    const ICONES = {
        DONE: "bi-check-circle-fill st-VALIDE",
        IN_PROGRESS: "bi-arrow-repeat st-EN_REVISION",
        BLOCKED: "bi-slash-circle st-REJETE",
        OPEN: "bi-circle st-SOUMIS"
    };

    function rendre(issues) {
        conteneur.innerHTML = "";
        if (!issues || issues.length === 0) {
            conteneur.innerHTML = '<p class="table-vide">Aucune issue signalee.</p>';
            return;
        }
        issues.forEach(function (i) {
            const ligne = document.createElement("div");
            ligne.className = "etat-issue-ligne";
            const icone = ICONES[i.statut] || "bi-circle st-SOUMIS";
            ligne.innerHTML =
                '<i class="bi ' + icone + ' etat-icone"></i>' +
                '<span class="etat-titre">' + i.titre + '</span>' +
                '<span class="etat-statut">' + (STATUTS[i.statut] || i.statut) + '</span>';
            conteneur.appendChild(ligne);
        });
    }

    async function charger() {
        try {
            const issues = await Etudiant.api("/etudiant/issues");
            rendre(issues);
        } catch (e) {
            conteneur.innerHTML = '<p class="table-vide">' + (e.message || "Erreur") + '</p>';
        }
    }

    form.addEventListener("submit", async function (e) {
        e.preventDefault();
        const texte = signalText.value.trim();
        if (!texte) {
            feedback.textContent = "Veuillez decrire votre probleme.";
            feedback.className = "form-feedback err";
            return;
        }
        // Le titre = premiere ligne (max 80 car.), la description = texte complet
        const premiereLigne = texte.split("\n")[0];
        const titre = premiereLigne.length > 80 ? premiereLigne.substring(0, 80) + "..." : premiereLigne;

        try {
            await Etudiant.api("/etudiant/issues", {
                method: "POST",
                body: { titre: titre, description: texte, priorite: priorite.value }
            });
            feedback.textContent = "Issue signalee avec succes.";
            feedback.className = "form-feedback ok";
            signalText.value = "";
            charger();
        } catch (err) {
            feedback.textContent = err.message || "Echec du signalement.";
            feedback.className = "form-feedback err";
        }
    });

    charger();
})();
