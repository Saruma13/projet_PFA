/* Formulaire de creation d'un encadrant. */
(function () {
    "use strict";

    const form = document.getElementById("encadrantForm");
    const feedback = document.getElementById("feedback");
    const selectGroupes = document.getElementById("groupes");

    function afficher(message, ok) {
        feedback.textContent = message;
        feedback.className = "form-feedback " + (ok ? "ok" : "err");
    }

    // Charge la liste des groupes (projets) pour le multi-select
    async function chargerGroupes() {
        try {
            const groupes = await Admin.api("/admin/groupes");
            selectGroupes.innerHTML = "";
            groupes.forEach(function (g) {
                const opt = document.createElement("option");
                opt.value = g.id;
                opt.textContent = g.nom;
                selectGroupes.appendChild(opt);
            });
        } catch (e) {
            // Mode visualisation : quelques groupes de demo
            ["G 1", "G 2", "G 3"].forEach(function (nom, i) {
                const opt = document.createElement("option");
                opt.value = "demo-" + i;
                opt.textContent = nom;
                selectGroupes.appendChild(opt);
            });
        }
    }

    form.addEventListener("submit", async function (e) {
        e.preventDefault();
        const payload = {
            nom: document.getElementById("nom").value.trim(),
            prenom: document.getElementById("prenom").value.trim(),
            email: document.getElementById("email").value.trim(),
            motDePasse: document.getElementById("motDePasse").value,
            groupesIds: Array.from(selectGroupes.selectedOptions).map(function (o) { return o.value; })
        };

        try {
            await Admin.api("/admin/encadrants", { method: "POST", body: payload });
            afficher("Encadrant cree avec succes.", true);
            form.reset();
        } catch (err) {
            afficher(err.message || "Echec de la creation.", false);
        }
    });

    chargerGroupes();
})();
