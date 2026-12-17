document.addEventListener("DOMContentLoaded", () => {
const el = document.getElementById("layout-menu");
if (el) {
    new Menu(el, { animate: true, accordion: false, closeChildren: false });
}
});

// --- Accordion behavior ---
document.querySelectorAll(".menu-toggle").forEach(toggle => {
    toggle.addEventListener("click", e => {
    e.preventDefault();
    const parentItem = toggle.closest(".menu-item");
    const parentList = parentItem.parentElement;

    // Check if this toggle is inside a nested submenu (after-sub-menu)
    if (parentItem.classList.contains("after-sub-menu")) {
        // Accordion only within this submenu level
        parentList.querySelectorAll(":scope > .menu-item.open").forEach(item => {
        if (item !== parentItem) {
            item.classList.remove("open");
            const t = item.querySelector(":scope > .menu-toggle");
            if (t) t.classList.remove("active");
        }
        });
    }

    // Toggle current item open/close
    parentItem.classList.toggle("open");
    toggle.classList.toggle("active");
    });
});