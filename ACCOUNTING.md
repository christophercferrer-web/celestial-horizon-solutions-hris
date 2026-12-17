# Accounting Feature — User Guide

**System:** Celestial Horizon Solutions - Human Resource Information System (HRIS)
**Module:** Accounting / Finance
**Applicable Roles:** ADMIN, ACCOUNTANT, FINANCE
**Last Updated:** 2026-10-20

---

## 1. Overview

The Accounting module provides double-entry bookkeeping capabilities for Celestial Horizon Solutions. It enables authorized finance staff to:

- Maintain the **Chart of Accounts** (assets, liabilities, equity, revenue, expense)
- Record **Journal Entries** with balanced debit/credit lines
- Review the **General Ledger** per account with running balances
- Generate **Accounting Reports**: Trial Balance, Income Statement, Balance Sheet

All accounting data is stored using standard double-entry principles: every journal entry must have total debits equal to total credits.

---

## 2. Access Control

### Allowed Roles

Only the following system roles can access any Accounting page or API endpoint:

| Role | Access |
|------|--------|
| ADMIN | Full access — all pages and actions |
| ACCOUNTANT | Full access — all pages and actions |
| FINANCE | Full access — all pages and actions |
| All other roles | Denied (403) — redirected away from accounting pages |

### Client-Side Guards (`uth.js)

The `uth.js module enforces page-level access at the browser level. The accounting pages are registered under:

`js
const accountingPages = ["chart-of-accounts.html", "journal-entries.html", "general-ledger.html", "accounting-reports.html"];
const accountingRoles = ["ADMIN", "ACCOUNTANT", "FINANCE"];
`

If a user without one of these roles attempts to open an accounting page directly, they are redirected to hr-dashboard.html.

### Server-Side Guards

Every accounting controller validates the session role on each request:

- **ChartAccountController** — /api/accounting/accounts — roles: ADMIN, ACCOUNTANT, FINANCE
- **JournalEntryController** — /api/accounting/journal-entries — roles: ADMIN, ACCOUNTANT, FINANCE
- **LedgerController** — /api/accounting — roles: ADMIN, ACCOUNTANT, FINANCE

Unauthenticated or unauthorized requests receive HTTP 403 Forbidden.

---

## 3. Navigation

The Accounting section appears in the left sidebar under the **Accounting** menu item (icon: `ccount_balance).

| Sidebar Item | Page URL | Description |
|--------------|----------|-------------|
| Chart of Accounts | chart-of-accounts.html | Manage account master data |
| Journal Entries | journal-entries.html | Create, view, and void journal entries |
| General Ledger | general-ledger.html | View per-account transaction history |
| Reports | `ccounting-reports.html | Trial Balance, Income Statement, Balance Sheet |

---

## 4. Chart of Accounts

**Page:** chart-of-accounts.html  
**API:** GET/POST/PUT/DELETE /api/accounting/accounts

### Purpose

The Chart of Accounts is the master list of all accounts used in double-entry bookkeeping. Each account has a code, name, type, optional parent, and active status.

### Account Types

| Type | Description | Normal Balance |
|------|-------------|----------------|
| ASSET | Resources owned by the school (cash, bank, receivables) | Debit |
| LIABILITY | Obligations owed (loans, payables) | Credit |
| EQUITY | Owner's equity / fund balance | Credit |
| REVENUE | Income (tuition, fees, donations) | Credit |
| EXPENSE | Operating costs (salaries, utilities, supplies) | Debit |

### How to Use

1. **View accounts:** Open the Chart of Accounts page. All active accounts load automatically in a searchable table.
2. **Add an account:** Click **Add Account**, fill in:
   - **Code** (e.g., 1000, 4000) — unique identifier
   - **Name** (e.g., Cash on Hand, Tuition Revenue)
   - **Type** — select from Asset, Liability, Equity, Revenue, Expense
   - **Parent** — optional parent account for hierarchical grouping
   - **Status** — Active or Inactive
3. **Edit an account:** Click the edit icon on any row to modify name, type, parent, or status.
4. **Delete an account:** Click the delete icon. Deletion is blocked if the account is referenced by existing journal entries.
5. **Search:** Use the search box to filter accounts by code or name.

---

## 5. Journal Entries

**Page:** journal-entries.html  
**API:** GET/POST/PUT /api/accounting/journal-entries

### Purpose

Journal Entries record every financial transaction using double-entry bookkeeping. Each entry consists of:
- Entry number (auto-generated)
- Entry date
- Description / reference
- One or more journal lines (debit or credit amounts to specific accounts)
- Status (Posted or Voided)

### How to Use

#### Creating a Journal Entry

1. Click **Add Entry** (or the primary action button on the page).
2. Set the **Entry Date** and **Description** (optional reference).
3. Add journal lines:
   - Select an **Account** from the Chart of Accounts dropdown
   - Enter **Debit** or **Credit** amount (not both on the same line)
   - Click **Add line** to add more lines
4. The page shows running totals for **Total Debit** and **Total Credit**.
5. The entry must balance (Total Debit = Total Credit) before saving.
6. Click **Save** to post the entry.

#### Viewing Entry Details

Click the view icon on any entry row to see all journal lines in a modal dialog.

#### Voiding an Entry

1. Click the void icon on a posted entry.
2. Confirm in the "Void Entry" dialog.
3. The entry status changes to VOIDED. It remains in the audit trail but no longer affects account balances.

#### Filtering

Use the filter controls to narrow entries by:
- Search text (entry number, description, reference)
- Reference type (MANUAL, STUDENT_FEE, CUSTOMER_FEE, POS, PAYROLL)
- Status (POSTED, VOIDED)
- Date range (start date, end date)

---

## 6. General Ledger

**Page:** general-ledger.html  
**API:** GET /api/accounting/ledger

### Purpose

The General Ledger shows the chronological transaction history for a single account, with a running balance after each line.

### How to Use

1. Select an **Account** from the dropdown (populated from active Chart of Accounts).
2. Choose a **Start Date** and **End Date**.
3. Click **View** (or the load trigger).
4. The table displays:
   - Entry # (journal entry number)
   - Date
   - Description
   - Debit amount
   - Credit amount
   - Running Balance
5. Totals for the period are shown at the bottom.

> **Tip:** If no data appears, verify that an account is selected and that journal entries exist for that account within the chosen date range.

---

## 7. Accounting Reports

**Page:** `ccounting-reports.html  
**API:** GET /api/accounting/trial-balance, /api/accounting/income-statement, /api/accounting/balance-sheet

