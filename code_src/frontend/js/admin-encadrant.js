/* Formulaire de creation d'un encadrant. */
(function () {
    "use strict";

    const form = document.getElementById("encadrantForm");
    const feedback = document.getElementById("feedback");
    const selectGroupes = document.getElementById("groupes");
    const encadrantsBody = document.getElementById("encadrantsBody");

    function afficher(message, ok) {
        feedback.textContent = message;
        feedback.className = "form-feedback " + (ok ? "ok" : "err");
    }

    function echapper(s) {
        return (s == null ? "" : String(s))
            .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
    }

    /** Charge et affiche la liste des encadrants (nom + email). */
    async function chargerEncadrants() {
        if (!encadrantsBody) { return; }
        try {
            const encadrants = await Admin.api("/admin/encadrants");
            encadrantsBody.innerHTML = "";
            if (!encadrants || encadrants.length === 0) {
                encadrantsBody.innerHTML = '<tr><td colspan="4" class="table-vide">Aucun encadrant.</td></tr>';
                return;
            }
            encadrants.forEach(function (e) {
                const tr = document.createElement("tr");
                tr.innerHTML =
                    '<td>' + echapper(e.prenom + " " + e.nom) + '</td>' +
                    '<td>' + echapper(e.email) + '</td>' +
                    '<td>' + (e.actif ? "Actif" : "Désactivé") + '</td>';

                const tdAction = document.createElement("td");
                const btn = document.createElement("button");
                btn.type = "button";
                btn.className = "btn-reset-mdp";
                btn.innerHTML = '<i class="bi bi-key"></i> Réinitialiser';
                btn.addEventListener("click", function () {
                    reinitialiserMotDePasse(e.id, e.prenom + " " + e.nom, btn);
                });
                tdAction.appendChild(btn);
                tr.appendChild(tdAction);

                encadrantsBody.appendChild(tr);
            });
        } catch (e) {
            encadrantsBody.innerHTML = '<tr><td colspan="4" class="table-vide">' +
                (e.message || "Erreur de chargement") + '</td></tr>';
        }
    }

    /** Reinitialise le mot de passe d'un utilisateur et affiche le mot de passe temporaire. */
    async function reinitialiserMotDePasse(id, nom, btn) {
        if (!confirm("Réinitialiser le mot de passe de " + nom + " ?\n"
            + "Un mot de passe temporaire sera généré ; l'utilisateur devra le changer à sa prochaine connexion.")) {
            return;
        }
        const ancien = btn.innerHTML;
        btn.disabled = true;
        btn.textContent = "...";
        try {
            const res = await Admin.api("/admin/utilisateurs/" + id + "/reinitialiser-mot-de-passe",
                { method: "POST" });
            window.prompt(
                "Mot de passe temporaire de " + nom + " (à communiquer à l'utilisateur).\n"
                + "Il devra le changer à sa prochaine connexion :",
                res.motDePasseTemporaire);
        } catch (err) {
            alert("Échec : " + (err.message || "réinitialisation impossible"));
        } finally {
            btn.disabled = false;
            btn.innerHTML = ancien;
        }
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
            afficher("Encadrant créé avec succès.", true);
            form.reset();
            chargerEncadrants();
        } catch (err) {
            afficher(err.message || "Échec de la création.", false);
        }
    });

    chargerGroupes();
    chargerEncadrants();
})();
