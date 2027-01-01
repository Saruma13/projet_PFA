/* Formulaire de creation d'un livrable attendu. */
(function () {
    "use strict";

    const form = document.getElementById("livrableForm");
    const feedback = document.getElementById("feedback");
    const selectGroupe = document.getElementById("groupe");

    function afficher(message, ok) {
        feedback.textContent = message;
        feedback.className = "form-feedback " + (ok ? "ok" : "err");
    }

    async function chargerGroupes() {
        try {
            const groupes = await Admin.api("/admin/groupes");
            selectGroupe.innerHTML = "";
            groupes.forEach(function (g) {
                const opt = document.createElement("option");
                opt.value = g.id;
                opt.textContent = g.nom;
                selectGroupe.appendChild(opt);
            });
        } catch (e) {
            ["G 1", "G 2", "G 3"].forEach(function (nom, i) {
                const opt = document.createElement("option");
                opt.value = "demo-" + i;
                opt.textContent = nom;
                selectGroupe.appendChild(opt);
            });
        }
    }

    form.addEventListener("submit", async function (e) {
        e.preventDefault();
        const payload = {
            titre: document.getElementById("titre").value.trim(),
            projetId: selectGroupe.value,
            dateLancement: document.getElementById("dateLancement").value || null,
            dateLimite: document.getElementById("dateLimite").value,
            typesFichierAcceptes: document.getElementById("types").value.trim() || null
        };

        try {
            await Admin.api("/admin/livrables", { method: "POST", body: payload });
            afficher("Livrable cree avec succes.", true);
            form.reset();
        } catch (err) {
            afficher(err.message || "Echec de la creation.", false);
        }
    });

    chargerGroupes();
})();
