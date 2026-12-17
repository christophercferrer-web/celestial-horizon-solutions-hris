# Celestial Horizon Solutions — ERP

**System:** Student & School Management System (SMS)
**Organization:** Celestial Horizon Solutions (`https://celestialhorizon.solutions`)
**Document type:** Project overview and technical presentation
**Date:** September 2026

---

## 1. Executive Summary

Celestial Horizon Solutions HRIS is an **integrated Enterprise Resource Planning (ERP) system for a private school**. Where a typical school system handles one or two functions — say, attendance and grades — an ERP unifies *every* administrative function that consumes money, people, or time into a single database and a single interface.

This system covers the full institutional lifecycle:

| Function | Capability |
|---|---|
| **Student Management** | Enrollment lifecycle, LRN issuance, profiles, promotion, status tracking |
| **Academics** | Subject/load assignment, teacher scheduling, quarterly grading, remarks, traits, ranking |
| **Finance** | Tuition fees, billing, cashiering, POS, statements, payment reminders, penalties |
| **Human Resources** | Employee records, payroll runs, credit/deduction references |
| **Health & Welfare** | Medical records, medical activity log |
| **Inventory** | Book catalogue, stock levels, per-level pricing |
| **Governance** | Role-based access control, audit history, system configuration |

The central design principle is a **single source of truth**. A student's identifier (LRN) ties together their grades, fees, attendance, medical file, and payroll-deducted adjustments. When a cashier records a payment, it is immediately reflected in the ledger, the reminder engine, and the parent's view. There is no re-keying between departments — the defining property of a true ERP rather than a set of disconnected point solutions.

---

## 2. Problem Statement

Schools commonly run on spreadsheets, paper ledgers, and disconnected software bought per department. This creates predictable failure modes:

1. **Duplicated data entry** — the same student is typed into the registrar's file, the cashier's book, and the teacher's class list.
2. **Financial blind spots** — tuition increases are applied by hand in a spreadsheet, so an increase can be applied to some grade levels and forgotten for others, with no record of who authorised it.
3. **Uncollectable accounts** — reminders are sent manually to whoever the cashier remembers owing, with no systematic way to distinguish a genuine arrear from a parent who has *already paid ahead*.
4. **No audit trail** — when a fee schedule is wrong, there is no way to reconstruct what it looked like before, and no way to roll it back.
5. **Reporting by hand** — a principal needing a ranking, a grade summary, or a daily cash report waits hours or days for someone to build it in Excel.

This system replaces all five with a single application, a single database, and role-scoped access.

---

## 3. System Architecture

### 3.1 Technology Stack

| Layer | Technology | Version |
|---|---|---|
| Language | Java | 21 (LTS) |
| Framework | Spring Boot | 3.5.14 |
| Persistence | Spring Data JPA / Hibernate | 6.6 |
| Database | MySQL | 8 (Docker) |
| Security | Spring Security + JJWT | 0.11.5 |
| Build | Maven | — |
| Frontend | Server-rendered HTML, Bootstrap 5, ApexCharts, Remixicon | — |
| Email | Spring Mail (SMTP) | — |
| Testing | JUnit 5, Mockito, AssertJ, H2 (test scope) | — |

### 3.2 Feature-Oriented Modular Design

The backend groups code by business capability. Each feature owns its HTTP,
service, persistence, entity, and DTO packages, making related code easier to
locate and change together:

```
com.hris
├── academics/   — grading, subjects, teachers, and schedules
├── finance/     — fees, payments, accounting, customers, and vendors
├── governance/  — authentication, users, and system configuration
├── health/      — student medical records and activity
├── inventory/   — books and book inventory
├── people/      — employees, payroll, leave, and training
├── students/    — student profiles, enrollment, attendance, and activities
├── shared/      — cross-feature utilities, email, and exception handling
└── config/      — application-wide security and framework configuration
```

Feature packages contain subpackages such as `controller`, `service`,
`repository`, `entity`, and `dto`. The application remains a single Spring Boot
deployment; these package boundaries organize the code without introducing
separate services.

