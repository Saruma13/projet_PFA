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

        // S'assure que le lien "Traçabilité" est present dans la barre laterale.
        assurerLienJournal();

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

        // Active la recherche globale dans l'en-tete
        initRecherche();
    }

    // =====================================================================
    //  RECHERCHE GLOBALE (en-tete admin)
    //  Indexe encadrants, etudiants, groupes, promotions et livrables,
    //  puis filtre selon la saisie (insensible casse/accents).
    // =====================================================================
    let indexRecherche = null;

    /** Normalise une chaine : minuscules + suppression des accents. */
    function normaliser(s) {
        return (s || "")
            .toString()
            .toLowerCase()
            .normalize("NFD")
            .replace(/[\u0300-\u036f]/g, "");
    }

    /** Construit (une seule fois) l'index des entites recherchables. */
    async function construireIndex() {
        if (indexRecherche) { return indexRecherche; }
        const items = [];
        const ajouter = function (libelle, type, url, sousTitre) {
            items.push({ libelle: libelle, type: type, url: url, sousTitre: sousTitre || "" });
        };
        try {
            const enc = await api("/admin/encadrants");
            (enc || []).forEach(function (e) {
                ajouter(e.prenom + " " + e.nom, "Encadrant", "/admin-encadrant.html", e.email);
            });
        } catch (e) { /* ignore */ }
        try {
            const etu = await api("/admin/etudiants");
            (etu || []).forEach(function (e) {
                ajouter(e.prenom + " " + e.nom, "Étudiant", "/admin-eleve.html", e.email);
            });
        } catch (e) { /* ignore */ }
        try {
            const grp = await api("/admin/groupes");
            (grp || []).forEach(function (g) {
                ajouter(g.nom, "Groupe", "/admin-groupe.html", g.encadrantNomComplet || "");
            });
        } catch (e) { /* ignore */ }
        try {
            const promos = await api("/admin/promotions");
            (promos || []).forEach(function (p) {
                ajouter(p.libelle, "Promotion",
                    "/admin-archive-promotion.html?id=" + encodeURIComponent(p.id),
                    p.anneeAcademique ? (p.anneeAcademique + "/" + (p.anneeAcademique + 1)) : "");
            });
        } catch (e) { /* ignore */ }
        try {
            const livs = await api("/admin/livrables");
            (livs || []).forEach(function (l) {
                ajouter(l.nom, "Livrable", "/admin-livrable.html", l.projetNom || "");
            });
        } catch (e) { /* ignore */ }

        indexRecherche = items;
        return items;
    }

    /** Filtre l'index selon la requete (tous les mots doivent matcher). */
    function rechercher(items, requete) {
        const mots = normaliser(requete).split(/\s+/).filter(Boolean);
        if (mots.length === 0) { return []; }
        return items.filter(function (it) {
            const cible = normaliser(it.libelle + " " + it.type + " " + it.sousTitre);
            return mots.every(function (m) { return cible.indexOf(m) !== -1; });
        }).slice(0, 8);
    }

    function initRecherche() {
        const input = document.getElementById("globalSearch")
            || document.querySelector(".topbar-search input");
        if (!input) { return; }

        // Conteneur de resultats (cree si absent)
        let box = document.getElementById("searchResults");
        if (!box) {
            box = document.createElement("div");
            box.id = "searchResults";
            box.className = "search-results";
            input.parentElement.appendChild(box);
        }

        let timer = null;
        input.addEventListener("input", function () {
            const q = input.value.trim();
            clearTimeout(timer);
            if (q.length < 1) { box.classList.remove("open"); box.innerHTML = ""; return; }
            timer = setTimeout(async function () {
                const items = await construireIndex();
                const res = rechercher(items, q);
                box.innerHTML = "";
                if (res.length === 0) {
                    box.innerHTML = '<div class="search-empty">Aucun resultat</div>';
                } else {
                    res.forEach(function (r) {
                        const a = document.createElement("a");
                        a.className = "search-item";
                        a.href = r.url;
                        a.innerHTML = '<span class="search-type">' + r.type + '</span>'
                            + '<span class="search-lib">' + r.libelle + '</span>'
                            + (r.sousTitre ? '<small class="search-sub">' + r.sousTitre + '</small>' : '');
                        box.appendChild(a);
                    });
                }
                box.classList.add("open");
            }, 180);
        });

        document.addEventListener("click", function (e) {
            if (!input.parentElement.contains(e.target)) {
                box.classList.remove("open");
            }
        });
    }

    /** Libelle lisible d'un role. */
    function libelleRole(role) {
        switch (role) {
            case "ADMIN": return "Administrateur";
            case "ENCADRANT": return "Encadrant";
            case "ETUDIANT": return "Étudiant";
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
                    '<button type="button" id="profilLogout"><i class="bi bi-box-arrow-right"></i> Se déconnecter</button>' +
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

    /**
     * Ajoute le lien "Traçabilité" a la fin de la barre laterale s'il n'y est
     * pas deja (permet d'avoir le lien sur toutes les pages admin sans modifier
     * chaque fichier HTML).
     */
    function assurerLienJournal() {
        const nav = document.querySelector(".sidebar-nav");
        if (!nav || nav.querySelector('a[href="/admin-journal.html"]')) {
            return;
        }
        const li = document.createElement("li");
        li.innerHTML = '<a href="/admin-journal.html">' +
            '<i class="bi bi-clock-history"></i> Traçabilité</a>';
        nav.appendChild(li);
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
