/* =========================================================================
   Changement de mot de passe depuis le profil (mot de passe actuel requis).
   Appelle POST /api/auth/changer-mot-de-passe.
   ========================================================================= */

(function () {
    "use strict";

    const API_BASE = "/api";
    const form = document.getElementById("changeForm");
    const actuel = document.getElementById("actuel");
    const nouveau = document.getElementById("nouveau");
    const confirmation = document.getElementById("confirmation");
    const submitBtn = document.getElementById("submitBtn");
    const alertBox = document.getElementById("alertBox");
    const closeBtn = document.getElementById("closeBtn");

    const token = localStorage.getItem("token");
    const utilisateur = JSON.parse(localStorage.getItem("utilisateur") || "null");

    if (!token || !utilisateur) {
        window.location.href = "/login.html";
    }

    function retourEspace() {
        if (utilisateur && utilisateur.role === "ADMIN") {
            window.location.href = "/admin-dashboard.html";
        } else {
            window.location.href = "/index.html";
        }
    }

    function showAlert(message, type) {
        alertBox.textContent = message;
        alertBox.classList.remove("d-none", "success");
        if (type === "success") {
            alertBox.classList.add("success");
        }
    }

    closeBtn.addEventListener("click", retourEspace);

    form.addEventListener("submit", async function (e) {
        e.preventDefault();
        alertBox.classList.add("d-none");

        if (!actuel.value || !nouveau.value || !confirmation.value) {
            showAlert("Veuillez remplir tous les champs.");
            return;
        }
        if (nouveau.value.length < 8) {
            showAlert("Le nouveau mot de passe doit contenir au moins 8 caracteres.");
            return;
        }
        if (nouveau.value !== confirmation.value) {
            showAlert("Les deux nouveaux mots de passe ne correspondent pas.");
            return;
        }

        submitBtn.disabled = true;
        const ancien = submitBtn.textContent;
        submitBtn.textContent = "Validation...";

        try {
            const response = await fetch(API_BASE + "/auth/changer-mot-de-passe", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": "Bearer " + token
                },
                body: JSON.stringify({
                    motDePasseActuel: actuel.value,
                    nouveauMotDePasse: nouveau.value
                })
            });
            const data = await response.json().catch(() => ({}));

            if (!response.ok) {
                showAlert(data.message || "Echec du changement de mot de passe.");
                return;
            }

            showAlert("Mot de passe modifie avec succes. Redirection...", "success");
            setTimeout(retourEspace, 1200);
        } catch (err) {
            showAlert("Impossible de joindre le serveur. Reessayez plus tard.");
        } finally {
            submitBtn.disabled = false;
            submitBtn.textContent = ancien;
        }
    });
})();
