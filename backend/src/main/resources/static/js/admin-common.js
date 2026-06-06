/* =========================================================================
   Fonctions communes a l'espace administrateur :
   - garde d'authentification (role ADMIN)
   - helper d'appel API avec le token JWT
   - comportement de l'en-tete (menu "Nouveau", repli de la barre laterale)
   ========================================================================= */

const Admin = (function () {
    "use strict";

    const API_BASE = "/api";

    /** Recupere le token JWT stocke a la connexion. */
    function getToken() {
        return localStorage.getItem("token");
    }

    /** Recupere l'utilisateur connecte (objet) ou null. */
    function getUser() {
        try {
            return JSON.parse(localStorage.getItem("utilisateur") || "null");
        } catch (e) {
            return null;
        }
    }

    /**
     * Verifie qu'un utilisateur est connecte.
     * Si "ADMIN" est requis et que le role differe, on previent simplement
     * (on ne bloque pas en mode demo pour faciliter la visualisation).
     */
    function requireAuth(roleAttendu) {
        const token = getToken();
        const user = getUser();
        if (!token || !user) {
            // Pas connecte : on laisse visualiser, mais l'API renverra 401.
            return null;
        }
        if (roleAttendu && user.role !== roleAttendu) {
            console.warn("Role attendu:", roleAttendu, "role courant:", user.role);
        }
        return user;
    }

    /** Appel API JSON avec en-tete Authorization. */
    async function api(path, options) {
        options = options || {};
        const headers = options.headers || {};
        headers["Content-Type"] = "application/json";
        const token = getToken();
        if (token) {
            headers["Authorization"] = "Bearer " + token;
        }
        const response = await fetch(API_BASE + path, {
            method: options.method || "GET",
            headers: headers,
            body: options.body ? JSON.stringify(options.body) : undefined
        });
        let data = null;
        try {
            data = await response.json();
        } catch (e) {
            data = null;
        }
        if (!response.ok) {
            const message = (data && data.message) ? data.message : "Erreur " + response.status;
            const err = new Error(message);
            err.status = response.status;
            err.data = data;
            throw err;
        }
        return data;
    }

    function logout() {
        localStorage.removeItem("token");
        localStorage.removeItem("utilisateur");
        window.location.href = "/login.html";
    }

    /** Initialise les comportements communs de l'en-tete / barre laterale. */
    function initShell() {
        const user = getUser();
        if (user) {
            const nameEl = document.getElementById("adminName");
            if (nameEl) {
                nameEl.innerHTML = (user.prenom || "") + "<br>" + (user.nom || "");
            }
        }

        // Menu deroulant "Nouveau"
        const nouveauBtn = document.getElementById("nouveauBtn");
        const dropdown = document.getElementById("nouveauDropdown");
        if (nouveauBtn && dropdown) {
            nouveauBtn.addEventListener("click", function (e) {
                e.stopPropagation();
                dropdown.classList.toggle("open");
            });
            document.addEventListener("click", function () {
                dropdown.classList.remove("open");
            });
        }

        // Repli de la barre laterale
        const menuToggle = document.getElementById("menuToggle");
        const shell = document.getElementById("adminShell");
        if (menuToggle && shell) {
            menuToggle.addEventListener("click", function () {
                shell.classList.toggle("collapsed");
            });
        }

        // Icone utilisateur -> ouvre le menu de profil
        const userIcon = document.querySelector(".topbar-user");
        if (userIcon) {
            userIcon.title = "Mon profil";
            construireMenuProfil(userIcon);
        }

        // Remplit dynamiquement les sous-listes "Encadrants" et "Groupes"
        chargerListesSidebar();
    }

    /** Libelle lisible d'un role. */
    function libelleRole(role) {
        switch (role) {
            case "ADMIN": return "Administrateur";
            case "ENCADRANT": return "Encadrant";
            case "ETUDIANT": return "Etudiant";
            default: return role || "";
        }
    }

    /**
     * Construit le menu de profil affiche au clic sur l'icone utilisateur :
     * avatar, nom complet, email, role, et actions (mot de passe, deconnexion).
     */
    function construireMenuProfil(userIcon) {
        const user = getUser();

        // Conteneur positionne relativement a l'icone
        const wrapper = document.createElement("div");
        wrapper.className = "profil-menu";

        const nomComplet = user ? (user.prenom + " " + user.nom) : "Utilisateur";
        const email = user ? user.email : "";
        const role = user ? libelleRole(user.role) : "";

        wrapper.innerHTML =
            '<div class="profil-dropdown" id="profilDropdown">' +
                '<div class="profil-head">' +
                    '<i class="bi bi-person-circle profil-avatar"></i>' +
                    '<div class="profil-id">' +
                        '<div class="profil-nom">' + nomComplet + '</div>' +
                        '<div class="profil-email">' + email + '</div>' +
                        '<span class="profil-role">' + role + '</span>' +
                    '</div>' +
                '</div>' +
                '<div class="profil-actions">' +
                    '<a href="/changer-mot-de-passe.html"><i class="bi bi-key"></i> Changer mot de passe</a>' +
                    '<button type="button" id="profilLogout"><i class="bi bi-box-arrow-right"></i> Se deconnecter</button>' +
                '</div>' +
            '</div>';

        // Place le menu juste apres l'icone, dans un conteneur relatif
        userIcon.parentElement.style.position = userIcon.parentElement.style.position || "relative";
        userIcon.insertAdjacentElement("afterend", wrapper);

        const dropdown = wrapper.querySelector("#profilDropdown");

        userIcon.addEventListener("click", function (e) {
            e.stopPropagation();
            dropdown.classList.toggle("open");
        });
        document.addEventListener("click", function () {
            dropdown.classList.remove("open");
        });
        dropdown.addEventListener("click", function (e) {
            e.stopPropagation();
        });

        const logoutBtn = wrapper.querySelector("#profilLogout");
        if (logoutBtn) {
            logoutBtn.addEventListener("click", function () {
                logout();
            });
        }
    }

    /** Trouve le <li> de la barre laterale contenant une icone donnee. */
    function trouverNavLi(iconClass) {
        const liens = document.querySelectorAll(".sidebar-nav > li > a");
        for (let i = 0; i < liens.length; i++) {
            if (liens[i].querySelector("i." + iconClass)) {
                return liens[i].parentElement;
            }
        }
        return null;
    }

    /** Garantit la presence d'une sous-liste <ul class="sidebar-sub"> dans un <li>. */
    function assurerSousListe(li, id) {
        if (!li) {
            return null;
        }
        let ul = li.querySelector("ul.sidebar-sub");
        if (!ul) {
            ul = document.createElement("ul");
            ul.className = "sidebar-sub";
            li.appendChild(ul);
        }
        ul.id = id;
        return ul;
    }

    /**
     * Rend une entree de navigation pliable : un clic sur l'entete affiche
     * ou masque sa sous-liste (chevron ">" de la maquette).
     */
    function rendrePliable(li, ul) {
        if (!li || !ul) {
            return;
        }
        const lien = li.querySelector("a");
        if (!lien || lien.dataset.pliableInit === "1") {
            return;
        }
        lien.dataset.pliableInit = "1";

        // Ajoute un chevron si absent
        if (!lien.querySelector(".sidebar-chevron")) {
            const chev = document.createElement("i");
            chev.className = "bi bi-chevron-right sidebar-chevron";
            lien.appendChild(chev);
        }

        // Si le lien ne mene nulle part (#), le clic sert juste a plier/deplier
        const inerte = (lien.getAttribute("href") === "#" || !lien.getAttribute("href"));
        lien.addEventListener("click", function (e) {
            if (inerte) {
                e.preventDefault();
            }
            li.classList.toggle("open");
        });
    }

    /**
     * Charge les encadrants et les groupes crees par l'admin et les affiche
     * sous les entrees "Encadrants" et "Groupes" de la barre laterale.
     */
    async function chargerListesSidebar() {
        const liEnc = trouverNavLi("bi-person-badge");
        const liGrp = trouverNavLi("bi-people-fill");
        const ulEnc = assurerSousListe(liEnc, "sidebarEncadrants");
        const ulGrp = assurerSousListe(liGrp, "sidebarGroupes");

        // Rend les entetes "Encadrants" / "Groupes" pliables (chevron de la maquette)
        rendrePliable(liEnc, ulEnc);
        rendrePliable(liGrp, ulGrp);

        if (ulEnc) {
            try {
                const encadrants = await api("/admin/encadrants");
                ulEnc.innerHTML = "";
                if (!encadrants || encadrants.length === 0) {
                    ulEnc.innerHTML = '<li class="sidebar-sub-empty">aucun encadrant</li>';
                } else {
                    encadrants.forEach(function (e) {
                        const li = document.createElement("li");
                        li.innerHTML = '<span>' + e.prenom + ' ' + e.nom + '</span>'
                            + '<i class="bi bi-person-lines-fill"></i>';
                        li.title = e.email;
                        ulEnc.appendChild(li);
                    });
                }
                if (liEnc) { liEnc.classList.add("open"); }
            } catch (err) {
                // Non connecte ou API indisponible : on garde le contenu existant.
            }
        }

        if (ulGrp) {
            try {
                const groupes = await api("/admin/groupes");
                ulGrp.innerHTML = "";
                if (!groupes || groupes.length === 0) {
                    ulGrp.innerHTML = '<li class="sidebar-sub-empty">aucun groupe</li>';
                } else {
                    groupes.forEach(function (g) {
                        const li = document.createElement("li");
                        li.textContent = g.nom;
                        if (g.encadrantNomComplet) {
                            li.title = "Encadrant : " + g.encadrantNomComplet;
                        }
                        ulGrp.appendChild(li);
                    });
                }
                if (liGrp) { liGrp.classList.add("open"); }
            } catch (err) {
                // idem
            }
        }
    }

    return {
        API_BASE: API_BASE,
        getToken: getToken,
        getUser: getUser,
        requireAuth: requireAuth,
        api: api,
        logout: logout,
        initShell: initShell
    };
})();

document.addEventListener("DOMContentLoaded", function () {
    Admin.initShell();
});
