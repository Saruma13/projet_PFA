/* =========================================================================
   Tableau de bord etudiant : en-tete Projet + tableau des livrables
   (Livrables / Statut / Retour de l'encadrant).
   ========================================================================= */

(function () {
    "use strict";

    const ICONES = {
        VALIDE: "bi-check-lg",
        REJETE: "bi-x-lg",
        SOUMIS: "bi-send",
        EN_REVISION: "bi-clock-history",
        EN_ATTENTE: "bi-hourglass"
    };
    const LIBELLES = {
        VALIDE: "Validé",
        REJETE: "Corrigé",
        SOUMIS: "Soumis",
        EN_REVISION: "En révision",
        EN_ATTENTE: "En attente"
    };

    async function chargerProjet() {
        try {
            const p = await Etudiant.api("/etudiant/projet");
            document.getElementById("projetTitre").textContent = p.titre || "-";
            document.getElementById("projetDescription").textContent = p.description || "-";
        } catch (e) {
            document.getElementById("projetTitre").textContent = "(aucun projet)";
            document.getElementById("projetDescription").textContent = e.message || "-";
        }
    }

    function derniereSoumissionAvecCommentaire(livrable) {
        if (!livrable.soumissions) { return null; }
        for (let i = livrable.soumissions.length - 1; i >= 0; i--) {
            const s = livrable.soumissions[i];
            if (s.commentaires && s.commentaires.length > 0) { return s; }
        }
        return null;
    }

    function rendreLivrables(livrables) {
        const body = document.getElementById("boardBody");
        body.innerHTML = "";
        if (!livrables || livrables.length === 0) {
            body.innerHTML = '<p class="table-vide">Aucun livrable attendu pour le moment.</p>';
            return;
        }
        livrables.forEach(function (l) {
            const row = document.createElement("div");
            row.className = "etu-board-row";

            const statut = l.statutCourant || "EN_ATTENTE";
            const icone = ICONES[statut] || "bi-hourglass";
            const libelle = LIBELLES[statut] || statut;

            // Colonne retour encadrant
            const com = derniereSoumissionAvecCommentaire(l);
            let retourHtml;
            if (com) {
                const txt = com.commentaires[com.commentaires.length - 1].contenu.replace(/"/g, "&quot;");
                retourHtml = '<button class="btn-voir-commentaire" data-com="' + txt + '">commentaire de l\'encadrant</button>';
            } else {
                retourHtml = '<span class="retour-vide">-</span>';
            }

            row.innerHTML =
                '<div class="etu-livrable-nom"><a href="/etudiant-livrable.html?id=' + l.id + '">' + l.nom + '</a></div>' +
                '<div class="etu-statut st-' + statut + '">' + libelle + ' <i class="bi ' + icone + '"></i></div>' +
                '<div class="etu-retour">' + retourHtml + '</div>';

            body.appendChild(row);
        });

        // Affichage des commentaires
        body.querySelectorAll(".btn-voir-commentaire").forEach(function (btn) {
            btn.addEventListener("click", function () {
                alert("Commentaire de l'encadrant :\n\n" + btn.getAttribute("data-com"));
            });
        });
    }

    async function chargerLivrables() {
        try {
            const livrables = await Etudiant.api("/etudiant/livrables");
            rendreLivrables(livrables);
        } catch (e) {
            document.getElementById("boardBody").innerHTML =
                '<p class="table-vide">' + (e.message || "Erreur de chargement") + '</p>';
        }
    }

    chargerProjet();
    chargerLivrables();
})();
