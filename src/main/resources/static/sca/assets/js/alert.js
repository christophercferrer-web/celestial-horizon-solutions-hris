/* ============================================================================
 * SMS — Beautiful Centered Alert
 * ----------------------------------------------------------------------------
 * Replaces the native browser alert() with a modern, perfectly centered
 * modal dialog across the whole app.
 *
 *   • window.alert(message)  → styled centered modal (auto tone detection)
 *   • window.smsConfirm(msg, {}) → styled async confirmation modal
 *   • smsAlert.show(msg, {}) → same modal, programmatic control
 *   • smsAlert.success / error / warning / info(msg)
 *
 * Extras:
 *   • Tone auto-detection (success / error / warning / info) from text
 *   • Dark-mode aware (body[data-theme="dark"], matches the theme toggle)
 *   • Smooth spring animation, frosted-glass backdrop, keyboard friendly
 *   • Queues multiple alerts so none are lost
 *   • If the page navigates while an alert is open (alert(); location.href=…),
 *     the message is flashed as a toast on the next page so feedback is never
 *     silently swallowed by the redirect.
 * ==========================================================================*/
(function () {
  "use strict";

  var FLASH_KEY = "smsAlertFlash";
  var Z_INDEX = 99999;

  /* ------------------------------------------------------------------ *
   * Styles (injected once — keeps HTML pages untouched)
   * ------------------------------------------------------------------ */
  var CSS =
    ".sa-overlay,.sa-overlay *{box-sizing:border-box;margin:0;padding:0;font-family:inherit}" +
    ".sa-overlay{position:fixed;inset:0;z-index:" + Z_INDEX + ";display:flex;align-items:center;justify-content:center;" +
    "padding:20px;background:rgba(15,23,42,.55);backdrop-filter:blur(6px);-webkit-backdrop-filter:blur(6px);" +
    "opacity:0;transition:opacity .25s ease}" +
    ".sa-overlay.sa-visible{opacity:1}" +

    ".sa-modal{position:relative;width:min(92vw,400px);max-width:400px;background:#ffffff;border-radius:18px;" +
    "border:1px solid rgba(255,255,255,.6);padding:30px 26px 26px;text-align:center;" +
    "box-shadow:0 25px 60px -12px rgba(2,6,23,.35),0 8px 24px -8px rgba(2,6,23,.2);" +
    "transform:scale(.82) translateY(14px);opacity:0;" +
    "transition:transform .34s cubic-bezier(.34,1.56,.64,1),opacity .24s ease}" +
    ".sa-overlay.sa-visible .sa-modal{transform:scale(1) translateY(0);opacity:1}" +
    ".sa-overlay.sa-closing .sa-modal{transform:scale(.9);opacity:0;transition-duration:.16s}" +
    ".sa-overlay.sa-closing{opacity:0}" +

    /* Tone accents */
    ".sa-modal[data-tone='success']{--sa-main:#10b981;--sa-dark:#059669;--sa-soft:#ecfdf5}" +
    ".sa-modal[data-tone='error']{--sa-main:#ef4444;--sa-dark:#dc2626;--sa-soft:#fef2f2}" +
    ".sa-modal[data-tone='warning']{--sa-main:#f59e0b;--sa-dark:#d97706;--sa-soft:#fffbeb}" +
    ".sa-modal[data-tone='info']{--sa-main:#3b82f6;--sa-dark:#2563eb;--sa-soft:#eff6ff}" +

    /* Icon badge */
    ".sa-icon{width:66px;height:66px;margin:-63px auto 16px;border-radius:50%;" +
    "display:flex;align-items:center;justify-content:center;color:#fff;" +
    "background:linear-gradient(135deg,var(--sa-main),var(--sa-dark));" +
    "box-shadow:0 10px 22px -6px var(--sa-main),0 0 0 7px var(--sa-soft);" +
    "animation:sa-pop .42s cubic-bezier(.34,1.56,.64,1)}" +
    ".sa-icon svg{width:32px;height:32px;display:block}" +
    "@keyframes sa-pop{0%{transform:scale(.3);opacity:0}70%{transform:scale(1.12)}100%{transform:scale(1);opacity:1}}" +

    ".sa-title{font-size:1.18rem;font-weight:700;color:#0f172a;line-height:1.35;margin-bottom:8px}" +
    ".sa-message{font-size:.93rem;color:#64748b;line-height:1.6;white-space:pre-line;word-break:break-word;" +
    "margin-bottom:22px;max-height:40vh;overflow-y:auto}" +

    ".sa-actions{display:flex;align-items:center;justify-content:center;gap:12px;flex-wrap:wrap}" +

    ".sa-btn{display:inline-block;min-width:130px;border:0;cursor:pointer;border-radius:12px;" +
    "padding:11px 26px;font-size:.95rem;font-weight:600;letter-spacing:.02em;color:#fff;" +
    "background:linear-gradient(135deg,var(--sa-main),var(--sa-dark));" +
    "box-shadow:0 8px 18px -6px var(--sa-main);" +
    "transition:transform .16s ease,box-shadow .16s ease,filter .16s ease}" +
    ".sa-btn:hover{transform:translateY(-1px);filter:brightness(1.05);box-shadow:0 12px 24px -8px var(--sa-main)}" +
    ".sa-btn:active{transform:translateY(1px) scale(.98);box-shadow:0 4px 10px -4px var(--sa-main)}" +
    ".sa-btn:focus-visible{outline:3px solid var(--sa-soft);outline-offset:2px;border-radius:12px}" +
    ".sa-btn-secondary{color:#475569;background:#fff;border:1px solid rgba(148,163,184,.4);box-shadow:none}" +
    ".sa-btn-secondary:hover{filter:none;background:#f8fafc;box-shadow:none}" +
    ".sa-btn-secondary:active{box-shadow:none}" +
    ".sa-btn-secondary:focus-visible{outline-color:rgba(148,163,184,.28)}" +

    ".sa-hidden{display:none!important}" +

    ".sa-close{position:absolute;top:12px;right:12px;width:30px;height:30px;border:0;border-radius:50%;" +
    "background:transparent;color:#94a3b8;font-size:20px;line-height:1;cursor:pointer;" +
    "display:flex;align-items:center;justify-content:center;transition:background .15s ease,color .15s ease}" +
    ".sa-close:hover{background:#f1f5f9;color:#334155}" +

    /* Flash toast (message carried across a redirect) */
    ".sa-toast{position:fixed;top:18px;left:50%;z-index:" + Z_INDEX + ";" +
    "display:flex;align-items:center;gap:10px;padding:12px 18px;border-radius:14px;" +
    "background:#fff;border:1px solid rgba(15,23,42,.08);" +
    "box-shadow:0 18px 40px -12px rgba(2,6,23,.35);" +
    "color:#334155;font-size:.9rem;font-weight:500;white-space:pre-line;max-width:min(92vw,420px);" +
    "cursor:pointer;transform:translate(-50%,-140%);transition:transform .4s cubic-bezier(.34,1.56,.64,1),opacity .3s ease;opacity:0}" +
    ".sa-toast.sa-toast-in{transform:translate(-50%,0);opacity:1}" +
    ".sa-toast[data-tone='success']{--sa-main:#10b981;--sa-dark:#059669}" +
    ".sa-toast[data-tone='error']{--sa-main:#ef4444;--sa-dark:#dc2626}" +
    ".sa-toast[data-tone='warning']{--sa-main:#f59e0b;--sa-dark:#d97706}" +
    ".sa-toast[data-tone='info']{--sa-main:#3b82f6;--sa-dark:#2563eb}" +
    ".sa-toast-dot{flex:none;width:10px;height:10px;border-radius:50%;background:linear-gradient(135deg,var(--sa-main),var(--sa-dark));" +
    "box-shadow:0 0 0 4px rgba(0,0,0,.04)}" +

    /* Dark mode (app toggles body[data-theme="dark"]) */
    "body[data-theme='dark'] .sa-modal{background:#1e293b;border-color:rgba(255,255,255,.08);" +
    "box-shadow:0 25px 60px -12px rgba(0,0,0,.6)}" +
    "body[data-theme='dark'] .sa-title{color:#f1f5f9}" +
    "body[data-theme='dark'] .sa-message{color:#94a3b8}" +
    "body[data-theme='dark'] .sa-close:hover{background:#334155;color:#e2e8f0}" +
    "body[data-theme='dark'] .sa-btn-secondary{background:#0f172a;color:#e2e8f0;border-color:rgba(148,163,184,.32)}" +
    "body[data-theme='dark'] .sa-btn-secondary:hover{background:#1e293b}" +
    "body[data-theme='dark'] .sa-overlay{background:rgba(2,6,23,.65)}" +
    "body[data-theme='dark'] .sa-toast{background:#1e293b;color:#e2e8f0;border-color:rgba(255,255,255,.08)}" +

    "@media (prefers-reduced-motion:reduce){" +
    ".sa-overlay,.sa-modal,.sa-btn,.sa-icon,.sa-toast{transition:none!important;animation:none!important}}";

  function injectStyles() {
    if (document.getElementById("sa-styles")) return;
    var style = document.createElement("style");
    style.id = "sa-styles";
    style.textContent = CSS;
    document.head.appendChild(style);
  }

  /* ------------------------------------------------------------------ *
   * Tone detection
   * ------------------------------------------------------------------ */
  var TONES = {
    success: {
      title: "Success!",
      patterns: /success|successful|saved|added|created|updated|deleted|removed|paid|payment|generated|enrolled|submitted|welcome|thank|completed/i,
      icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M20 6L9 17l-5-5"/></svg>'
    },
    error: {
      title: "Oops!",
      patterns: /\bfail|failed|error|invalid|wrong|not found|cannot|unable|denied|already exists|duplicate|something went wrong/i,
      icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round"><circle cx="12" cy="12" r="9.5"/><path d="M15 9l-6 6M9 9l6 6"/></svg>'
    },
    warning: {
      title: "Attention",
      patterns: /please|required|must|should|empty|provide|select|fill|enter|missing/i,
      icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z"/><path d="M12 9v4M12 17h.01"/></svg>'
    },
    info: {
      title: "Heads up",
      patterns: /.*/,
      icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round"><circle cx="12" cy="12" r="9.5"/><path d="M12 11v5.5"/><path d="M12 7.8h.01"/></svg>'
    }
  };

  function detectTone(message) {
    var order = ["error", "warning", "success"];
    for (var i = 0; i < order.length; i++) {
      if (TONES[order[i]].patterns.test(message)) return order[i];
    }
    return "info";
  }

  /* ------------------------------------------------------------------ *
   * Modal engine
   * ------------------------------------------------------------------ */
  var queue = [];
  var isShowing = false;
  var isClosing = false;
  var lastFocused = null;
  var activeItem = null;
  var overlay = null;

  function ensureOverlay() {
    if (overlay) return overlay;

    injectStyles();
    document.body.insertAdjacentHTML(
      "beforeend",
      '<div class="sa-overlay" style="display:none">' +
        '<div class="sa-modal" role="alertdialog" aria-modal="true" aria-labelledby="sa-title" aria-describedby="sa-message">' +
          '<button type="button" class="sa-close" aria-label="Close">&times;</button>' +
          '<div class="sa-icon" aria-hidden="true"></div>' +
          '<div class="sa-title" id="sa-title"></div>' +
          '<div class="sa-message" id="sa-message"></div>' +
          '<div class="sa-actions">' +
            '<button type="button" class="sa-btn sa-btn-secondary sa-cancel-btn sa-hidden">Cancel</button>' +
            '<button type="button" class="sa-btn sa-confirm-btn">OK</button>' +
          '</div>' +
        "</div>" +
      "</div>"
    );

    overlay = document.body.lastElementChild;
    var btnConfirm = overlay.querySelector(".sa-confirm-btn");
    var btnCancel = overlay.querySelector(".sa-cancel-btn");
    var btnClose = overlay.querySelector(".sa-close");

    function dismiss(result) { closeModal(result); }

    btnConfirm.addEventListener("click", function () { dismiss(true); });
    btnCancel.addEventListener("click", function () { dismiss(false); });
    btnClose.addEventListener("click", function () { dismiss(false); });
    overlay.addEventListener("mousedown", function (e) {
      if (e.target === overlay) dismiss(false);
    });
    document.addEventListener("keydown", function (e) {
      if (!isShowing) return;
      if (e.key === "Escape") {
        e.preventDefault();
        dismiss(false);
        return;
      }
      if (e.key === "Tab") {
        var focusables = getFocusableElements();
        if (!focusables.length) return;
        var idx = focusables.indexOf(document.activeElement);
        e.preventDefault();
        var next = e.shiftKey
          ? focusables[(idx - 1 + focusables.length) % focusables.length]
          : focusables[(idx + 1) % focusables.length];
        next.focus();
      }
    });

    return overlay;
  }

  function getFocusableElements() {
    if (!overlay) return [];
    return [
      overlay.querySelector(".sa-close"),
      overlay.querySelector(".sa-cancel-btn"),
      overlay.querySelector(".sa-confirm-btn")
    ].filter(function (element) {
      return element && !element.classList.contains("sa-hidden") && !element.disabled;
    });
  }

  function closeModal(result) {
    if (!isShowing || !overlay || isClosing) return;
    isClosing = true;
    overlay.classList.add("sa-closing");

    setTimeout(function () {
      if (!overlay) return;
      var completedItem = activeItem;
      overlay.classList.remove("sa-visible", "sa-closing");
      overlay.style.display = "none";
      document.body.style.removeProperty("overflow");
      if (lastFocused && document.contains(lastFocused)) {
        try { lastFocused.focus({ preventScroll: true }); } catch (err) { /* noop */ }
      }
      isShowing = false;
      isClosing = false;
      activeItem = null;
      if (completedItem && typeof completedItem.resolve === "function") {
        completedItem.resolve(completedItem.kind === "confirm" ? !!result : undefined);
      }
      processQueue();
    }, 170);
  }

  function processQueue() {
    if (isShowing || !queue.length) return;

    var item = queue.shift();
    var tone = item.tone || (item.kind === "confirm" ? "warning" : detectTone(item.message));
    var meta = TONES[tone] || TONES.info;
    var title = item.title || (item.kind === "confirm" ? "Please Confirm" : meta.title);

    var el = ensureOverlay();
    var modal = el.querySelector(".sa-modal");
    var btnConfirm = el.querySelector(".sa-confirm-btn");
    var btnCancel = el.querySelector(".sa-cancel-btn");
    var btnClose = el.querySelector(".sa-close");
    el.querySelector(".sa-icon").innerHTML = meta.icon;
    el.querySelector(".sa-title").textContent = title;
    el.querySelector(".sa-message").textContent = item.message || "";
    modal.setAttribute("data-tone", tone);
    modal.setAttribute("role", item.kind === "confirm" ? "dialog" : "alertdialog");

    btnConfirm.textContent = item.confirmText || "OK";
    btnCancel.textContent = item.cancelText || "Cancel";
    btnCancel.classList.toggle("sa-hidden", item.kind !== "confirm");
    btnClose.classList.toggle("sa-hidden", !!item.hideCloseButton);

    activeItem = item;
    isShowing = true;
    lastFocused = document.activeElement;
    document.body.style.overflow = "hidden";

    el.style.display = "flex";
    // Force a reflow so the transition plays even when re-opening quickly
    void el.offsetWidth;
    el.classList.add("sa-visible");
    setTimeout(function () {
      var initialFocus = item.kind === "confirm" ? btnConfirm : btnConfirm;
      if (initialFocus) {
        initialFocus.focus({ preventScroll: true });
      }
    }, 60);
  }

  /**
   * Show a beautiful centered alert.
   * @param {string} message Text to display.
   * @param {{tone?:string,title?:string}} [options]
   * @returns {Promise<void>} resolves once the alert is dismissed.
   */
  function showAlert(message, options) {
    options = options || {};
    var msg = message == null ? "" : String(message);
    return new Promise(function (resolve) {
      queue.push({ kind: "alert", message: msg, tone: options.tone, title: options.title, resolve: resolve });
      processQueue();
    });
  }

  function showConfirm(message, options) {
    options = options || {};
    var msg = message == null ? "" : String(message);
    return new Promise(function (resolve) {
      queue.push({
        kind: "confirm",
        message: msg,
        tone: options.tone,
        title: options.title,
        confirmText: options.confirmText,
        cancelText: options.cancelText,
        hideCloseButton: !!options.hideCloseButton,
        resolve: resolve
      });
      processQueue();
    });
  }

  /* Convenience helpers ------------------------------------------------ */
  showAlert.success = function (msg, opts) { return showAlert(msg, Object.assign({}, opts, { tone: "success" })); };
  showAlert.error = function (msg, opts) { return showAlert(msg, Object.assign({}, opts, { tone: "error" })); };
  showAlert.warning = function (msg, opts) { return showAlert(msg, Object.assign({}, opts, { tone: "warning" })); };
  showAlert.info = function (msg, opts) { return showAlert(msg, Object.assign({}, opts, { tone: "info" })); };

  /* Override native alert() everywhere --------------------------------- */
  window.alert = function (message) {
    try { showAlert(message); } catch (err) { console.warn("[smsAlert] failed to show alert:", err); }
  };
  window.smsAlert = showAlert;
  window.smsConfirm = showConfirm;

  /* ------------------------------------------------------------------ *
   * Flash across navigation
   * A native alert() blocks JS, so code like
   *     alert("Saved!"); location.href = "list.html";
   * would navigate instantly once alert() becomes non-blocking. To keep
   * users informed we persist the open message and flash it as a toast
   * on the arriving page.
   * ------------------------------------------------------------------ */
  function persistForFlash() {
    if (!activeItem || activeItem.kind !== "alert" || !activeItem.message) return;
    try {
      sessionStorage.setItem(FLASH_KEY, JSON.stringify({
        m: activeItem.message,
        t: activeItem.tone || detectTone(activeItem.message)
      }));
    } catch (err) { /* storage unavailable */ }
  }
  window.addEventListener("pagehide", persistForFlash);
  window.addEventListener("beforeunload", persistForFlash);

  function showToast(message, tone) {
    injectStyles();
    var toast = document.createElement("div");
    toast.className = "sa-toast";
    toast.setAttribute("data-tone", tone);
    toast.setAttribute("role", "status");
    toast.innerHTML = '<span class="sa-toast-dot"></span>';
    toast.appendChild(document.createTextNode(message));

    function removeToast() {
      if (!toast.isConnected) return;
      toast.classList.remove("sa-toast-in");
      setTimeout(function () { toast.remove(); }, 320);
    }
    toast.addEventListener("click", removeToast);
    document.body.appendChild(toast);
    requestAnimationFrame(function () {
      requestAnimationFrame(function () { toast.classList.add("sa-toast-in"); });
    });
    setTimeout(removeToast, 4200);
  }

  function consumeFlash() {
    var raw = null;
    try { raw = sessionStorage.getItem(FLASH_KEY); sessionStorage.removeItem(FLASH_KEY); } catch (err) { /* noop */ }
    if (!raw) return;
    try {
      var data = JSON.parse(raw);
      if (data && data.m) showToast(data.m, TONES[data.t] ? data.t : detectTone(data.m));
    } catch (err) { /* noop */ }
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", consumeFlash);
  } else {
    consumeFlash();
  }
})();


