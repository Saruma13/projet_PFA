/* =========================================================================
   Premier changement de mot de passe (apres connexion initiale).
   Appelle POST /api/auth/premier-mot-de-passe puis redirige vers l'espace
   correspondant au role.
   ========================================================================= */

(function () {
    "use strict";

    const API_BASE = "/api";
    const form = document.getElementById("passwordForm");
    const nouveau = document.getElementById("nouveau");
    const confirmation = document.getElementById("confirmation");
    const submitBtn = document.getElementById("submitBtn");
    const alertBox = document.getElementById("alertBox");
    const closeBtn = document.getElementById("closeBtn");

    const token = localStorage.getItem("token");
    const utilisateur = JSON.parse(localStorage.getItem("utilisateur") || "null");

    // Sans session valide, retour au login.
    if (!token || !utilisateur) {
        window.location.href = "/login.html";
    } else {
        document.getElementById("userFullName").textContent =
            utilisateur.prenom + " " + utilisateur.nom;
    }

    function showAlert(message, type) {
        alertBox.textContent = message;
        alertBox.classList.remove("d-none", "success");
        if (type === "success") {
            alertBox.classList.add("success");
        }
    }

    function hideAlert() {
        alertBox.classList.add("d-none");
        alertBox.textContent = "";
    }

    function redirigerSelonRole(role) {
        switch (role) {
            case "ADMIN":
                window.location.href = "/admin-dashboard.html";
                break;
            case "ENCADRANT":
                window.location.href = "/encadrant-dashboard.html";
                break;
            case "ETUDIANT":
                window.location.href = "/etudiant-dashboard.html";
                break;
            default:
                window.location.href = "/index.html";
        }
    }

    // La croix deconnecte (l'utilisateur ne peut pas continuer sans changer).
    closeBtn.addEventListener("click", function () {
        localStorage.removeItem("token");
        localStorage.removeItem("utilisateur");
        window.location.href = "/login.html";
    });

    form.addEventListener("submit", async function (e) {
        e.preventDefault();
        hideAlert();

        const mdp = nouveau.value;
        const conf = confirmation.value;

        if (!mdp || !conf) {
            showAlert("Veuillez remplir les deux champs.");
            return;
        }
        if (mdp.length < 8) {
            showAlert("Le mot de passe doit contenir au moins 8 caractères.");
            return;
        }
        if (mdp !== conf) {
            showAlert("Les deux mots de passe ne correspondent pas.");
            return;
        }

        submitBtn.disabled = true;
        const ancien = submitBtn.textContent;
        submitBtn.textContent = "Validation...";

        try {
            const response = await fetch(API_BASE + "/auth/premier-mot-de-passe", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": "Bearer " + token
                },
                body: JSON.stringify({ nouveauMotDePasse: mdp, confirmation: conf })
            });
            const data = await response.json().catch(() => ({}));

            if (!response.ok) {
                showAlert(data.message || "Échec du changement de mot de passe.");
                return;
            }

            // Met a jour le profil stocke (l'utilisateur n'a plus a changer).
            utilisateur.doitChangerMotDePasse = false;
            localStorage.setItem("utilisateur", JSON.stringify(utilisateur));

            showAlert("Mot de passe défini. Redirection...", "success");
            redirigerSelonRole(utilisateur.role);
        } catch (err) {
            showAlert("Impossible de joindre le serveur. Réessayez plus tard.");
        } finally {
            submitBtn.disabled = false;
            submitBtn.textContent = ancien;
        }
    });
})();
