/* =========================================================================
   Page de depot d'un livrable (etudiant).
   - Affiche le delai et les versions deja deposees (statut + commentaires).
   - Permet de televerser une nouvelle version (versionnement automatique).
   ========================================================================= */

(function () {
    "use strict";

    const params = new URLSearchParams(window.location.search);
    const livrableId = params.get("id");
    if (!livrableId) {
        window.location.href = "/etudiant-dashboard.html";
        return;
    }

    const delaiEl = document.getElementById("delai");
    const titreEl = document.getElementById("livrableTitre");
    const versionsEl = document.getElementById("versionsListe");
    const feedback = document.getElementById("feedback");
    const uploadBtn = document.getElementById("uploadBtn");
    const fileInput = document.getElementById("fileInput");
    const fileName = document.getElementById("fileName");

    const LIBELLES = {
        VALIDE: "validé", REJETE: "corrigé", SOUMIS: "soumis",
        EN_REVISION: "en révision", EN_ATTENTE: "en attente"
    };
    const ICONES = {
        VALIDE: "bi-check-lg st-VALIDE", REJETE: "bi-x-lg st-REJETE",
        SOUMIS: "bi-send st-SOUMIS", EN_REVISION: "bi-clock-history st-EN_REVISION",
        EN_ATTENTE: "bi-hourglass st-EN_ATTENTE"
    };

    function formaterDate(iso) {
        if (!iso) { return "-"; }
        return new Date(iso).toLocaleDateString("fr-FR");
    }

    function afficher(message, ok) {
        feedback.textContent = message;
        feedback.className = "depot-feedback " + (ok ? "ok" : "err");
    }

    function rendre(livrable) {
        titreEl.textContent = livrable.nom;
        delaiEl.textContent = livrable.dateLimite ? formaterDate(livrable.dateLimite) : "non défini";

        versionsEl.innerHTML = "";
        if (!livrable.soumissions || livrable.soumissions.length === 0) {
            versionsEl.innerHTML = '<p class="retour-vide">Aucune version déposée pour le moment.</p>';
            return;
        }
        livrable.soumissions.forEach(function (s) {
            const ligne = document.createElement("div");
            ligne.className = "version-ligne";

            const statut = s.statut || "SOUMIS";
            const icone = ICONES[statut] || "bi-hourglass";
            const libelle = LIBELLES[statut] || statut;

            const lien = s.fichierUrl
                ? '<button class="dl-inline" data-url="' + s.fichierUrl + '" title="Télécharger"><i class="bi bi-download"></i></button>'
                : '';

            let retour = "";
            if (s.commentaires && s.commentaires.length > 0) {
                const txt = s.commentaires[s.commentaires.length - 1].contenu.replace(/"/g, "&quot;");
                retour = ' <button class="btn-voir-commentaire" data-com="' + txt + '">commentaire de l\'encadrant</button>';
            }

            ligne.innerHTML =
                '<span class="version-nom">' + livrable.nom + ' version' + s.numeroVersion +
                ' déposé le: ' + formaterDate(s.dateDepot) + ' ' + lien + '</span>' +
                '<span class="version-statut"><i class="bi ' + icone + '"></i> ' + libelle + '</span>' +
                retour;

            versionsEl.appendChild(ligne);
        });

        versionsEl.querySelectorAll(".btn-voir-commentaire").forEach(function (btn) {
            btn.addEventListener("click", function () {
                alert("Commentaire de l'encadrant :\n\n" + btn.getAttribute("data-com"));
            });
        });

        // Telechargement protege (token JWT)
        versionsEl.querySelectorAll(".dl-inline").forEach(function (btn) {
            btn.addEventListener("click", function () {
                telechargerFichier(btn.getAttribute("data-url"), btn);
            });
        });
    }

    /** Telecharge un fichier protege en envoyant le token JWT. */
    async function telechargerFichier(url, btn) {
        const ancien = btn.innerHTML;
        btn.disabled = true;
        btn.innerHTML = '<i class="bi bi-hourglass-split"></i>';
        try {
            const response = await fetch(url, {
                headers: { "Authorization": "Bearer " + Etudiant.getToken() }
            });
            if (!response.ok) {
                throw new Error("Téléchargement impossible (" + response.status + ")");
            }
            let nom = "livrable";
            const dispo = response.headers.get("Content-Disposition");
            if (dispo) {
                const m = dispo.match(/filename="?([^"]+)"?/);
                if (m) { nom = m[1]; }
            }
            const blob = await response.blob();
            const objectUrl = window.URL.createObjectURL(blob);
            const a = document.createElement("a");
            a.href = objectUrl;
            a.download = nom;
            document.body.appendChild(a);
            a.click();
            a.remove();
            window.URL.revokeObjectURL(objectUrl);
        } catch (e) {
            alert("Échec du téléchargement : " + e.message);
        } finally {
            btn.disabled = false;
            btn.innerHTML = ancien;
        }
    }

    async function charger() {
        try {
            const livrable = await Etudiant.api("/etudiant/livrables/" + livrableId);
            rendre(livrable);
        } catch (e) {
            afficher(e.message || "Erreur de chargement", false);
        }
    }

    uploadBtn.addEventListener("click", function () { fileInput.click(); });

    fileInput.addEventListener("change", async function () {
        const fichier = fileInput.files[0];
        if (!fichier) { return; }
        fileName.textContent = fichier.name;

        const formData = new FormData();
        formData.append("fichier", fichier);

        try {
            await Etudiant.api("/etudiant/livrables/" + livrableId + "/deposer",
                { method: "POST", isForm: true, body: formData });
            afficher("Le livrable a été soumis avec succès.", true);
            fileInput.value = "";
            fileName.textContent = "";
            charger();
        } catch (e) {
            // Reprend le message de la maquette en cas d'echec
            afficher("Le livrable n'est pas soumis avec succès. " + (e.message || ""), false);
        }
    });

    charger();
})();
