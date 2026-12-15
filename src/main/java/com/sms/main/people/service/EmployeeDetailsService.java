package com.sms.main.people.service;

import com.sms.main.governance.entity.Roles;
import com.sms.main.governance.entity.User;
import com.sms.main.governance.repository.UserRepository;
import com.sms.main.governance.service.UserService;
import com.sms.main.people.dto.EmployeeDetailsDTO;
import com.sms.main.people.dto.EmployeeSelfUpdateDTO;
import com.sms.main.people.entity.EmployeeDetails;
import com.sms.main.people.entity.Payroll;
import com.sms.main.people.repository.EmployeeDetailsRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageImpl;

@Service
public class EmployeeDetailsService {

    // Staff roles only — students and guardians are never employees. Mirrors
    // PayrollService.PAYROLL_ELIGIBLE_ROLES so this list agrees with Payroll → Employees.
    private static final List<Roles> EMPLOYEE_ROLES = List.of(
            Roles.ADMIN,
            Roles.ACCOUNTANT,
            Roles.CASHIER,
            Roles.TEACHER,
            Roles.STAFF,
            Roles.FINANCE,
            Roles.MAINTENANCE,
            Roles.NURSE,
            Roles.REGISTRAR,
            Roles.PRINCIPAL,
            Roles.LIBRARIAN,
            Roles.SECRETARY,
            Roles.GUIDANCE
    );

    private final UserRepository userRepository;
    private final EmployeeDetailsRepository employeeDetailsRepository;

    public EmployeeDetailsService(UserRepository userRepository,
                                  EmployeeDetailsRepository employeeDetailsRepository) {
        this.userRepository = userRepository;
        this.employeeDetailsRepository = employeeDetailsRepository;
    }

    // Every non-deleted staff account, joined with its HR record (if any).
    // Optionally filtered by name / employee number / department / gov ID.
    public List<EmployeeDetailsDTO> getAllEmployees(String search) {
        List<User> staffUsers = userRepository.findStaffNotDeleted(EMPLOYEE_ROLES);
        List<EmployeeDetails> allDetails = employeeDetailsRepository.findAll();
        Map<Long, EmployeeDetails> detailsByUser = allDetails.stream()
                .collect(Collectors.toMap(EmployeeDetails::getUserId, Function.identity(), (a, b) -> a));

        // The Add Employee picker only requires isEmployee + ACTIVE, so someone
        // added from a non-staff role still belongs on the list through their
        // HR record.
        Set<Long> staffIds = staffUsers.stream().map(User::getId).collect(Collectors.toSet());
        List<Long> extraIds = allDetails.stream()
                .map(EmployeeDetails::getUserId)
                .filter(id -> !staffIds.contains(id))
                .distinct()
                .toList();

        List<User> users = new ArrayList<>(staffUsers);
        userRepository.findAllById(extraIds).stream()
                .filter(user -> !"DELETED".equalsIgnoreCase(user.getStatus()))
                .forEach(users::add);

        if (users.isEmpty()) {
            return List.of();
        }

        String query = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        return users.stream()
                .map(user -> new EmployeeDetailsDTO(user, detailsByUser.get(user.getId())))
                .filter(dto -> matches(dto, query))
                .sorted((a, b) -> nullSafe(a.getLastName()).compareToIgnoreCase(nullSafe(b.getLastName())))
                .toList();
    }
    // Returns a paginated list of employee DTOs for the HR dashboard, ADMIN/SECRETARY only.
    // Optional free-text search on name, employee number, department, job title,
    // SSS number, or email. Stable ordering by last name.
    public Page<EmployeeDetailsDTO> getEmployees(Pageable pageable, String search) {
        List<User> staffUsers = userRepository.findStaffNotDeleted(EMPLOYEE_ROLES);
        List<EmployeeDetails> allDetails = employeeDetailsRepository.findAll();
        Map<Long, EmployeeDetails> detailsByUser = allDetails.stream()
                .collect(Collectors.toMap(EmployeeDetails::getUserId, Function.identity(), (a, b) -> a));

        // The Add Employee picker only requires isEmployee + ACTIVE, so someone
        // added from a non-staff role still belongs on the list through their
        // HR record.
        Set<Long> staffIds = staffUsers.stream().map(User::getId).collect(Collectors.toSet());
        List<Long> extraIds = allDetails.stream()
                .map(EmployeeDetails::getUserId)
                .filter(id -> !staffIds.contains(id))
                .distinct()
                .toList();

        List<User> users = new ArrayList<>(staffUsers);
        userRepository.findAllById(extraIds).stream()
                .filter(user -> !"DELETED".equalsIgnoreCase(user.getStatus()))
                .forEach(users::add);

        if (users.isEmpty()) {
            return Page.empty(pageable);
        }

        String query = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        List<EmployeeDetailsDTO> dtos = users.stream()
                .map(user -> new EmployeeDetailsDTO(user, detailsByUser.get(user.getId())))
                .filter(dto -> matches(dto, query))
                .sorted((a, b) -> nullSafe(a.getLastName()).compareToIgnoreCase(nullSafe(b.getLastName())))
                .toList();

        int start = (int) Math.min(pageable.getOffset(), dtos.size());
        int end = Math.min((start + pageable.getPageSize()), dtos.size());
        List<EmployeeDetailsDTO> content = dtos.subList(start, end);
        return new PageImpl<>(content, pageable, dtos.size());
    }

