/* Formulaire de creation d'un eleve (etudiant). */
(function () {
    "use strict";

    const form = document.getElementById("eleveForm");
    const feedback = document.getElementById("feedback");
    const selectPromotion = document.getElementById("promotion");
    const selectGroupe = document.getElementById("groupe");

    function afficher(message, ok) {
        feedback.textContent = message;
        feedback.className = "form-feedback " + (ok ? "ok" : "err");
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
        } catch (err) {
            afficher(err.message || "Echec de la creation.", false);
        }
    });

    charger();
})();
