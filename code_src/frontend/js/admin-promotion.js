/* Formulaire de creation d'une promotion (annee scolaire). */
(function () {
    "use strict";

    const form = document.getElementById("promotionForm");
    const feedback = document.getElementById("feedback");

    function afficher(message, ok) {
        feedback.textContent = message;
        feedback.className = "form-feedback " + (ok ? "ok" : "err");
    }

    form.addEventListener("submit", async function (e) {
        e.preventDefault();
        const payload = {
            libelle: document.getElementById("libelle").value.trim(),
            anneeAcademique: parseInt(document.getElementById("annee").value, 10)
        };
        try {
            await Admin.api("/admin/promotions", { method: "POST", body: payload });
            afficher("Promotion créée avec succès.", true);
            form.reset();
        } catch (err) {
            afficher(err.message || "Échec de la création.", false);
        }
    });
})();
