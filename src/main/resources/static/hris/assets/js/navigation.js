// navigation.js
document.addEventListener("DOMContentLoaded", () => {
  fetch("fragments/navigation.html")
    .then(response => {
      if (!response.ok) throw new Error("Failed to load navigation");
      return response.text();
    })
    .then(html => {
      const navContainer = document.getElementById("navMenu");
      if (navContainer) {
        navContainer.innerHTML = html;

        // Highlight active link
        const currentPage = window.location.pathname.split("/").pop();
        const activeLink = navContainer.querySelector(`a[href="${currentPage}"]`);
        if (activeLink) {
          activeLink.classList.add("active");
        }
      }
    })
    .catch(error => console.error("Error loading navigation:", error));
});