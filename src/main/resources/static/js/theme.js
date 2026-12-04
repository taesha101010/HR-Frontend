document.addEventListener("DOMContentLoaded", () => {

    const toggle = document.getElementById("themeToggle");
    const icon = document.getElementById("themeIcon");
    const label = document.getElementById("themeLabel");

    const savedTheme = localStorage.getItem("hr-theme");

    function applyTheme(theme) {
        const isLight = theme === "light";

        document.body.classList.toggle(
            "light-theme", isLight
        );

        if (icon) {
            icon.textContent = isLight ? "☾" : "☀";
        }

        if (label) {
            label.textContent = isLight
                ? "Dark Mode"
                : "Light Mode";
        }

        if (toggle) {
            toggle.setAttribute(
                "aria-pressed",
                String(isLight)
            );
        }
    }

    applyTheme(savedTheme === "light" ? "light" : "dark");

    if (toggle) {
        toggle.addEventListener("click", () => {
            const isLight = document.body.classList.contains(
                "light-theme"
            );

            const nextTheme = isLight ? "dark" : "light";

            applyTheme(nextTheme);
            localStorage.setItem("hr-theme", nextTheme);
        });
    }
});
