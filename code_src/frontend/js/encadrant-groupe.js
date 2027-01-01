/* =========================================================================
   Detail d'un groupe pour l'encadrant : membres, projet, et tableau des
   livrables deposes avec actions valider (cocher) / rejeter (croix).
   ========================================================================= */

(function () {
    "use strict";

    const params = new URLSearchParams(window.location.search);
    const groupeId = params.get("id");

    if (!groupeId) {
        window.location.href = "/encadrant-dashboard.html";
        return;
    }

    const membresListe = document.getElementById("membresListe");
    const projetNom = document.getElementById("projetNom");
    const tbody = document.getElementById("soumissionsBody");
    const titre = document.getElementById("groupeTitre");

    function formaterDate(iso) {
        if (!iso) { return "-"; }
        const d = new Date(iso);
        return d.toLocaleDateString("fr-FR") + " " +
            d.toLocaleTimeString("fr-FR", { hour: "2-digit", minute: "2-digit" });
    }

    function rendreEntete(detail) {
        titre.textContent = "Groupe " + detail.nom;
        projetNom.textContent = detail.nom || "-";

        membresListe.innerHTML = "";
        if (!detail.membres || detail.membres.length === 0) {
            membresListe.innerHTML = "<li>(aucun membre)</li>";
        } else {
            detail.membres.forEach(function (m) {
                const li = document.createElement("li");
                li.textContent = "- " + m.nomComplet;
                li.title = m.email;
                membresListe.appendChild(li);
            });
        }
    }

    function rendreSoumissions(soumissions) {
        tbody.innerHTML = "";
        if (!soumissions || soumissions.length === 0) {
            tbody.innerHTML = '<tr><td colspan="4" class="table-vide">Aucun livrable déposé pour ce groupe.</td></tr>';
            return;
        }
        soumissions.forEach(function (s) {
            const tr = document.createElement("tr");

            // Colonne 1 : nom du livrable + bouton telechargement
            const td1 = document.createElement("td");
            const cell = document.createElement("div");
            cell.className = "livrable-cell";
            cell.innerHTML = '<span>' +
                (s.livrableNom || "Livrable") +
                (s.numeroVersion ? ' <small>(v' + s.numeroVersion + ')</small>' : '') +
                '</span>';

            const dlBtn = document.createElement("button");
            dlBtn.className = "dl-btn";
            dlBtn.innerHTML = '<i class="bi bi-download"></i>';
            if (s.fichierUrl) {
                dlBtn.title = "Télécharger le document";
                dlBtn.addEventListener("click", function () {
                    telechargerFichier(s.fichierUrl, dlBtn);
                });
            } else {
                dlBtn.title = "Aucun fichier";
                dlBtn.disabled = true;
            }
            cell.appendChild(dlBtn);
            td1.appendChild(cell);

            // Colonne 2 : membre ayant depose le livrable
            const td2membre = document.createElement("td");
            td2membre.textContent = s.etudiantNomComplet || "-";

            // Colonne 3 : date de depot
            const td2 = document.createElement("td");
            td2.textContent = formaterDate(s.dateDepot);

            // Colonne 4 : actions selon le statut
            const td3 = document.createElement("td");
            td3.appendChild(construireActions(s));

            tr.appendChild(td1);
            tr.appendChild(td2membre);
            tr.appendChild(td2);
            tr.appendChild(td3);
            tbody.appendChild(tr);

            // Ligne supplementaire : commentaires existants (si presents)
            if (s.commentaires && s.commentaires.length > 0) {
                const trc = document.createElement("tr");
                const tdc = document.createElement("td");
                tdc.colSpan = 4;
                tdc.className = "commentaires-cell";
                tdc.innerHTML = s.commentaires.map(function (c) {
                    return '<div class="commentaire-item"><i class="bi bi-chat-left-text"></i> '
                        + c.contenu + ' <small>- ' + (c.auteur || '') + '</small></div>';
                }).join("");
                trc.appendChild(tdc);
                tbody.appendChild(trc);
            }
        });
    }

    /**
     * Telecharge un fichier protege en envoyant le token JWT (un simple lien
     * <a download> ne peut pas porter l'en-tete Authorization, d'ou ce fetch).
     */
    async function telechargerFichier(url, btn) {
        const ancien = btn.innerHTML;
        btn.disabled = true;
        btn.innerHTML = '<i class="bi bi-hourglass-split"></i>';
        try {
            const response = await fetch(url, {
                headers: { "Authorization": "Bearer " + Encadrant.getToken() }
            });
            if (!response.ok) {
                throw new Error("Téléchargement impossible (" + response.status + ")");
            }
            // Nom de fichier propose par le serveur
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

    /** Construit la cellule d'actions selon le statut de la soumission. */
    function construireActions(s) {
        const wrap = document.createElement("div");
        wrap.className = "actions-cell";

        if (s.statut === "VALIDE") {
            // Badge "Validé" + fleche annuler
            wrap.innerHTML = '<span class="badge-etat badge-valide">Validé</span>';
            wrap.appendChild(boutonAnnuler(s.id));
        } else if (s.statut === "REJETE") {
            // Badge "A corriger" + bouton commentaire + fleche annuler
            wrap.innerHTML = '<span class="badge-etat badge-corriger">À corriger</span>';
            const btnCom = document.createElement("button");
            btnCom.className = "btn-commentaire";
            btnCom.textContent = "commentaire";
            btnCom.addEventListener("click", function () { commenter(s.id); });
            wrap.appendChild(btnCom);
            wrap.appendChild(boutonAnnuler(s.id));
        } else {
            // Pas encore evaluee : valider (cocher) / rejeter (croix)
            const btnV = document.createElement("button");
            btnV.className = "action-btn action-valider";
            btnV.innerHTML = '<i class="bi bi-check-lg"></i>';
            btnV.title = "Valider";
            btnV.addEventListener("click", function () { valider(s.id); });

            const btnR = document.createElement("button");
            btnR.className = "action-btn action-rejeter";
            btnR.innerHTML = '<i class="bi bi-x-lg"></i>';
            btnR.title = "Marquer à corriger";
            btnR.addEventListener("click", function () { rejeter(s.id); });

            wrap.appendChild(btnV);
            wrap.appendChild(btnR);
        }
        return wrap;
    }

    function boutonAnnuler(id) {
        const btn = document.createElement("button");
        btn.className = "btn-annuler";
        btn.title = "Annuler / revenir en arrière";
        btn.innerHTML = '<i class="bi bi-arrow-counterclockwise"></i>';
        btn.addEventListener("click", function () { reinitialiser(id); });
        return btn;
    }

    async function charger() {
        try {
            const detail = await Encadrant.api("/encadrant/groupes/" + groupeId);
            rendreEntete(detail);
            rendreSoumissions(detail.soumissions);
        } catch (e) {
            tbody.innerHTML = '<tr><td colspan="4" class="table-vide">' +
                (e.message || "Erreur de chargement") + '</td></tr>';
        }
    }

    async function valider(id) {
        if (!confirm("Valider ce livrable ?")) { return; }
        try {
            await Encadrant.api("/encadrant/soumissions/" + id + "/valider", { method: "POST" });
            charger();
        } catch (e) {
            alert("Échec : " + e.message);
        }
    }

    async function rejeter(id) {
        // Le bouton croix passe la soumission en "A corriger" (sans motif obligatoire).
        try {
            await Encadrant.api("/encadrant/soumissions/" + id + "/rejeter", { method: "POST" });
            charger();
        } catch (e) {
            alert("Échec : " + e.message);
        }
    }

    async function reinitialiser(id) {
        try {
            await Encadrant.api("/encadrant/soumissions/" + id + "/reinitialiser", { method: "POST" });
            charger();
        } catch (e) {
            alert("Échec : " + e.message);
        }
    }

    async function commenter(id) {
        const contenu = prompt("Votre commentaire pour l'étudiant :");
        if (contenu === null) { return; }
        if (!contenu.trim()) {
            alert("Le commentaire ne peut pas être vide.");
            return;
        }
        try {
            await Encadrant.api("/encadrant/soumissions/" + id + "/commentaires",
                { method: "POST", body: { contenu: contenu.trim() } });
            charger();
        } catch (e) {
            alert("Échec : " + e.message);
        }
    }

    charger();
})();
