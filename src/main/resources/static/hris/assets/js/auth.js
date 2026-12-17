document.addEventListener("DOMContentLoaded", () => {

  document.addEventListener("click", async (event) => {
    const logoutLink = event.target.closest("[data-logout='true']");
    if (!logoutLink) return;

    event.preventDefault();

    try {
      const response = await fetch("/api/auth/logout", {
        method: "POST",
        credentials: "include"
      });

      if (!response.ok) {
        throw new Error(`Logout failed with status ${response.status}`);
      }

      window.location.href = "sign-in.html";
    } catch (error) {
      console.error("Logout failed", error);
    }
  });

  const setupThemeToggle = () => {
    const switchToggle = document.getElementById("switch-toggle");
    if (!switchToggle) return;

    if (switchToggle.dataset.themeBound === "true") return;

    const savedTheme = localStorage.getItem("fila_theme");
    if (savedTheme === "dark" || savedTheme === "light") {
      document.body.setAttribute("data-theme", savedTheme);
    }

    switchToggle.addEventListener("click", () => {
      const currentTheme = document.body.getAttribute("data-theme");
      const nextTheme = currentTheme === "dark" ? "light" : "dark";
      document.body.setAttribute("data-theme", nextTheme);
      localStorage.setItem("fila_theme", nextTheme);
    });

    switchToggle.dataset.themeBound = "true";
  };

  Promise.all([
    fetch("fragments/navigation.html").then(res => res.text()),
    fetch("fragments/sidebar.html").then(res => res.text())
  ])
    .then(([navData, sidebarData]) => {
      const navMenu = document.getElementById("navMenu");
      const layoutMenu = document.getElementById("layout-menu");
      if (navMenu) navMenu.innerHTML = navData;
      if (layoutMenu) layoutMenu.innerHTML = sidebarData;

      if (layoutMenu && typeof Menu === "function") {
        window.Helpers.mainMenu = new Menu(layoutMenu, {
          orientation: "vertical",
          closeChildren: false
        });
      }

      setupThemeToggle();

      return fetch("/api/auth/me", { credentials: "include" });
    })
    .then(res => {
      if (!res) return null;
      if (res.status === 401) {
        window.location.href = "sign-in.html";
        return null;
      }
      return res.json();
    })
    .then(data => {
      if (!data || !data.userKey) {
        return;
      }

      window.currentUser = data;
      const role = data.role?.toUpperCase().replace(/^ROLE_/, "");
      const eventWriterRoles = ["ADMIN", "REGISTRAR", "FINANCE", "ACCOUNTANT", "SECRETARY", "PRINCIPAL"];
      const addEventButton = document.getElementById("addEventButton");
      if (addEventButton) {
        addEventButton.style.display = eventWriterRoles.includes((role || "").replace(/^ROLE_/, "")) ? "" : "none";
      }
      const payrollManagementRoles = ["ADMIN", "ACCOUNTANT", "FINANCE"];
      const payrollManagementPages = [
        "payroll.html",
        "payroll-dashboard.html",
        "payroll-batch.html",
        "payroll-details.html",
        "payroll-employees.html",
        "payroll-credit-debit.html",
        "payroll-alphalist.html",
        "credit-debit-reference.html"
      ];
      const requestedPage = window.location.pathname.split("/").pop();
      const hrMenuRoles = ["ADMIN", "SECRETARY", "ACCOUNTANT", "FINANCE", "GUIDANCE"];


      const transferRoles = ["ADMIN", "REGISTRAR", "SECRETARY", "PRINCIPAL", "ACCOUNTANT", "FINANCE"];
      if (requestedPage === "student-transfer.html" && !transferRoles.includes(role || "")) {
        window.location.replace("hr-dashboard.html");
        return;
      }

      // Transfer Student sidebar link — restricted roles only.
      const transferLink = document.getElementById("student-transfer");
      if (transferLink) {
        transferLink.style.display = transferRoles.includes(role || "") ? "" : "none";
      }

      const promotionRoles = ["ADMIN", "PRINCIPAL", "REGISTRAR", "ACCOUNTANT", "FINANCE"];
      if (requestedPage === "student-promotion.html" && !promotionRoles.includes(role || "")) {
        window.location.replace("hr-dashboard.html");
        return;
      }
      const promotionLink = document.getElementById("student-promotion");
      if (promotionLink) {
        promotionLink.style.display = promotionRoles.includes(role || "") ? "" : "none";
      }

      if (payrollManagementPages.includes(requestedPage) && !payrollManagementRoles.includes(role || "")) {
        window.location.replace("hr-dashboard.html");
        return;
      }

      // Payroll Alphalist (v2) — ADMIN, FINANCE, ACCOUNTANT, REGISTRAR only.
      if (requestedPage === "payroll-alphalist-v2.html" && !["ADMIN", "FINANCE", "ACCOUNTANT", "REGISTRAR"].includes(role || "")) {
        window.location.replace("hr-dashboard.html");
        return;
      }
      const activityDeniedRoles = ["PARENT", "GUARDIAN", "MAINTENANCE"];
      if (requestedPage === "add-activity.html" && activityDeniedRoles.includes(role || "")) {
        window.location.replace("hr-dashboard.html");
        return;
      }

      // Employee records are restricted to users with Employment access.
      if (requestedPage === "employees-list.html" && !hrMenuRoles.includes(role || "")) {
        window.location.replace("user-list.html");
        return;
      }

      // Employee attendance sheets describe the whole staff — they sit under
      // the same HR umbrella as employees-list.html.
      if (requestedPage === "employee-attendance-list.html" && !hrMenuRoles.includes(role || "")) {
        window.location.replace("hr-dashboard.html");
        return;
      }

      // User accounts are sensitive: only ADMIN and finance roles may view
      // user-list.html. CASHIER (and everyone else) is bounced away.
      const userListRoles = ["ADMIN", "ACCOUNTANT", "FINANCE"];
      if (requestedPage === "user-list.html" && !userListRoles.includes(role || "")) {
        window.location.replace("hr-dashboard.html");
        return;
      }

      // Leave management is also part of the HR bundle.
      if (requestedPage === "leave-management.html" && !hrMenuRoles.includes(role || "")) {
        window.location.replace("hr-dashboard.html");
        return;
      }

      // The asset register carries financial and vendor data (purchase cost,
      // current value, receivables), so it sits with the payroll-style roles.
      const assetManagementPages = ["asset-list.html", "add-asset.html", "edit-asset.html"];
      const assetManagementRoles = ["ADMIN", "ACCOUNTANT", "FINANCE", "PRINCIPAL"];
      if (assetManagementPages.includes(requestedPage) && !assetManagementRoles.includes(role || "")) {
        window.location.replace("hr-dashboard.html");
        return;
      }

      // Accounting pages (chart of accounts, journal entries, ledger, reports,
      // vendors, customers, bank accounts, AP/AR bills, payments, reconciliation)
      // carry financial data — ADMIN, ACCOUNTANT, FINANCE only.
      const accountingPages = ["accounting-dashboard.html", "chart-of-accounts.html", "journal-entries.html", "general-ledger.html", "accounting-reports.html", "vendors.html", "vendor-bills.html", "accounts-payable.html", "customers.html", "customer-invoices.html", "accounts-receivable.html", "bank-accounts.html", "bank-statement-lines.html", "bank-reconciliation.html", "payments.html"];
      const accountingRoles = ["ADMIN", "ACCOUNTANT", "FINANCE"];
      if (accountingPages.includes(requestedPage) && !accountingRoles.includes(role || "")) {
        window.location.replace("hr-dashboard.html");
        return;
      }

      // Employment roles may view HR profiles; other roles need an employee
      // account to view their own profile.
      if (requestedPage === "about-me.html" && !hrMenuRoles.includes(role || "") && data.isEmployee !== true) {
        window.location.replace("hr-dashboard.html");
        return;
      }

      document.dispatchEvent(new CustomEvent("userReady", { detail: data }));

      ["firstName", "middleName", "lastName", "role"].forEach(id => {
        const el = document.getElementById(id);
        if (el) el.textContent = data[id] || "";
      });

      const profileImage = document.getElementById("profileImage");
      const profileImageDropdown = document.getElementById("profileImageDropdown");
      const genderImgMap = {
        MALE: "assets/images/admin.png",
        FEMALE: "assets/images/user10.jpg",
        DEFAULT: "assets/images/default.png"
      };
      const imgSrc = genderImgMap[data.gender?.toUpperCase()] || genderImgMap.DEFAULT;
      [profileImage, profileImageDropdown].forEach(el => {
        if (el) el.src = imgSrc;
      });

      const hideMenuItems = (sectionsToHide) => {
        document.querySelectorAll(".menu-item").forEach(item => {
          const toggle = item.querySelector(".menu-toggle .title");
          if (toggle && sectionsToHide.includes(toggle.textContent.trim())) {
            item.style.display = "none";
          }
        });
      };

      const hideByIds = (ids) => {
        ids.forEach(id => {
          const el = document.getElementById(id);
          if (el) el.style.display = "none";
        });
      };

      // Guardians and parents do not use employee HR tools.
      const employmentMenu = document.getElementById("menuEmployment");
      const employmentMenuRole = (role || "").replace(/^ROLE_/, "");
      if (employmentMenu) {
        employmentMenu.style.display = ["GUARDIAN", "PARENT"].includes(employmentMenuRole) ? "none" : "";
      }

      const allowedSystemConfigRoles = ["ADMIN", "ACCOUNTANT", "FINANCE", "PRINCIPAL"];
      const systemConfigLink = document.getElementById("system-configuration");
      if (systemConfigLink) {
        systemConfigLink.style.display = allowedSystemConfigRoles.includes(role || "") ? "" : "none";
      }

      // Employee records are visible to users with Employment access.
      const employeesListLink = document.getElementById("employees-list");
      if (employeesListLink) {
        employeesListLink.style.display = hrMenuRoles.includes(role) ? "" : "none";
      }

      // Employee attendance and leave management are part of the HR bundle.
      // Employment roles may view them.
      const employeeAttendanceLink = document.getElementById("employee-attendance-list");
      if (employeeAttendanceLink) {
        employeeAttendanceLink.style.display = hrMenuRoles.includes(role) ? "" : "none";
      }

      // Leave management is shown to Employment roles.
      const leaveManagementLink = document.getElementById("leave-management");
      if (leaveManagementLink) {
        leaveManagementLink.style.display = hrMenuRoles.includes(role) ? "" : "none";
      }

      // Payroll Alphalist — ADMIN, FINANCE, ACCOUNTANT, REGISTRAR only.
      const payrollAlphalistLink = document.getElementById("payroll-alphalist");
      if (payrollAlphalistLink) {
        payrollAlphalistLink.style.display = ["ADMIN", "FINANCE", "ACCOUNTANT", "REGISTRAR"].includes(role || "") ? "" : "none";
      }

      // HR sub-module links — Employment roles.
      const hrSubLinks = ["leave-types", "performance-evaluations", "training-records", "disciplinary-actions", "employee-separation", "departments", "job-positions", "hr-dashboard", "substitution-late", "late"];
      hrSubLinks.forEach(linkId => {
        const el = document.getElementById(linkId);
        if (el) el.style.display = hrMenuRoles.includes(role) ? "" : "none";
      });

      // My Late/Substitution — Employment roles plus employee accounts.
      const lateSubstitutionLink = document.getElementById("late-substitution-summary");
      if (lateSubstitutionLink) {
        lateSubstitutionLink.style.display = (hrMenuRoles.includes(role) || data.isEmployee === true) ? "" : "none";
      }

      // My Leave Requests — ADMIN plus employee accounts.
      const myLeaveRequestsLink = document.getElementById("my-leave-requests");
      if (myLeaveRequestsLink) {
        myLeaveRequestsLink.style.display = (hrMenuRoles.includes(role) || data.isEmployee === true) ? "" : "none";
      }

      // Keep the dashboard available as the landing page for every authenticated
      // role; restricting it here would redirect unauthorized roles right back
      // to the same page in a navigation loop.
      const hrSubPages = ["leave-types.html", "performance-evaluations.html", "training-records.html", "disciplinary-actions.html", "employee-separation.html", "departments.html", "job-positions.html", "substitution-late.html", "late.html"];
      if (hrSubPages.includes(requestedPage) && !hrMenuRoles.includes(role || "")) {
        window.location.replace("hr-dashboard.html");
        return;
      }

      // My Late/Substitution — Employment roles plus employee accounts.
      if (requestedPage === "late-substitution-summary.html" && !hrMenuRoles.includes(role || "") && data.isEmployee !== true) {
        window.location.replace("hr-dashboard.html");
        return;
      }

      // My Leave Requests — Employment roles plus employee accounts.
      if (requestedPage === "my-leave-requests.html" && !hrMenuRoles.includes(role || "") && data.isEmployee !== true) {
        window.location.replace("hr-dashboard.html");
        return;
      }

      // The whole Assets section is hidden for roles that cannot open its
      // pages, matching the page guard above.
      const assetsMenuSection = document.getElementById("menuAssets");
      if (assetsMenuSection) {
        assetsMenuSection.style.display = assetManagementRoles.includes(role || "") ? "" : "none";
      }

      // The whole Accounting section is hidden for roles that cannot open its
      // pages, matching the page guard above.
      const accountingMenuSection = document.getElementById("menuAccounting");
      if (accountingMenuSection) {
        accountingMenuSection.style.display = accountingRoles.includes(role || "") ? "" : "none";
      }

      // About Me is a personal HR profile: ADMIN plus employee accounts.
      const aboutMeLink = document.getElementById("about-me");
      if (aboutMeLink) {
        aboutMeLink.style.display = (hrMenuRoles.includes(role) || data.isEmployee === true) ? "" : "none";
      }

      const myAttendanceLink = document.getElementById("employee-attendance");
      if (myAttendanceLink) {
        myAttendanceLink.style.display = (hrMenuRoles.includes(role) || data.isEmployee === true) ? "" : "none";
      }

      if (requestedPage === "employee-attendance.html" && !hrMenuRoles.includes(role || "") && data.isEmployee !== true) {
        window.location.replace("hr-dashboard.html");
        return;
      }

      const payrollSummaryReportLink = document.getElementById("payroll-summary-report");
      const payrollSummaryReportRoles = ["ADMIN", "FINANCE", "ACCOUNTANT"];
      if (payrollSummaryReportLink) {
        payrollSummaryReportLink.style.display = payrollSummaryReportRoles.includes(role || "") ? "" : "none";
      }
      const payrollTransactionProoflistLink = document.getElementById("payroll-transaction-prooflist");
      if (payrollTransactionProoflistLink) {
        payrollTransactionProoflistLink.style.display = payrollSummaryReportRoles.includes(role || "") ? "" : "none";
      }
      const payrollRegisterReportLink = document.getElementById("payroll-register-report");
      if (payrollRegisterReportLink) {
        payrollRegisterReportLink.style.display = payrollSummaryReportRoles.includes(role || "") ? "" : "none";
      }

      const libraryRoleIds = ["book-inventory", "add-book-inventory"];
      if (!( ["ADMIN", "REGISTRAR", "PRINCIPAL", "ACCOUNTANT", "LIBRARIAN", "CASHIER", "FINANCE"].includes(role || "") )) {
        hideByIds(libraryRoleIds);
        const librarySection = document.getElementById("menuLibrary");
        if (librarySection) librarySection.style.display = "none";
      }

      const clinicSection = document.getElementById("menuClinic");
      if (clinicSection) {
        const clinicRoles = ["NURSE", "REGISTRAR", "ADMIN", "PRINCIPAL"];
        clinicSection.style.display = clinicRoles.includes(role || "") ? "" : "none";
      }

      // --- Role-based filtering ---
      switch (role) {
        case "PARENT":
        case "GUARDIAN":
          hideMenuItems(["Grades","Payroll","Loans", "Reports", "Teachers","Users"]);
          hideByIds([
            "add-pos","pos-list","add-subject","subject-list","add-teacher","add-teacher-schedule",
            "teacher-schedule-list","teacher-list","add-book","pay-tuition","tuition-fee-list","teacher-dashboard",
            "grading-list","add-grades","learning-areas","quarterly-remarks","add-remarks",
            "character-traits","add-traits","attendance-list","add-attendance","initial-grades",
            "student-ranking","summary-of-grades", "pay-reminder",
            "add-activity","student-activity-list","tuition-update","tuition-update-history","credit-debit-reference","customer-statement-list",
            "loans-list"
          ]);
          break;

        case "SECRETARY":
          hideMenuItems(["Users", "Billing", "Reports"]);
          hideByIds(["tuition-update","tuition-update-history","credit-debit-reference"]);
          break;

        case "REGISTRAR":
        case "PRINCIPAL":
          hideMenuItems(["Users"]);
          hideByIds(["add-student","student-ranking","summary-of-grades","tuition-update","tuition-update-history","credit-debit-reference"]);
          break;
        
        case "CASHIER":
          hideMenuItems(["Teachers","Grades","Library","Payroll","Loans","Users"]);
          hideByIds([
            "add-student","student-ranking","teacher-dashboard","add-teacher-schedule","teacher-schedule-list","teacher-list","add-teacher",
            "add-user","credit-debit-reference","student-activity-list","loans-list","user-list",
            "tuition-update","tuition-update-history"
          ]);
          break;

        case "ACCOUNTANT":
        case "FINANCE":
          hideMenuItems(["Teachers","Grades","Library"]);
          hideByIds([
            "add-student","student-ranking","teacher-dashboard","add-teacher-schedule","teacher-schedule-list","teacher-list","add-teacher",
            "add-user","student-activity-list"
          ]);
          break;

        case "TEACHER":
          hideMenuItems(["Billing","Payroll","Loans","Reports","Users"]);
          hideByIds([
            "add-student","teacher-list","add-teacher","add-teacher-schedule",
            "tuition-fee-list","book-list","add-book","add-subject","subject-list",
            "grading-list","add-grades","quarterly-remarks","add-remarks",
            "character-traits","add-traits","attendance-list","add-attendance","initial-grades",
            "pay-reminder","student-activity-list","tuition-update","tuition-update-history","credit-debit-reference",
            "customer-statement-list","loans-list"
          ]);
          break;

        case "LIBRARIAN":
          hideMenuItems(["Teachers","Grades","Billing","Payroll","Loans","Reports","Users"]);
          hideByIds([
            "add-student","student-ranking","teacher-dashboard","add-teacher-schedule","teacher-schedule-list","teacher-list","add-teacher",
            "learning-areas","subject-list","add-subject","grading-list","add-grades","initial-grades",
            "quarterly-remarks","add-remarks","character-traits","add-traits","attendance-list","add-attendance",
            "summary-of-grades","billing-statement-list","pos-list","add-pos","book-list","add-book",
            "tuition-fee-list","pay-tuition","pay-reminder","daily-summary-report","user-list","add-user",
            "tuition-update","tuition-update-history","credit-debit-reference","customer-statement-list",
            "loans-list"
          ]);
          break;

        case "NURSE":
          hideMenuItems(["Teachers","Grades","Library","Billing","Payroll","Loans","Reports","Users"]);
          hideByIds([
            "add-student","student-ranking","teacher-dashboard","add-teacher-schedule","teacher-schedule-list","teacher-list","add-teacher",
            "learning-areas","subject-list","add-subject","grading-list","add-grades","initial-grades",
            "quarterly-remarks","add-remarks","character-traits","add-traits","attendance-list","add-attendance",
            "summary-of-grades","billing-statement-list","pos-list","add-pos","book-list","add-book",
            "tuition-fee-list","pay-tuition","pay-reminder","daily-summary-report","user-list","add-user",
            "book-inventory","add-book-inventory","tuition-update","tuition-update-history","credit-debit-reference","customer-statement-list",
            "loans-list"
          ]);
          break;

        case "GUIDANCE":
          hideMenuItems(["Teachers","Grades","Library","Billing","Payroll","Loans","Reports","Users"]);
          hideByIds([
            "add-student","student-ranking","teacher-dashboard","add-teacher-schedule","teacher-schedule-list","teacher-list","add-teacher",
            "learning-areas","subject-list","add-subject","grading-list","add-grades","initial-grades",
            "quarterly-remarks","add-remarks","character-traits","add-traits","attendance-list","add-attendance",
            "summary-of-grades","billing-statement-list","pos-list","add-pos","book-list","add-book",
            "tuition-fee-list","pay-tuition","pay-reminder","daily-summary-report","user-list","add-user",
            "book-inventory","add-book-inventory","tuition-update","tuition-update-history","credit-debit-reference","customer-statement-list",
            "loans-list"
          ]);
          break;

        case "MAINTENANCE":
          hideMenuItems(["Academics","Billing","Payroll","Loans","Reports","Users"]);
          break;

        case "STAFF":
          hideMenuItems(["Teachers","Grades","Library","Billing","Payroll","Loans","Reports","Users"]);
          hideByIds(["student-list","add-student","student-activity-list","loans-list"]);
          break;

        default:
          break;
      }

      const addActivityLink = document.getElementById("add-activity");
      if (addActivityLink) {
        addActivityLink.style.display = activityDeniedRoles.includes(role || "") ? "none" : "";
      }

      // --- Payroll visibility ---
      const payrollSection = document.getElementById("menuPayroll");
      const payrollAdminRoles = payrollManagementRoles;
      const payrollDashboardRoles = payrollManagementRoles;
      const schoolDashboardLink = document.getElementById("school-dashboard");
      const schoolDashboardRoles = ["ADMIN", "ACCOUNTANT", "FINANCE", "SECRETARY"];
      const isEmployee = data.isEmployee === true;
      const payrollMgmtIds = ["payroll", "payroll-employees", "payroll-credit-debit", "credit-debit-reference"];
      const payrollDashboardLink = document.getElementById("payroll-dashboard");
      const payslipLink = document.getElementById("payslip");

      // Only payroll admins get the management links.
      const isPayrollAdmin = payrollAdminRoles.includes(role);
      if (isPayrollAdmin) {
        payrollMgmtIds.forEach(id => { const el = document.getElementById(id); if (el) el.style.display = ""; });
      } else {
        payrollMgmtIds.forEach(id => { const el = document.getElementById(id); if (el) el.style.display = "none"; });
      }

      // The dashboard is restricted to the three finance-related roles only.
      if (payrollDashboardRoles.includes(role)) {
        if (payrollDashboardLink) payrollDashboardLink.style.display = "";
      } else {
        if (payrollDashboardLink) payrollDashboardLink.style.display = "none";
      }

      if (schoolDashboardRoles.includes(role)) {
        if (schoolDashboardLink) schoolDashboardLink.style.display = "";
      } else {
        if (schoolDashboardLink) schoolDashboardLink.style.display = "none";
      }

      // The PaySlip entry is visible to employees (isEmployee = true) for their own
      // payslips, and to payroll admins (ADMIN/ACCOUNTANT/FINANCE) so they can
      // open any employee's payslips via ?employeeNumber=...
      const canSeePayslip = isEmployee || isPayrollAdmin;
      if (payslipLink) payslipLink.style.display = canSeePayslip ? "" : "none";

      // Show the Payroll menu section only if this user has something to see in it.
      if (payrollSection) {
        const hasPayrollAccess = isPayrollAdmin || isEmployee;
        payrollSection.style.display = hasPayrollAccess ? "" : "none";
      }

      // Loans section: finance/admin roles manage every loan record, employees
      // get the same entry point but only ever see their own loans.
      const loansSection = document.getElementById("menuLoans");
      const loansLink = document.getElementById("loans-list");
      const sssLoansLink = document.getElementById("sss-loans-list");
      const peraaLoansLink = document.getElementById("peraa-loan-list");
      const pagibigLoansLink = document.getElementById("pagibig-loan-list");
      const loansRoles = ["ADMIN", "ACCOUNTANT", "FINANCE"];
      const canSeeLoans = loansRoles.includes(role || "") || isEmployee === true;
      if (loansSection) {
        loansSection.style.display = canSeeLoans ? "" : "none";
      }
      if (loansLink) {
        loansLink.style.display = canSeeLoans ? "" : "none";
      }
      // The SSS program entry mirrors the COMPANY one: same roles, same employee
      // self-service visibility.
      if (sssLoansLink) {
        sssLoansLink.style.display = canSeeLoans ? "" : "none";
      }
      // The PERAA program entry mirrors the COMPANY/SSS ones too.
      if (peraaLoansLink) {
        peraaLoansLink.style.display = canSeeLoans ? "" : "none";
      }
      // The Pag-ibig program entry mirrors the others too.
      if (pagibigLoansLink) {
        pagibigLoansLink.style.display = canSeeLoans ? "" : "none";
      }

      // --- Highlight active link ---
      const currentPage = window.location.pathname.split("/").pop();
      const requestedMenu = new URLSearchParams(window.location.search).get("menu");
      // Pages like student-activity-list.html / add-activity.html are shared by
      // Library and Clinic workflows, so their links carry a ?menu=<id> param to
      // disambiguate which sidebar entry to highlight. Fall back to the page name
      // when no param is present.
      const currentId = requestedMenu && document.getElementById(requestedMenu)
        ? requestedMenu
        : currentPage === "payroll-alphalist-v2.html"
          ? "payroll-alphalist"
          : currentPage.replace(".html", "");
      const activeLink = document.getElementById(currentId);
      if (activeLink) {
        activeLink.classList.add("active");

        const subParent = activeLink.closest(".menu-item.after-sub-menu");
        if (subParent) {
          subParent.classList.add("open");
          const toggle = subParent.querySelector(".menu-toggle");
          if (toggle) toggle.classList.add("active");
        }

        // Top-level sidebar sections are the only li.menu-item elements that
        // carry a "menu*" id (nested sub-level items have no id), so match them
        // generically. This keeps every section — including Employment and
        // Events — auto-opening for its active page without maintaining a
        // hardcoded list that silently misses new sections.
        const mainSection = activeLink.closest(".menu-item[id^='menu']");
        if (mainSection && currentPage !== "payroll-alphalist-v2.html") {
          mainSection.classList.add("open");
          const toggle = mainSection.querySelector(":scope > .menu-toggle");
          if (toggle) toggle.classList.add("active");
        }
      }

      if (currentPage === "payroll-alphalist-v2.html") {
        const payrollSection = document.getElementById("menuPayroll");
        if (payrollSection) {
          payrollSection.classList.remove("open");
          const toggle = payrollSection.querySelector(":scope > .menu-toggle");
          if (toggle) toggle.classList.remove("active");
        }
      }

      const sectionSelect = document.getElementById("section");
      if (sectionSelect) {
        if (["ADMIN","REGISTRAR","PRINCIPAL","ACCOUNTANT","CASHIER","FINANCE"].includes(role)) {
          sectionSelect.removeAttribute("disabled");
        } else {
          sectionSelect.setAttribute("disabled", true);
        }
      }

      const logoutLink = document.getElementById("side-logout");
      if (logoutLink) logoutLink.style.display = "block";
    })
    .catch(err => {
      console.error(err);
      window.location.href = "sign-in.html";
    });
});
