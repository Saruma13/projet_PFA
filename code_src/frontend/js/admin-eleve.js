/* Formulaire de creation d'un eleve (etudiant). */
(function () {
    "use strict";

    const form = document.getElementById("eleveForm");
    const feedback = document.getElementById("feedback");
    const selectPromotion = document.getElementById("promotion");
    const selectGroupe = document.getElementById("groupe");
    const elevesBody = document.getElementById("elevesBody");

    function afficher(message, ok) {
        feedback.textContent = message;
        feedback.className = "form-feedback " + (ok ? "ok" : "err");
    }

    function echapper(s) {
        return (s == null ? "" : String(s))
            .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
    }

    /** Charge et affiche la liste des eleves (nom + email + promotion). */
    async function chargerEleves() {
        if (!elevesBody) { return; }
        try {
            const eleves = await Admin.api("/admin/etudiants");
            elevesBody.innerHTML = "";
            if (!eleves || eleves.length === 0) {
                elevesBody.innerHTML = '<tr><td colspan="4" class="table-vide">Aucun élève.</td></tr>';
                return;
            }
            eleves.forEach(function (e) {
                const tr = document.createElement("tr");
                tr.innerHTML =
                    '<td>' + echapper(e.prenom + " " + e.nom) + '</td>' +
                    '<td>' + echapper(e.email) + '</td>' +
                    '<td>' + echapper(e.promotionLibelle || "-") + '</td>';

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

                elevesBody.appendChild(tr);
            });
        } catch (e) {
            elevesBody.innerHTML = '<tr><td colspan="4" class="table-vide">' +
                (e.message || "Erreur de chargement") + '</td></tr>';
        }
    }

    /** Reinitialise le mot de passe d'un eleve et affiche le mot de passe temporaire. */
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

    function remplir(select, items, demo) {
        select.innerHTML = "";
        const vide = document.createElement("option");
        vide.value = "";
        vide.textContent = "-- (aucun) --";
        select.appendChild(vide);
        (items || demo).forEach(function (it) {
            const opt = document.createElement("option");
            opt.value = it.id;
            opt.textContent = it.nom || it.libelle;
            select.appendChild(opt);
        });
    }

    async function charger() {
        try {
            const promos = await Admin.api("/admin/promotions");
            remplir(selectPromotion, promos);
        } catch (e) {
            remplir(selectPromotion, null, [{ id: "demo-p", libelle: "2GINF - 2025/2026" }]);
        }
        try {
            const groupes = await Admin.api("/admin/groupes");
            remplir(selectGroupe, groupes);
        } catch (e) {
            remplir(selectGroupe, null, [{ id: "demo-g1", nom: "G 1" }, { id: "demo-g2", nom: "G 2" }]);
        }
    }

    form.addEventListener("submit", async function (e) {
        e.preventDefault();
        const payload = {
            nom: document.getElementById("nom").value.trim(),
            prenom: document.getElementById("prenom").value.trim(),
            email: document.getElementById("email").value.trim(),
            motDePasse: document.getElementById("motDePasse").value,
            promotionId: selectPromotion.value || null,
            projetId: selectGroupe.value || null
        };
        try {
            await Admin.api("/admin/etudiants", { method: "POST", body: payload });
            afficher("Eleve cree avec succes.", true);
            form.reset();
            chargerEleves();
        } catch (err) {
            afficher(err.message || "Échec de la création.", false);
        }
    });

    charger();
    chargerEleves();
})();