- **Controllers** handle HTTP requests and delegate feature operations.
- **Services** own business rules and transactional boundaries.
- **Repositories** isolate persistence and Spring Data queries.
- **DTOs** separate API-facing data from persistence entities.

### 3.3 Deployment Topology

The application and its database run as Dockerised services:

```
sms-mysql   mysql:8        0.0.0.0:3306 → 3306
sms (app)   Spring Boot    0.0.0.0:8080 → 8080
```

Database credentials, mail settings, and the public domain are injected as environment variables (`DB_URL`, `DB_USER`, `DB_PASS`, `MAIL_USER`, `MAIL_PASS`) rather than hardcoded — the same artifact promotes from local to production without a rebuild. A local profile (`application-local.properties`) provides developer defaults.

Schema management uses `spring.jpa.hibernate.ddl-auto=update` for development, with versioned SQL scripts under `src/main/resources/db/seed/` for controlled production changes.


---

## 4. Functional Modules

### 4.1 Student Management (Registrar)

The registrar module manages the student lifecycle from application through graduation.

- **Enrollment** — captures applicant details and auto-issues an **LRN** (Learning Reference Number) for Preschool and Kindergarten entrants, where no student number exists yet. LRN is the permanent key that survives promotion and transfer.
- **Status workflow** — students move through `CREATED → PENDING → ENROLLED`, with transitions validated server-side.
- **Profile** — personal details, level, section, guardian linkage, photo, and per-quarter grading flags.
- **Quarter availability** — each student carries `enableQ1`…`enableQ4` booleans, letting the registrar enable grading per student per quarter independently of the school-wide setting.
- **Promotion** — level and section changes with history preserved.

### 4.2 Academics

**Subjects and learning areas** are catalogued with per-level offerings. **Teacher loads** assign subjects to teachers; **teacher schedules** place them in a level/section/time grid, which also drives the Summary of Grades landing page (grouped by class, ordered Preschool → Kindergarten → Grade 1…6).

**Grading** operates on a four-quarter model aligned to the Philippine school year (June–May):

| Quarter | Months |
|---|---|
| Q1 | June – August |
| Q2 | September – November |
| Q3 | December – February |
| Q4 | March – May |

The system computes final grades from written work, performance tasks, and quarterly assessments, applying differentiated assessment weights (0.20 for upper levels, 0.30 otherwise) and DepEd-style grade-to-point conversion. Grade 1 reports letter descriptors rather than numeric grades.

**Class-level visibility** is enforced by two independent gates that must both pass: the student's own `enableQn` flag **and** the school-wide `gradingQn` configuration. Teachers, administrators, and registrars bypass these restrictions; parents and guardians do not.

Derived views include per-student grade sheets, per-subject summaries, per-level overall summaries, subject summaries by level, and class rankings.

### 4.3 Finance and Billing

The finance module is the most intricate part of the system, covering the full tuition lifecycle.

**Fee structures.** Tuition is defined per level and per payment frequency — Annually, Semi-Annually, Quarterly, and Monthly — each with a distinct payable amount, installment amount, and total. A `TuitionFee` row therefore encodes a *pricing schedule*, not a single price.

**Billing and collection.** A billing statement (SOA) is generated per student, carrying an auto-generated SOA number, the resolved tuition schedule, discounts, and totals. The cashier records payment against it, producing an invoice. `StudentFee` and `CustomerFee` cover student billing and walk-in customer billing respectively.

**Point of Sale.** Retail transactions (books, uniforms, miscellaneous) are recorded through a dedicated POS flow, separate from tuition collection.

**Statements and reporting.** Billing statement lists, customer statements, and daily summary reports are generated on demand, with edit/delete actions scoped to ADMIN and REGISTRAR.

### 4.4 Tuition Forecasting (a worked example)

Rather than editing fee tables by hand, the school models tuition increases as a forecast.

The administrator enters the current base tuition, student headcount, and **23 operating-expense line items** spanning personnel (salaries, professional fees, SSS, PhilHealth, Pag-IBIG, retirement), facilities (rental, repairs, security, insurance), utilities, educational costs (supplies, printing, books, miscellaneous), regulatory costs, and other (transportation, representation, charitable contribution, capital expenditure).

The engine then:

