/* Formulaire de creation d'un groupe (projet). */
(function () {
    "use strict";

    const form = document.getElementById("groupeForm");
    const feedback = document.getElementById("feedback");
    const selectPromotion = document.getElementById("promotion");
    const selectEncadrant = document.getElementById("encadrant");

    function afficher(message, ok) {
        feedback.textContent = message;
        feedback.className = "form-feedback " + (ok ? "ok" : "err");
    }

    function remplir(select, items, libelleFn, demo) {
        select.innerHTML = "";
        const vide = document.createElement("option");
        vide.value = "";
        vide.textContent = "-- (aucun) --";
        select.appendChild(vide);
        (items || demo).forEach(function (it) {
            const opt = document.createElement("option");
            opt.value = it.id;
            opt.textContent = libelleFn(it);
            select.appendChild(opt);
        });
    }

    async function charger() {
        try {
            const promos = await Admin.api("/admin/promotions");
            remplir(selectPromotion, promos, function (p) { return p.libelle; });
        } catch (e) {
            remplir(selectPromotion, null, function (p) { return p.libelle; },
                [{ id: "demo-p", libelle: "2GINF - 2025/2026" }]);
        }
        try {
            const encadrants = await Admin.api("/admin/encadrants");
            remplir(selectEncadrant, encadrants, function (u) { return u.prenom + " " + u.nom; });
        } catch (e) {
            remplir(selectEncadrant, null, function (u) { return u.prenom + " " + u.nom; },
                [{ id: "demo-e", prenom: "Karim", nom: "Bennani" }]);
        }
    }

    form.addEventListener("submit", async function (e) {
        e.preventDefault();
        const payload = {
            nom: document.getElementById("nom").value.trim(),
            description: document.getElementById("description").value.trim(),
            promotionId: selectPromotion.value || null,
            encadrantId: selectEncadrant.value || null
        };
        try {
            await Admin.api("/admin/groupes", { method: "POST", body: payload });
            afficher("Groupe créé avec succès.", true);
            form.reset();
        } catch (err) {
            afficher(err.message || "Échec de la création.", false);
        }
    });

    charger();
})();
