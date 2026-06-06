/* =========================================================================
   Fonctions communes a l'espace etudiant :
   - garde d'authentification + helper d'appel API (JWT)
   - en-tete : menu profil, cloche de notifications
   - barre laterale : livrables, membres du groupe
   ========================================================================= */

const Etudiant = (function () {
    "use strict";

    const API_BASE = "/api";

    function getToken() { return localStorage.getItem("token"); }

    function getUser() {
        try { return JSON.parse(localStorage.getItem("utilisateur") || "null"); }
        catch (e) { return null; }
    }

    async function api(path, options) {
        options = options || {};
        const headers = options.headers || {};
        if (!options.isForm) {
            headers["Content-Type"] = "application/json";
        }
        const token = getToken();
        if (token) { headers["Authorization"] = "Bearer " + token; }
        const response = await fetch(API_BASE + path, {
            method: options.method || "GET",
            headers: headers,
            body: options.isForm ? options.body : (options.body ? JSON.stringify(options.body) : undefined)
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
            case "ETUDIANT": return "Etudiant";
            default: return role || "";
        }
    }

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
                    '<button type="button" id="profilLogout"><i class="bi bi-box-arrow-right"></i> Se deconnecter</button>' +
                '</div>' +
            '</div>';
        userIcon.insertAdjacentElement("afterend", wrapper);
        const dropdown = wrapper.querySelector("#profilDropdown");
        userIcon.addEventListener("click", function (e) { e.stopPropagation(); dropdown.classList.toggle("open"); });
        document.addEventListener("click", function () { dropdown.classList.remove("open"); });
        dropdown.addEventListener("click", function (e) { e.stopPropagation(); });
        wrapper.querySelector("#profilLogout").addEventListener("click", logout);
    }

    async function initNotifications() {
        const bell = document.getElementById("notifBell");
        const dropdown = document.getElementById("notifDropdown");
        const liste = document.getElementById("notifListe");
        const badge = document.getElementById("notifBadge");
        if (!bell || !dropdown) { return; }

        bell.addEventListener("click", function (e) {
            e.stopPropagation();
            const ouvert = dropdown.classList.toggle("open");
            if (ouvert) { marquerLues(); }
        });
        document.addEventListener("click", function () { dropdown.classList.remove("open"); });
        dropdown.addEventListener("click", function (e) { e.stopPropagation(); });

        // Marque les notifications comme lues cote serveur puis masque le badge.
        async function marquerLues() {
            if (!badge || badge.style.display === "none") { return; }
            try {
                await api("/notifications/marquer-lues", { method: "POST" });
            } catch (e) { /* hors ligne */ }
            badge.style.display = "none";
            liste.querySelectorAll(".notif-item.non-lue").forEach(function (el) {
                el.classList.remove("non-lue");
            });
        }

        let notifs;
        try {
            notifs = await api("/etudiant/notifications");
        } catch (e) {
            notifs = [];
        }
        liste.innerHTML = "";
        const nonLues = (notifs || []).filter(function (n) { return !n.estLue; }).length;
        if (badge) {
            if (nonLues > 0) { badge.textContent = nonLues; badge.style.display = "inline-block"; }
            else { badge.style.display = "none"; }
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

    function trouverNavLi(iconClass) {
        const liens = document.querySelectorAll(".sidebar-nav > li > a");
        for (let i = 0; i < liens.length; i++) {
            if (liens[i].querySelector("i." + iconClass)) { return liens[i].parentElement; }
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

    function formaterDateCourte(iso) {
        if (!iso) { return ""; }
        const d = new Date(iso);
        return d.toLocaleDateString("fr-FR");
    }

    async function chargerSidebar() {
        // Livrables
        const liLiv = trouverNavLi("bi-lightbulb");
        const ulLiv = assurerSousListe(liLiv, "sidebarLivrables");
        if (ulLiv) {
            try {
                const livrables = await api("/etudiant/livrables");
                ulLiv.innerHTML = "";
                if (!livrables || livrables.length === 0) {
                    ulLiv.innerHTML = '<li class="sidebar-sub-empty">aucun livrable</li>';
                } else {
                    livrables.forEach(function (l) {
                        const item = document.createElement("li");
                        const a = document.createElement("a");
                        a.href = "/etudiant-livrable.html?id=" + encodeURIComponent(l.id);
                        a.className = "sidebar-sub-link";
                        a.textContent = l.nom + (l.dateLimite ? " : " + formaterDateCourte(l.dateLimite) : "");
                        item.appendChild(a);
                        ulLiv.appendChild(item);
                    });
                }
                if (liLiv) { liLiv.classList.add("open"); }
            } catch (e) { /* garde */ }
        }

        // Membres du groupe
        const liGrp = trouverNavLi("bi-people-fill");
        const ulGrp = assurerSousListe(liGrp, "sidebarGroupe");
        if (ulGrp) {
            try {
                const membres = await api("/etudiant/groupe/membres");
                ulGrp.innerHTML = "";
                if (!membres || membres.length === 0) {
                    ulGrp.innerHTML = '<li class="sidebar-sub-empty">-</li>';
                } else {
                    membres.forEach(function (m) {
                        const item = document.createElement("li");
                        item.textContent = m;
                        ulGrp.appendChild(item);
                    });
                }
                if (liGrp) { liGrp.classList.add("open"); }
            } catch (e) { /* garde */ }
        }
    }

    function initShell() {
        const user = getUser();
        if (user) {
            const nameEl = document.getElementById("etudiantName");
            if (nameEl) { nameEl.innerHTML = (user.prenom || "") + "<br>" + (user.nom || ""); }
        }
        const menuToggle = document.getElementById("menuToggle");
        const shell = document.getElementById("adminShell");
        if (menuToggle && shell) {
            menuToggle.addEventListener("click", function () { shell.classList.toggle("collapsed"); });
        }
        const userIcon = document.querySelector(".topbar-user");
        if (userIcon) {
            userIcon.title = "Mon profil";
            construireMenuProfil(userIcon);
        }
        initNotifications();
        chargerSidebar();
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
    Etudiant.initShell();
});
