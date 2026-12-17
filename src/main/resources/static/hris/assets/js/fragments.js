document.addEventListener("DOMContentLoaded", () => {
  const preloaderPlaceholder = document.getElementById("preloader-fragment");
  if (preloaderPlaceholder) {
    fetch("fragments/preloader.html")
      .then(response => {
        if (!response.ok) throw new Error("Failed to load preloader");
        return response.text();
      })
      .then(html => {
        preloaderPlaceholder.outerHTML = html;
        const removePreloader = () => {
          document.getElementById("preloader")?.remove();
        };

        if (document.readyState === "complete") {
          removePreloader();
        } else {
          window.addEventListener("load", removePreloader, { once: true });
        }
      })
      .catch(error => console.error("Error loading preloader:", error));
  }

  fetch("fragments/footer.html")
    .then(response => {
      if (!response.ok) throw new Error("Failed to load footer");
      return response.text();
    })
    .then(html => {
      const footerPlaceholder = document.getElementById("footer-fragment");
      if (footerPlaceholder) {
        footerPlaceholder.outerHTML = html;
        return;
      }

      document.querySelectorAll("footer.footer-area").forEach(footer => {
        footer.outerHTML = html;
      });
    })
    .catch(error => console.error("Error loading footer:", error));
});