### Purpose

Three standard financial statements are generated on demand:

| Report | Parameters | Description |
|--------|-----------|-------------|
| Trial Balance | Start Date, End Date | Lists all accounts with debit/credit totals; verifies debits = credits |
| Income Statement | Start Date, End Date | Revenue minus expenses = net income for the period |
| Balance Sheet | As-of Date | Assets, liabilities, and equity at a point in time |

### How to Use

1. Set the **Start Date** and **End Date** (defaults to current year-to-date).
2. Reports load automatically on page load and when dates change.
3. **Trial Balance:** Review each account's debit and credit totals. The report shows total debits and total credits — they should match.
4. **Income Statement:** Review revenue accounts, expense accounts, total revenue, total expense, and net income.
5. **Balance Sheet:** Review asset, liability, and equity accounts as of the selected date.
6. **Print:** Use the browser print function (Ctrl+P / Cmd+P). The page includes a print stylesheet that hides the sidebar and controls (
o-print elements).

---

## 8. API Reference

All accounting APIs are REST endpoints under /api/accounting/. All require an authenticated session with role ADMIN, ACCOUNTANT, or FINANCE.

### Chart of Accounts

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/accounting/accounts | List all accounts |
| GET | /api/accounting/accounts/active | List active accounts only |
| GET | /api/accounting/accounts/{id} | Get account by ID |
| POST | /api/accounting/accounts | Create account |
| PUT | /api/accounting/accounts/{id} | Update account |
| DELETE | /api/accounting/accounts/{id} | Delete account (if unused) |

### Journal Entries

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/accounting/journal-entries | Search entries (pageable, with filters) |
| GET | /api/accounting/journal-entries/{id} | Get entry by ID |
| GET | /api/accounting/journal-entries/{id}/lines | Get journal lines for an entry |
| POST | /api/accounting/journal-entries | Create a new entry |
| PUT | /api/accounting/journal-entries/{id}/void | Void an entry |

### Ledger & Reports

| Method | Endpoint | Parameters |
|--------|----------|------------|
| GET | /api/accounting/trial-balance | startDate, endDate |
| GET | /api/accounting/income-statement | startDate, endDate |
| GET | /api/accounting/balance-sheet | `sOfDate |
| GET | /api/accounting/ledger | `ccountCode, startDate, endDate |

---

## 9. Troubleshooting

| Issue | Likely Cause | Resolution |
|-------|-------------|------------|
| Redirected to student list when opening an accounting page | User role is not ADMIN/ACCOUNTANT/FINANCE | Log in with an authorized role or contact system administrator |
| 403 Forbidden on API request | Session expired or role not authorized | Re-authenticate; verify role in session |
| "Total debits must equal total credits" error | Journal entry lines are out of balance | Adjust debit/credit amounts so totals match before saving |
| Cannot delete an account | Account is referenced by existing journal entries | Void related entries first, or mark the account inactive instead |
| General Ledger shows no rows | No journal entries for the selected account/date range | Verify account selection and date range; check that entries exist |
| Report totals don't match | Unposted or voided entries, or date-range mismatch | Confirm entries are POSTED (not VOIDED) and dates are correct |

## 10. Related Features

- **Tuition Fees & Customer Fees** — generate STUDENT_FEE and CUSTOMER_FEE reference-type journal entries automatically
- **Point of Sale (POS)** — generates POS reference-type journal entries
- **Payroll** — generates PAYROLL reference-type journal entries
- **Student Management** — fee payments flow into the accounting module

---

*End of Accounting Feature User Guide*
