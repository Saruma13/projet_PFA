/* =========================================================================
   Fonctions communes a l'espace encadrant :
   - garde d'authentification + helper d'appel API (JWT)
   - en-tete : menu profil, cloche de notifications
   - barre laterale : liste des groupes supervises
   ========================================================================= */

const Encadrant = (function () {
    "use strict";

    const API_BASE = "/api";

    function getToken() {
        return localStorage.getItem("token");
    }

    function getUser() {
        try {
            return JSON.parse(localStorage.getItem("utilisateur") || "null");
        } catch (e) {
            return null;
        }
    }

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
        try { data = await response.json(); } catch (e) { data = null; }
        if (!response.ok) {
            const message = (data && data.message) ? data.message : "Erreur " + response.status;
            const err = new Error(message);
            err.status = response.status;
            throw err;
        }
        return data;
    }

    function logout() {
        localStorage.removeItem("token");
        localStorage.removeItem("utilisateur");
        window.location.href = "/login.html";
    }

    function libelleRole(role) {
        switch (role) {
            case "ADMIN": return "Administrateur";
            case "ENCADRANT": return "Encadrant";
            case "ETUDIANT": return "Étudiant";
            default: return role || "";
        }
    }

    // ---------- Menu de profil ----------
    function construireMenuProfil(userIcon) {
        const user = getUser();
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

        userIcon.insertAdjacentElement("afterend", wrapper);
        const dropdown = wrapper.querySelector("#profilDropdown");

        userIcon.addEventListener("click", function (e) {
            e.stopPropagation();
            dropdown.classList.toggle("open");
        });
        document.addEventListener("click", function () {
            dropdown.classList.remove("open");
        });
        dropdown.addEventListener("click", function (e) { e.stopPropagation(); });

        const logoutBtn = wrapper.querySelector("#profilLogout");
        if (logoutBtn) {
            logoutBtn.addEventListener("click", logout);
        }
    }

    // ---------- Cloche de notifications ----------
    async function initNotifications() {
        const bell = document.getElementById("notifBell");
        const dropdown = document.getElementById("notifDropdown");
        const liste = document.getElementById("notifListe");
        const badge = document.getElementById("notifBadge");
        if (!bell || !dropdown) {
            return;
        }

        bell.addEventListener("click", function (e) {
            e.stopPropagation();
            const ouvert = dropdown.classList.toggle("open");
            // A l'ouverture, marquer les notifications comme lues (badge -> 0)
            if (ouvert) {
                marquerLues();
            }
        });
        document.addEventListener("click", function () {
            dropdown.classList.remove("open");
        });
        dropdown.addEventListener("click", function (e) { e.stopPropagation(); });

        // Marque les notifications comme lues cote serveur puis masque le badge.
        async function marquerLues() {
            if (!badge || badge.style.display === "none") {
                return; // rien a marquer
            }
            try {
                await api("/notifications/marquer-lues", { method: "POST" });
            } catch (e) { /* hors ligne : on masque quand meme le badge */ }
            badge.style.display = "none";
            // Met a jour visuellement les items
            liste.querySelectorAll(".notif-item.non-lue").forEach(function (el) {
                el.classList.remove("non-lue");
            });
        }

        let notifs;
        try {
            notifs = await api("/encadrant/notifications");
        } catch (e) {
            notifs = [];
        }

        liste.innerHTML = "";
        const nonLues = (notifs || []).filter(function (n) { return !n.estLue; }).length;
        if (badge) {
            if (nonLues > 0) {
                badge.textContent = nonLues;
                badge.style.display = "inline-block";
            } else {
                badge.style.display = "none";
            }
        }

        if (!notifs || notifs.length === 0) {
            liste.innerHTML = '<div class="notif-vide">Aucune notification</div>';
            return;
        }
        notifs.forEach(function (n) {
            const item = document.createElement("div");
            item.className = "notif-item" + (n.estLue ? "" : " non-lue");
            item.innerHTML = '<i class="bi bi-chat-left-dots"></i><span>' + n.message + '</span>';
            liste.appendChild(item);
        });
    }

    // ---------- Barre laterale : groupes supervises ----------
    function trouverNavLi(iconClass) {
        const liens = document.querySelectorAll(".sidebar-nav > li > a");
        for (let i = 0; i < liens.length; i++) {
            if (liens[i].querySelector("i." + iconClass)) {
                return liens[i].parentElement;
            }
        }
        return null;
    }

    function assurerSousListe(li, id) {
        if (!li) { return null; }
        let ul = li.querySelector("ul.sidebar-sub");
        if (!ul) {
            ul = document.createElement("ul");
            ul.className = "sidebar-sub";
            li.appendChild(ul);
        }
        ul.id = id;
        return ul;
    }

    async function chargerGroupesSidebar() {
        const li = trouverNavLi("bi-people-fill");
        const ul = assurerSousListe(li, "sidebarGroupes");
        if (!ul) { return; }
        try {
            const groupes = await api("/encadrant/groupes");
            ul.innerHTML = "";
            if (!groupes || groupes.length === 0) {
                ul.innerHTML = '<li class="sidebar-sub-empty">aucun groupe</li>';
            } else {
                groupes.forEach(function (g) {
                    const item = document.createElement("li");
                    const a = document.createElement("a");
                    a.href = "/encadrant-groupe.html?id=" + encodeURIComponent(g.id);
                    a.textContent = g.nom;
                    a.className = "sidebar-sub-link";
                    item.appendChild(a);
                    ul.appendChild(item);
                });
            }
            if (li) { li.classList.add("open"); }
        } catch (e) {
            // garde le contenu existant
        }
    }

    function initShell() {
        const user = getUser();
        if (user) {
            const nameEl = document.getElementById("encadrantName");
            if (nameEl) {
                nameEl.innerHTML = (user.prenom || "") + "<br>" + (user.nom || "");
            }
        }

        const menuToggle = document.getElementById("menuToggle");
        const shell = document.getElementById("adminShell");
        if (menuToggle && shell) {
            menuToggle.addEventListener("click", function () {
                shell.classList.toggle("collapsed");
            });
        }

        const userIcon = document.querySelector(".topbar-user");
        if (userIcon) {
            userIcon.title = "Mon profil";
            construireMenuProfil(userIcon);
        }

        initNotifications();
        chargerGroupesSidebar();
    }

    return {
        API_BASE: API_BASE,
        getToken: getToken,
        getUser: getUser,
        api: api,
        logout: logout,
        initShell: initShell
    };
})();

document.addEventListener("DOMContentLoaded", function () {
    Encadrant.initShell();
});