    public Optional<EmployeeDetailsDTO> getEmployee(Long userId) {
        return userRepository.findById(userId)
                .filter(user -> !"DELETED".equalsIgnoreCase(user.getStatus()))
                .map(user -> new EmployeeDetailsDTO(
                        user,
                        employeeDetailsRepository.findByUserId(userId).orElse(null)));
    }

    // Creates or updates the HR record for the given user. Core identity fields
    // on the users table are deliberately not touched here — the page saves
    // those through the existing PUT /api/users/{id}.
    @Transactional
    public Optional<EmployeeDetailsDTO> upsertDetails(Long userId, EmployeeDetails incoming) {
        return userRepository.findById(userId)
                .filter(user -> !"DELETED".equalsIgnoreCase(user.getStatus()))
                .map(user -> {
                    EmployeeDetails details = employeeDetailsRepository.findByUserId(userId)
                            .orElseGet(() -> {
                                EmployeeDetails created = new EmployeeDetails();
                                created.setUserId(userId);
                                created.setCreatedDate(LocalDateTime.now());
                                return created;
                            });

                    details.setSssNumber(trimToNull(incoming.getSssNumber()));
                    details.setTinNumber(trimToNull(incoming.getTinNumber()));
                    details.setPhilhealthNumber(trimToNull(incoming.getPhilhealthNumber()));
                    details.setPagibigMidNumber(trimToNull(incoming.getPagibigMidNumber()));
                    details.setGsisNumber(trimToNull(incoming.getGsisNumber()));
                    details.setEmploymentStatus(trimToNull(incoming.getEmploymentStatus()));
                    details.setDateHired(trimToNull(incoming.getDateHired()));
                    details.setJobTitle(trimToNull(incoming.getJobTitle()));
                    details.setDepartment(trimToNull(incoming.getDepartment()));
                    details.setEmploymentType(trimToNull(incoming.getEmploymentType()));
                    details.setWorkSchedule(trimToNull(incoming.getWorkSchedule()));
                    details.setSalaryGrade(trimToNull(incoming.getSalaryGrade()));
                    details.setPayrollFrequency(trimToNull(incoming.getPayrollFrequency()));
                    details.setAllowanceDetails(trimToNull(incoming.getAllowanceDetails()));
                    details.setDateOfBirth(trimToNull(incoming.getDateOfBirth()));
                    details.setCivilStatus(trimToNull(incoming.getCivilStatus()));
                    details.setNationality(trimToNull(incoming.getNationality()));
                    details.setEmergencyContactName(trimToNull(incoming.getEmergencyContactName()));
                    details.setEmergencyContactNumber(trimToNull(incoming.getEmergencyContactNumber()));
                    details.setDependents(trimToNull(incoming.getDependents()));
                    details.setEducationalBackground(trimToNull(incoming.getEducationalBackground()));
                    details.setLicensesCertifications(trimToNull(incoming.getLicensesCertifications()));
                    details.setPerformanceEvaluations(trimToNull(incoming.getPerformanceEvaluations()));
                    details.setLeaveCredits(trimToNull(incoming.getLeaveCredits()));
                    details.setTrainingRecords(trimToNull(incoming.getTrainingRecords()));
                    details.setDisciplinaryRecords(trimToNull(incoming.getDisciplinaryRecords()));
                    details.setSeparationDate(trimToNull(incoming.getSeparationDate()));
                    details.setBiometricId(trimToNull(incoming.getBiometricId()));
                    details.setUpdatedDate(LocalDateTime.now());

                    EmployeeDetails saved = employeeDetailsRepository.save(details);
                    return new EmployeeDetailsDTO(user, saved);
                });
    }