1. **Sums** all 23 expense inputs into total expenses.
2. **Divides** by headcount to derive the tuition each student must bear.
3. **Compares** that against the baseline to obtain a percentage change.
4. **Applies** the resulting multiplier to every fee row across every level and frequency.


### 4.5 Payment Reminders and Penalties

The reminder engine chases arrears intelligently rather than sending blanket notices.

For each frequency, it determines how much is outstanding and accumulates a penalty per unpaid month (₱20 monthly, ₱30 quarterly, ₱60 semi-annually). Critically, **a student whose stored `paymentMonth` is the selected month or later is not reminded at all** — if October is selected and the student's payment month reads October, November, or December, they have already paid and are correctly excluded.

The payment month is authoritative; the record date only supplies the year. This distinction matters because a statement issued in July may settle an October installment, and the engine must still recognise that payment rather than discard it as a prior-cycle transaction.

**Late penalty policy** scales with frequency and accrues monthly from the due date through the September–March cycle window.

### 4.6 Human Resources and Payroll

Employee records pair with a payroll engine supporting batch runs, per-employee detail, credit and deduction references, and dashboard reporting.

- `Payroll` and `PayrollLineItem` capture a run and its individual components.
- `EmployeePayrollEntry` records each employee's participation in a run.
- `CreditDebitReference` maintains standing adjustments applied across runs.

Payroll is the most tightly guarded module in the system. A dedicated servlet filter (`PayrollAccessFilter`) intercepts both the payroll pages and the payroll/credit-debit APIs before any controller executes, permitting only **ADMIN, ACCOUNTANT, and FINANCE**. Unauthorised page requests redirect; unauthorised API calls receive 403 (or 401 when not logged in). Employees retain a deliberately narrow self-service exception via `/api/payroll/mine`.

### 4.7 Health and Welfare

`MedicalRecord` and `StudentMedicalRecord` maintain per-student health files; `MedicalActivity` logs discrete events (consultations, treatments) against them. This is surfaced in the student profile as a dedicated medical record view.

### 4.8 Inventory

`Book` holds catalogue data with per-level pricing; `BookInventory` tracks stock levels. The billing flow pulls book pricing into customer statements, linking inventory to finance. Access is scoped — ADMIN and REGISTRAR see the full catalogue, other roles are filtered by level.

### 4.9 Access Control and Governance

The system defines **16 roles** across academic, administrative, financial, and support functions:

| Category | Roles |
|---|---|
| Executive | ADMIN, PRINCIPAL |
| Academic | TEACHER, STUDENT, PARENT, GUARDIAN, GUIDANCE, SECRETARY |
| Finance | CASHIER, ACCOUNTANT, FINANCE |
| Operations | REGISTRAR, NURSE, LIBRARIAN, MAINTENANCE, STAFF |

Authorisation is enforced at three layers:

1. **Server-side filters** — `PayrollAccessFilter` runs at highest precedence, before dispatch.
2. **Controller guards** — endpoints check the session role and scope queries accordingly (e.g. teachers see only their own loads, book access filtered by level).
3. **Client-side navigation** — a shared `auth.js` hides or disables menu items and controls unavailable to the current role, so users are not offered actions they cannot perform.

`SystemConfiguration` holds institution-wide settings: school year and per-quarter grading switches, which the academic modules read to determine which quarters are live.

---

## 5. Testing and Quality

The project maintains an automated test suite of **384 tests** across **73 test classes**, executed with `mvn test`.

| Test type | Coverage |
|---|---|
| Service unit tests | Business rules in isolation with mocked repositories |

---

## 6. Design Decisions Worth Highlighting

**Baseline-relative forecasting rather than absolute comparison.** The first tuition forecast compared a projected per-student cost against the base tuition printed on the fee schedule. Because a fee schedule figure represents one grade level while the budget spans the whole school, the two never reconciled — producing a spurious 22.92% increase on a completely unchanged budget. Anchoring the calculation to a baseline record made "no change → 0%" true by construction.

**Derived enum ordering rather than alphabetical sorting.** Class lists were previously sorted by raw API row order, and a naive alphabetical fix would fail at Grade 10. Ordering now derives from the canonical `Level` and `Section` enums, so the sequence stays correct as the school adds levels.

