(function () {
    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", initializeInteractions, { once: true });
    } else {
        initializeInteractions();
    }

    window.addEventListener("popstate", () => {
        loadPage(window.location.href, { push: false, restoreScroll: true });
    });

    function initializeInteractions() {
        if (window.__leaveUiReady) {
            return;
        }
        window.__leaveUiReady = true;
        bindRipples();
        bindNavigation();
        bindFormSubmit();
    }

    function bindRipples() {
        document.addEventListener("pointerdown", createRipple);
        document.addEventListener("click", (event) => {
            if (event.detail === 0) {
                createRipple(event);
            }
        });
    }

    function createRipple(event) {
        const target = event.target.closest(".btn, .more-item, .bottom-nav a");
        if (!target || target.classList.contains("is-loading")) {
            return;
        }

        const rect = target.getBoundingClientRect();
        const diameter = Math.max(rect.width, rect.height) * 1.8;
        const clientX = event.clientX || rect.left + rect.width / 2;
        const clientY = event.clientY || rect.top + rect.height / 2;
        const ripple = document.createElement("span");
        ripple.className = "ripple";
        ripple.style.width = `${diameter}px`;
        ripple.style.height = `${diameter}px`;
        ripple.style.left = `${clientX - rect.left}px`;
        ripple.style.top = `${clientY - rect.top}px`;

        target.querySelectorAll(".ripple").forEach((oldRipple) => oldRipple.remove());
        target.appendChild(ripple);
        ripple.addEventListener("animationend", () => ripple.remove(), { once: true });
    }

    function bindNavigation() {
        document.addEventListener("click", (event) => {
            const link = event.target.closest("a[href]");
            if (!shouldPjaxLink(link, event)) {
                return;
            }
            event.preventDefault();
            loadPage(link.href, { push: true });
        });
    }

    function bindFormSubmit() {
        document.addEventListener("submit", (event) => {
            const form = event.target;
            if (!(form instanceof HTMLFormElement)) {
                return;
            }
            const submitter = form.querySelector("button[type='submit'], .btn[type='submit']");
            if (!form.checkValidity()) {
                return;
            }
            if (submitter) {
                submitter.dataset.originalText = submitter.textContent;
                submitter.classList.add("is-loading");
                submitter.setAttribute("aria-busy", "true");
            }

            if ((form.method || "get").toLowerCase() !== "get" || form.dataset.fullReload === "true") {
                return;
            }

            event.preventDefault();
            const url = new URL(form.action || window.location.href, window.location.href);
            const params = new URLSearchParams(new FormData(form));
            url.search = params.toString();
            loadPage(url.href, { push: true });
        });
    }

    function shouldPjaxLink(link, event) {
        if (!link || event.defaultPrevented || event.button !== 0) {
            return false;
        }
        if (event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) {
            return false;
        }
        if (link.target || link.hasAttribute("download") || link.dataset.fullReload === "true") {
            return false;
        }
        const url = new URL(link.href, window.location.href);
        if (url.origin !== window.location.origin) {
            return false;
        }
        if (url.hash && url.pathname === window.location.pathname && url.search === window.location.search) {
            return false;
        }
        return url.pathname !== window.location.pathname || url.search !== window.location.search;
    }

    async function loadPage(url, options) {
        const app = document.querySelector(".app");
        if (!app || document.body.classList.contains("is-pjax-loading")) {
            window.location.href = url;
            return;
        }

        const startScroll = window.scrollY;
        document.body.classList.add("is-pjax-loading");
        app.classList.add("app-pjax-out");

        try {
            const response = await fetch(url, {
                headers: { "X-Requested-With": "PJAX" },
                credentials: "same-origin"
            });
            if (!response.ok) {
                throw new Error(`HTTP ${response.status}`);
            }

            const html = await response.text();
            const parser = new DOMParser();
            const nextDocument = parser.parseFromString(html, "text/html");
            const nextApp = nextDocument.querySelector(".app");
            if (!nextApp) {
                throw new Error("Missing app container");
            }

            await wait(120);
            document.title = nextDocument.title || document.title;
            app.replaceWith(nextApp);

            if (options.push) {
                window.history.pushState({}, "", url);
            }

            if (options.restoreScroll) {
                window.scrollTo(0, startScroll);
            } else {
                window.scrollTo(0, 0);
            }

            nextApp.classList.add("app-pjax-in");
            window.setTimeout(() => nextApp.classList.remove("app-pjax-in"), 260);
        } catch (error) {
            window.location.href = url;
        } finally {
            document.body.classList.remove("is-pjax-loading");
            document.querySelector(".app")?.classList.remove("app-pjax-out");
        }
    }

    function wait(ms) {
        return new Promise((resolve) => window.setTimeout(resolve, ms));
    }
})();