    // Candidates for the Add Employee picker: users flagged as employees with
    // an ACTIVE account that don't have an HR record yet.
    public List<EmployeeDetailsDTO> getAddableEmployees() {
        Set<Long> alreadyAdded = employeeDetailsRepository.findAll().stream()
                .map(EmployeeDetails::getUserId)
                .collect(Collectors.toSet());
        return userRepository.findActiveFlaggedEmployees().stream()
                .filter(user -> !alreadyAdded.contains(user.getId()))
                .map(user -> new EmployeeDetailsDTO(user, null))
                .sorted((a, b) -> nullSafe(a.getLastName()).compareToIgnoreCase(nullSafe(b.getLastName())))
                .toList();
    }

    // Creates a blank HR record for each selected active employee account. The
    // users table holds no columns that map onto employee_details, so records
    // start blank; the page shows the users data (name, employee number, email,
    // etc.) through the merged DTO. Users that no longer qualify (inactive,
    // deleted, unflagged) or that already have a record are skipped.
    @Transactional
    public List<EmployeeDetailsDTO> addEmployees(List<Long> userIds) {
        List<EmployeeDetailsDTO> added = new ArrayList<>();
        if (userIds == null) {
            return added;
        }
        for (Long userId : userIds.stream().distinct().toList()) {
            Optional<User> found = userRepository.findById(userId)
                    .filter(user -> !"DELETED".equalsIgnoreCase(user.getStatus()));
            if (found.isEmpty()) {
                continue;
            }
            User user = found.get();
            if (!Boolean.TRUE.equals(user.getIsEmployee()) || !"ACTIVE".equalsIgnoreCase(user.getStatus())) {
                continue;
            }
            if (employeeDetailsRepository.findByUserId(userId).isPresent()) {
                continue;
            }
            EmployeeDetails created = new EmployeeDetails();
            created.setUserId(userId);
            created.setCreatedDate(LocalDateTime.now());
            added.add(new EmployeeDetailsDTO(user, employeeDetailsRepository.save(created)));
        }
        return added;
    }