**Revert as rewind, not undo.** Reverting an update discards every later increase. The system models this truthfully by marking all affected records as no longer in effect, keeping the history honest and the baseline consistent.

**Payment month over record date for settlement.** A fee statement can be issued weeks before the installment it settles. Treating the record date as authoritative caused correctly-paid students to be chased; the stored `paymentMonth` is now the deciding factor.

**Money as `double`.** Fee amounts are stored as `double` rather than `BigDecimal`. Rounding is applied explicitly to two decimals at computation boundaries. This is a known trade-off: it is adequate for the current scale and is consistently rounded, but `BigDecimal` would be the correct choice for a financial system handling larger volumes or multi-currency, and is a recommended future hardening step.

---

## 7. Security Considerations

Security is implemented across the stack:

- **Session-based authentication** with Spring Security; the session carries user identity and role.
- **JWT (JJWT)** support for token-based API consumption.
- **Server-enforced authorisation** on sensitive modules, most notably payroll.
- **Scoped data access** — teachers are restricted to their own classes; registrars and admins see the whole school; role-based menu and control visibility prevents users reaching for actions they lack permission to perform.

**Known limitation — client-side grade visibility.** In `student-grade.html`, the quarterly grade restrictions for PARENT and GUARDIAN are enforced *in the browser*. The API response is fetched before the interface filters it, so the underlying data reaches the client regardless of the user's role. The controls are effective in normal use but are cosmetic as a security boundary. Enforcing the same rule in the corresponding controller and service layer is the recommended next step.

---

## 8. Current Status and Future Work

### Delivered
All modules above are implemented and covered by an automated test suite. The system is deployed and in use at Celestial Horizon Solutions.

### Recommended next steps

**Priority — security**
- Move grade-visibility rules from the browser to the server, so parents and guardians receive only the data they are entitled to.

**Priority — correctness**
- Migrate monetary fields from `double` to `BigDecimal`.
- Extend the `paymentMonth`-authoritative rule to quarterly and semi-annual reminders, which currently retain date-first logic and could exhibit the same class of defect with early-issued statements.

**Enhancement**
- Derive an enrolment-weighted average tuition from per-level student counts, replacing single-level pricing as the forecast reference.
- Offline-capable attendance for intermittent connectivity.
- Parent-facing mobile portal.

---

## 9. Conclusion

Celestial Horizon Solutions HRIS demonstrates that a school ERP is not merely a database with forms attached. Its value lies in the integration itself: a single LRN threads grades, fees, attendance, medical history, and payroll adjustments into one coherent institutional record; role-based access lets fifteen distinct job functions share that record safely; and reversible, snapshot-backed workflows mean that consequential financial changes are both auditable and undoable.

The architecture — Spring Boot, JPA, MySQL, layered services, and 384 passing tests — is engineered to extend. Each module is independently maintainable, and the enumeration-driven domain model means new grade levels or sections integrate without structural change.

| Controller tests | Endpoint behaviour via MockMvc |
| Repository tests | Query correctness against H2 |
| Context test | Full Spring context loads successfully |

Representative coverage includes tuition forecast arithmetic (unchanged baseline → 0%, edited baseline → correct delta, missing/zero-headcount fallbacks), revert snapshot semantics, and the full matrix of reminder penalty accrual across monthly, quarterly, and semi-annual frequencies.

**Result: 384 tests, 0 failures, 0 errors.**

**Baseline semantics.** The percentage is measured as a *delta from the standing baseline record* — the newest `tuition_requests` row not reverted. Because the baseline is the same record the page pre-fills from, submitting it unchanged yields exactly **0%**, and only a genuine edit moves the number. This is verified by test and reported explicitly in the preview response.

**Snapshot and revert.** Before any increase is applied, the system captures a full snapshot of every tuition fee row (`tuition_fee_snapshot`). Any applied update can later be reverted from the history page, restoring the exact pre-apply amounts. Because a revert is a *rewind* rather than a single undo, it also marks the target update and every later one as no longer in effect, so the forecast baseline rewinds with the data and can never drift out of sync.
