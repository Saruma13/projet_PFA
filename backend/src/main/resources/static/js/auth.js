/* =========================================================================
   Logique de la page de connexion.
   Appelle POST /api/auth/login, stocke le JWT et redirige vers le tableau
   de bord correspondant au role.
   ========================================================================= */

(function () {
    "use strict";

    const API_BASE = "/api";
    const form = document.getElementById("loginForm");
    const emailInput = document.getElementById("email");
    const passwordInput = document.getElementById("motDePasse");
    const submitBtn = document.getElementById("submitBtn");
    const alertBox = document.getElementById("alertBox");
    const togglePassword = document.getElementById("togglePassword");
    const forgotLink = document.getElementById("forgotLink");

    // Si un token valide existe deja, on evite de reafficher le login.
    if (localStorage.getItem("token")) {
        // Optionnel : redirection automatique. Laisse l'utilisateur se reconnecter sinon.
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

    // Afficher / masquer le mot de passe
    togglePassword.addEventListener("click", function () {
        const isPassword = passwordInput.type === "password";
        passwordInput.type = isPassword ? "text" : "password";
        togglePassword.querySelector("i").className = isPassword ? "bi bi-eye-slash" : "bi bi-eye";
    });

    forgotLink.addEventListener("click", function (e) {
        e.preventDefault();
        showAlert("Contactez l'administrateur pour reinitialiser votre mot de passe.", "info");
    });

    function redirigerSelonRole(role) {
        // Redirection vers l'espace correspondant au role.
        // Les espaces encadrant / etudiant seront ajoutes aux etapes suivantes.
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

    form.addEventListener("submit", async function (e) {
        e.preventDefault();
        hideAlert();

        const email = emailInput.value.trim();
        const motDePasse = passwordInput.value;

        if (!email || !motDePasse) {
            showAlert("Veuillez saisir votre email et votre mot de passe.");
            return;
        }

        submitBtn.disabled = true;
        const ancienTexte = submitBtn.textContent;
        submitBtn.textContent = "Connexion...";

        try {
            const response = await fetch(API_BASE + "/auth/login", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ email: email, motDePasse: motDePasse })
            });

            const data = await response.json().catch(() => ({}));

            if (!response.ok) {
                const msg = data.message || "Echec de la connexion.";
                showAlert(msg);
                return;
            }

            // Stockage du token et du profil
            localStorage.setItem("token", data.token);
            localStorage.setItem("utilisateur", JSON.stringify(data.utilisateur));

            // Premier login : l'utilisateur doit d'abord changer son mot de passe.
            if (data.utilisateur.doitChangerMotDePasse) {
                showAlert("Premiere connexion : veuillez changer votre mot de passe.", "success");
                window.location.href = "/premier-mot-de-passe.html";
                return;
            }

            showAlert("Connexion reussie. Redirection...", "success");
            redirigerSelonRole(data.utilisateur.role);
        } catch (err) {
            showAlert("Impossible de joindre le serveur. Reessayez plus tard.");
        } finally {
            submitBtn.disabled = false;
            submitBtn.textContent = ancienTexte;
        }
    });
})();