    // About Me "Edit My Details": writes only the self-editable subset for the
    // signed-in user's own account. users-owned columns are persisted through
    // the users repository with explicit field copies (never through
    // UserService, whose verified-flag quirk needs the full user payload).
    //
    // Enforced rules:
    // - identity comes from the session, not the body: employees can only
    //   ever touch their own record;
    // - only whitelisted fields are copied — employment status, dates, job
    //   title, department, salary, evaluations, leave, disciplinary, role,
    //   email, employee number, biometric ID can only be changed by an ADMIN
    //   in Employees List, even if the employee sends them.
    @Transactional
    public EmployeeDetailsDTO updateOwnDetails(Long userId, EmployeeSelfUpdateDTO incoming) {
        if (userId == null || incoming == null) {
            return null;
        }
        User user = userRepository.findById(userId)
                .filter(candidate -> !"DELETED".equalsIgnoreCase(candidate.getStatus()))
                .filter(candidate -> "ACTIVE".equalsIgnoreCase(candidate.getStatus()))
                .filter(candidate -> Boolean.TRUE.equals(candidate.getIsEmployee()))
                .orElse(null);
        if (user == null) {
            return null;
        }

        copyOwnUserField(incoming.getFirstName(), user::setFirstName);
        copyOwnUserField(incoming.getMiddleName(), user::setMiddleName);
        copyOwnUserField(incoming.getLastName(), user::setLastName);
        copyOwnUserField(incoming.getGender(), user::setGender);
        copyOwnUserField(incoming.getPhone(), user::setPhone);
        copyOwnUserField(incoming.getAddress(), user::setAddress);
        copyOwnUserField(incoming.getAccountNumber(), user::setAccountNumber);
        user.setUpdatedDate(LocalDateTime.now());
        user = userRepository.save(user);

        EmployeeDetails details = employeeDetailsRepository.findByUserId(userId)
                .orElseGet(() -> {
                    EmployeeDetails created = new EmployeeDetails();
                    created.setUserId(userId);
                    created.setCreatedDate(LocalDateTime.now());
                    return created;
                });

        details.setSssNumber(trimToNull(incoming.getSssNumber()));
        details.setTinNumber(trimToNull(incoming.getTinNumber()));
        details.setPhilhealthNumber(trimToNull(incoming.getPhilhealthNumber()));
        details.setPagibigMidNumber(trimToNull(incoming.getPagibigMidNumber()));
        details.setGsisNumber(trimToNull(incoming.getGsisNumber()));
        details.setDateOfBirth(trimToNull(incoming.getDateOfBirth()));
        details.setCivilStatus(trimToNull(incoming.getCivilStatus()));
        details.setNationality(trimToNull(incoming.getNationality()));
        details.setEmergencyContactName(trimToNull(incoming.getEmergencyContactName()));
        details.setEmergencyContactNumber(trimToNull(incoming.getEmergencyContactNumber()));
        details.setDependents(trimToNull(incoming.getDependents()));
        details.setAllowanceDetails(trimToNull(incoming.getAllowanceDetails()));
        details.setEducationalBackground(trimToNull(incoming.getEducationalBackground()));
        details.setLicensesCertifications(trimToNull(incoming.getLicensesCertifications()));
        details.setTrainingRecords(trimToNull(incoming.getTrainingRecords()));
        details.setUpdatedDate(LocalDateTime.now());

        return new EmployeeDetailsDTO(user, employeeDetailsRepository.save(details));
    }

    private boolean matches(EmployeeDetailsDTO dto, String query) {
        if (query.isEmpty()) return true;
        return contains(dto.getFullName(), query)
                || contains(dto.getEmployeeNumber(), query)
                || contains(dto.getDepartment(), query)
                || contains(dto.getJobTitle(), query)
                || contains(dto.getSssNumber(), query)
                || contains(dto.getEmail(), query);
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }

    private static String nullSafe(String value) {
        return value == null ? "" : value;
    }

    // Copies a self-editable users column: missing values leave the stored
    // value untouched, blank values clear it. Anything not whitelisted by the
    // caller (verified, status, role, email, employee number...) is never
    // reachable through this helper.
    private static void copyOwnUserField(String value, Consumer<String> setter) {
        if (value == null) {
            return;
        }
        String trimmed = value.trim();
        setter.accept(trimmed.isEmpty() ? null : trimmed);
    }

    private static String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

