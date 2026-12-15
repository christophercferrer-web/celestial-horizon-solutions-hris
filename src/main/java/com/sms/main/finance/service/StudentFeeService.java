package com.sms.main.finance.service;

import com.sms.main.finance.dto.StudentFeeDTO;
import com.sms.main.finance.entity.PaymentOrder;
import com.sms.main.finance.entity.StudentFee;
import com.sms.main.finance.entity.TuitionFee;
import com.sms.main.finance.repository.StudentFeeRepository;
import com.sms.main.finance.repository.TuitionFeeRepository;
import com.sms.main.governance.entity.User;
import com.sms.main.governance.repository.UserRepository;
import com.sms.main.shared.service.EmailService;
import com.sms.main.shared.util.Constants;
import com.sms.main.students.entity.EnrollmentStatus;
import com.sms.main.students.entity.Student;
import com.sms.main.students.repository.StudentRepository;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentFeeService {

    // School year used when a statement carries neither a usable payment year nor a
    // usable date to derive one from. Matches the entity default and the column default
    // so an untaggable row still files under the current academic year.
    private static final String DEFAULT_SCHOOL_YEAR = "2026-2027";

    private static final List<Month> MONTHLY_PAYMENT_CYCLE = List.of(
        Month.AUGUST,
        Month.SEPTEMBER,
        Month.OCTOBER,
        Month.NOVEMBER,
        Month.DECEMBER,
        Month.JANUARY,
        Month.FEBRUARY,
        Month.MARCH,
        Month.APRIL,
        Month.MAY,
        Month.JUNE,
        Month.JULY
    );

    // Quarterly cycle runs from September (2nd Qtr) through March of the next year.
    private static final List<Month> QUARTERLY_PAYMENT_CYCLE = List.of(
        Month.SEPTEMBER,
        Month.OCTOBER,
        Month.NOVEMBER,
        Month.DECEMBER,
        Month.JANUARY,
        Month.FEBRUARY,
        Month.MARCH
    );

    // Quarterly due months: 2nd Qtr (Sep), 3rd Qtr (Dec), 4th Qtr (Feb).
    private static final List<Month> QUARTERLY_DUE_MONTHS = List.of(
        Month.SEPTEMBER,
        Month.DECEMBER,
        Month.FEBRUARY
    );

    // Penalty charged per unpaid month, scaled by the payment frequency. The
    // amount accumulates for every month the account stays unpaid after the
    // installment it covers first fell due.
    private static final double MONTHLY_PENALTY_PER_MONTH = 20.0;
    private static final double QUARTERLY_PENALTY_PER_MONTH = 30.0;
    private static final double SEMI_ANNUAL_PENALTY_PER_MONTH = 60.0;

    // The 2nd Semestral falls due in November; its penalty accrues monthly from
    // there through the rest of the September-March window.
    private static final Month SEMI_ANNUAL_DUE_MONTH = Month.NOVEMBER;

    // A SECOND payment order settles the 2nd Semestral; later orders pass through
    // SECOND as well. A positive ledger balance is the exception handled below.
    private static final PaymentOrder SEMI_ANNUAL_SETTLED_ORDER = PaymentOrder.SECOND;

    private final StudentFeeRepository feeRepository;
    
    private final StudentRepository studentRepository;

    private final TuitionFeeRepository tuitionFeeRepository;

    private final UserRepository userRepository;
    
    private final EmailService emailService;
    
    private final Constants constants;

    @Value("${mail.enabled:true}")
    private boolean enableEmail;

    StudentFeeService(
        StudentFeeRepository feeRepository, 
        StudentRepository studentRepository, 
        TuitionFeeRepository tuitionFeeRepository, 
        UserRepository userRepository, 
        EmailService emailService,
        Constants constants
    ) {
        this.feeRepository = feeRepository;
        this.studentRepository = studentRepository;
        this.tuitionFeeRepository = tuitionFeeRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.constants = constants;
    }

    public StudentFee saveFee(
        StudentFee fee, 
        String userKey, 
        String customerName, 
        String contact, 
        String customerEmail, 
        String customerGender
    ) { 
        fee.setCustomerContact(contact);
        
        if (fee.getFeeType().equalsIgnoreCase("Tuition Fee")) {
            TuitionFee tuition = resolveTuitionFee(fee);

            fee.setInstallmentAmount(tuition.getInstallmentAmount());
            
            
            if (fee.getPayableAmount() == null || fee.getPayableAmount() == 0) {
                fee.setPayableAmount(tuition.getPayableAmount());
                fee.setParticulars("Payment for Tuition Fee|1|" + tuition.getPayableAmount());
            } else {
                fee.setPayableAmount(fee.getPayableAmount());
                fee.setParticulars("Payment for Tuition Fee|1|" + fee.getPayableAmount());
            }

            if (fee.getDiscountAmount() != null && fee.getDiscountAmount() > 0) {
                fee.setTotalAmount(tuition.getTotalAmount() - fee.getDiscountAmount());
            } else {
                fee.setTotalAmount(tuition.getTotalAmount());
            }
        } else {
            fee.setTotalAmount(fee.getPayableAmount());
        }
        
        fee.setSoaNumber(generateSoaNumber());
        fee.setInvoiceNumber("");

        if (fee.getDate() == null) {
            fee.setDate(LocalDate.now());
        }

        Student student = (fee.getLrn() == null || fee.getLrn().isEmpty())
                ? studentRepository.findByStudentNumber(
                        fee.getStudentNumber())
                    .orElseThrow(() -> new RuntimeException("Student not found"))
                : studentRepository.findByLrn(fee.getLrn())
                    .orElseThrow(() -> new RuntimeException("Student not found"));

        User user = userRepository.findByUserKey(student.getUserKey())
                .orElseThrow(() -> new RuntimeException("User not found"));

        
        fee.setUserKey(student.getUserKey());
        fee.setLrn(student.getLrn());
        fee.setStudentNumber(student.getStudentNumber());
        fee.setSection(student.getSection());
        fee.setCustomerName(student.getFirstName() + " " + student.getLastName());
        fee.setCustomerGender(student.getGender());
        fee.setCashierName("Lorna Aguilar");

        // Stamp the school year from the authoritative signals rather than trusting
        // anything the client sent. Done before the save so the persisted row is
        // already tagged.
        fee.setSchoolYear(resolveSchoolYear(fee));

        // ✅ update status
        if (student.getStatus() == EnrollmentStatus.CREATED) {
            student.setStatus(EnrollmentStatus.PENDING);
        }

        studentRepository.save(student);
        
        StudentFee savedFee = feeRepository.save(fee);
        
        // Send billing email
        String subject = "Billing Statement Created - " + savedFee.getSoaNumber();
        String body = "Dear " + student.getLastName() + ", " + student.getFirstName() + ",\n\n"
                + "A new billing statement has been generated.\n\n"
                + "SOA Number: " + savedFee.getSoaNumber() + "\n"
                + "Fee Type: " + savedFee.getFeeType() + "\n"
                + "Student Name: " + student.getFirstName() + " " + student.getLastName() + "\n"
                + "Level: " + savedFee.getLevel() + "\n"
                + "Date of Payment: " + savedFee.getDate() + "\n"
                + "Frequency: " + savedFee.getFrequency() + "\n"
                + "Payment Method: " + savedFee.getPaymentMethod() + "\n"
                + "Payable Amount: " + savedFee.getPayableAmount() + "\n\n"
                + "Please review your billing statement in the portal.";

        
        if (enableEmail) {
            emailService.sendEmail(user.getEmail(), constants.getOfficialEmail(), subject, body);
        }

        return savedFee;
    }

    public StudentFee saveCustomFee(
        StudentFee fee, 
        String userKey, 
        String customerName, 
        String contact, 
        String customerEmail, 
        String customerGender
    ) { 
        fee.setCustomerContact(contact);
        
        if (fee.getFeeType().equalsIgnoreCase("Tuition Fee")) {
            TuitionFee tuition = resolveTuitionFee(fee);

            fee.setInstallmentAmount(tuition.getInstallmentAmount());
            
            
            if (fee.getPayableAmount() == null || fee.getPayableAmount() == 0) {
                fee.setPayableAmount(tuition.getPayableAmount());
                fee.setParticulars("Payment for Tuition Fee|1|" + tuition.getPayableAmount());
            } else {
                fee.setPayableAmount(fee.getPayableAmount());
                fee.setParticulars("Payment for Tuition Fee|1|" + fee.getPayableAmount());
            }

            if (fee.getDiscountAmount() != null && fee.getDiscountAmount() > 0) {
                fee.setTotalAmount(tuition.getTotalAmount() - fee.getDiscountAmount());
            } else {
                fee.setTotalAmount(tuition.getTotalAmount());
            }
        } else {
            fee.setTotalAmount(fee.getPayableAmount());
        }
        
        fee.setSoaNumber(generateSoaNumber());
        fee.setInvoiceNumber("");

        if (fee.getDate() == null) {
            fee.setDate(LocalDate.now());
        }
        
        fee.setUserKey(userKey);
        fee.setLrn("100000000001");
        fee.setStudentNumber("111111");
        fee.setCustomerName(customerName);
        fee.setCustomerGender(customerGender);
        fee.setCashierName("Lorna Aguilar");

        // ✅ update status
        // if (student.getStatus() == EnrollmentStatus.CREATED) {
        //     student.setStatus(EnrollmentStatus.PENDING);
        // }

        // studentRepository.save(student);
        
        StudentFee savedFee = feeRepository.save(fee);

        return savedFee;
    }

    private TuitionFee resolveTuitionFee(StudentFee fee) {
        Optional<TuitionFee> tuition = tuitionFeeRepository
            .findByLevelAndFrequency(fee.getLevel(), fee.getFrequency());

        if (tuition.isEmpty() && "Cash-Basis".equalsIgnoreCase(fee.getFrequency())) {
            tuition = tuitionFeeRepository.findByLevelAndFrequency(fee.getLevel(), "Annually");
        }

        return tuition.orElseThrow(() -> new RuntimeException("No tuition fee found"));
    }

    private String generateSoaNumber() {
        String soaNumber;

        do {
            String datePart = LocalDate.now()
                    .format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            int randomPart = 100000 + new Random().nextInt(900000);
            soaNumber = "SOA-" + datePart + "-" + randomPart;

        } while (feeRepository.existsBySoaNumber(soaNumber));

        return soaNumber;
    }
    
    public Optional<StudentFeeDTO> getFeeBySOA(String soa) {
        return feeRepository.findBySoaNumber(soa)
            .map(fee -> {
                StudentFeeDTO dto = new StudentFeeDTO(fee);
                if (dto.section == null || dto.section.isBlank()) {
                    Optional<Student> student = fee.getLrn() != null && !fee.getLrn().isBlank()
                            ? studentRepository.findByLrn(fee.getLrn())
                            : studentRepository.findByStudentNumber(fee.getStudentNumber());
                    student.ifPresent(existingStudent -> dto.section = existingStudent.getSection());
                }
                return dto;
            });
    }
    
    public List<StudentFee> getAllStudentFees() {
        return feeRepository.findAll();
    }
    
    public Page<StudentFeeDTO> getAllStudentFees(Pageable pageable) {
        return feeRepository.findAllByOrderByIdDesc(pageable)
                            .map(StudentFeeDTO::new);
    }

    public Page<StudentFeeDTO> getFeesByStudentNumber(String studentNumber, Pageable pageable) {
        return feeRepository.findByStudentNumberContainingIgnoreCaseOrderByIdDesc(studentNumber, pageable)
                            .map(StudentFeeDTO::new);
    }

    public Page<StudentFeeDTO> getFeesByStudentName(String studentName, Pageable pageable) {
        return feeRepository.findByStudentNameContainingIgnoreCaseOrderByIdDesc(studentName, pageable)
                            .map(StudentFeeDTO::new);
    }

    public Page<StudentFeeDTO> getFeesByFilters(
            String userKey,
            String studentNumber,
            String studentName,
            String feeType,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable) {
        return getFeesByFilters(userKey, studentNumber, studentName, feeType,
                startDate, endDate, null, pageable);
    }

    /**
     * Filters fees, optionally scoping them to a school year.
     *
     * <p>{@code schoolYearStartYear} is the school's <em>starting</em> year, matching
     * how {@code payment_year} is stored ("2026" means SY 2026-2027), not the display
     * label "2026-2027". A null value leaves the query on date bounds alone, which is
     * what every caller that is not school-year aware gets.
     */
    public Page<StudentFeeDTO> getFeesByFilters(
            String userKey,
            String studentNumber,
            String studentName,
            String feeType,
            LocalDate startDate,
            LocalDate endDate,
            String schoolYearStartYear,
            Pageable pageable) {
        return getFeesByFilters(userKey, studentNumber, studentName, feeType,
                startDate, endDate, schoolYearStartYear, null, pageable);
    }

    /**
     * Filters fees, optionally scoping them to a school year.
     *
     * <p>{@code schoolYearStartYear} is the school's <em>starting</em> year, matching
     * how {@code payment_year} is stored ("2026" means SY 2026-2027), and is used as a
     * legacy fallback for rows whose payment_year predates that column.
     *
     * <p>{@code schoolYear} is the full label, e.g. "2026-2027", matching
     * {@code school_year}. It is the primary filter because that column is stamped on
     * every row. A null value for either leaves that predicate switched off, which is
     * what every caller that is not school-year aware gets.
     */
    public Page<StudentFeeDTO> getFeesByFilters(
            String userKey,
            String studentNumber,
            String studentName,
            String feeType,
            LocalDate startDate,
            LocalDate endDate,
            String schoolYearStartYear,
            String schoolYear,
            Pageable pageable) {
        return feeRepository.findByFilters(
                        userKey,
                        normalizeFilter(studentNumber),
                        normalizeFilter(studentName),
                        normalizeFilter(feeType),
                        startDate,
                        endDate,
                        normalizeFilter(schoolYearStartYear),
                        normalizeFilter(schoolYear),
                        pageable)
                .map(StudentFeeDTO::new);
    }

    private String normalizeFilter(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public Page<StudentFeeDTO> getFeesByDate(LocalDate date, Pageable pageable) {
        return feeRepository.findByDate(date, pageable)
                            .map(StudentFeeDTO::new);
    }

    public Page<StudentFeeDTO> getFeesByDate(LocalDate date, String feeType, Pageable pageable) {
        return feeRepository.findByDateAndFeeType(date, feeType, pageable)
                            .map(StudentFeeDTO::new);
    }

    public Page<StudentFeeDTO> getFeesByUserKey(String userKey, Pageable pageable) {
        return feeRepository.findByUserKey(userKey, pageable)
                                   .map(StudentFeeDTO::new);
    }

    @Transactional
    public Optional<StudentFeeDTO> updateInvoiceNumberBySoaNumber(
            String soaNumber,
            String invoiceNumber,
            LocalDate invoiceDate,
            String level,
            String section) {
        return feeRepository.findBySoaNumber(soaNumber).map(fee -> {
            fee.setInvoiceNumber(invoiceNumber);
            fee.setDate(invoiceDate);
            fee.setLevel(level);
            fee.setSection(section);

            Optional<Student> student = fee.getLrn() != null && !fee.getLrn().isBlank()
                    ? studentRepository.findByLrn(fee.getLrn())
                    : studentRepository.findByStudentNumber(fee.getStudentNumber());
            student.ifPresent(existingStudent -> {
                existingStudent.setLevel(level);
                existingStudent.setSection(section);
                studentRepository.save(existingStudent);
            });

            return new StudentFeeDTO(feeRepository.save(fee));
        });
    }

    public List<StudentFee> getAllTuitionFees() {
        return feeRepository.findByFeeType("Tuition Fee");
    }

    public double computeAmountDue(StudentFee fee) {
        if ("Tuition Fee".equalsIgnoreCase(fee.getFeeType())) {
            if ("Monthly".equalsIgnoreCase(fee.getFrequency()) ||
                "Quarterly".equalsIgnoreCase(fee.getFrequency()) ||
                "Semi-Annually".equalsIgnoreCase(fee.getFrequency())) {
                return fee.getInstallmentAmount();
            }
        }
        return fee.getPayableAmount();
    }

    public String computeCoverage(StudentFee fee) {
        if ("Tuition Fee".equalsIgnoreCase(fee.getFeeType())) {
            if ("Monthly".equalsIgnoreCase(fee.getFrequency()) ||
                "Quarterly".equalsIgnoreCase(fee.getFrequency()) ||
                "Semi-Annually".equalsIgnoreCase(fee.getFrequency())) {
                return fee.getFrequency() + " Tuition Fee";
            }
        }
        return fee.getFeeType();
    }

    public List<StudentFee> getMonthlyFilteredFees(String paymentMonth, List<StudentFee> fees) {
        if (paymentMonth == null || paymentMonth.isBlank()) {
            return fees;
        }

        Month targetMonth = latestMonthlyCycleMonth(paymentMonth);
        if (targetMonth == null) {
            return fees;
        }

        int targetMonthIndex = MONTHLY_PAYMENT_CYCLE.indexOf(targetMonth);
        LocalDate cycleStart = currentMonthlyCycleStart();

        return fees.stream()
            .filter(fee -> reminderStudentKey(fee) != null)
            .collect(Collectors.groupingBy(this::reminderStudentKey))
            .values().stream()
            .map(feesForStudent -> {
                StudentFee reminder = feesForStudent.stream()
                    .max(Comparator.comparing(StudentFee::getDate, Comparator.nullsFirst(Comparator.naturalOrder())))
                    .orElse(null);
                if (reminder == null) {
                    return null;
                }
                applyReminderFullName(reminder);

                // The latest invoice identifies the most recent payment. Its stored
                // payment month determines which monthly installment was settled;
                // the date only supplies the cycle year for legacy records or records
                // whose payment month is missing.
                StudentFee lastPayment = feesForStudent.stream()
                    .filter(this::hasInvoiceNumber)
                    .max(Comparator.comparing(
                        StudentFee::getDate,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                    .orElse(null);
                int lastPaidMonthIndex = monthlyPaidMonthIndex(lastPayment, cycleStart, targetMonth);

                // A stored payment month on or after the selected month means that
                // month's reminder is already settled.
                if (lastPaidMonthIndex >= targetMonthIndex && lastPaidMonthIndex >= 0) {
                    return null;
                }

                int installmentsDue = Math.max(1, targetMonthIndex - lastPaidMonthIndex);
                double installmentAmount = reminder.getInstallmentAmount() != null
                    ? reminder.getInstallmentAmount()
                    : 0.0;
                reminder.setInstallmentAmount(installmentAmount * installmentsDue);
                // PHP 20 penalty for every unpaid month - accumulates the longer
                // the account stays unpaid (e.g. Dec unpaid since Sep = 40).
                reminder.setPenaltyAmount(
                        Math.max(0, installmentsDue - 1) * MONTHLY_PENALTY_PER_MONTH);
                return reminder;
            })
            .filter(Objects::nonNull)
            .sorted(Comparator
                .comparing(StudentFee::getLevel, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                .thenComparing(this::reminderStudentName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                .thenComparing(StudentFee::getInstallmentAmount, Comparator.nullsLast(Comparator.naturalOrder())))
            .toList();
    }

    private LocalDate currentMonthlyCycleStart() {
        LocalDate today = LocalDate.now();
        int startYear = today.getMonthValue() >= Month.AUGUST.getValue()
            ? today.getYear()
            : today.getYear() - 1;
        return LocalDate.of(startYear, Month.AUGUST, 1);
    }

    private boolean hasInvoiceNumber(StudentFee fee) {
        return fee.getInvoiceNumber() != null && !fee.getInvoiceNumber().isBlank();
    }

    private String reminderStudentKey(StudentFee fee) {
        if (fee.getStudentNumber() != null && !fee.getStudentNumber().isBlank()) {
            return fee.getStudentNumber();
        }
        if (fee.getLrn() != null && !fee.getLrn().isBlank()) {
            return fee.getLrn();
        }
        return reminderStudentName(fee);
    }

    private String reminderStudentName(StudentFee fee) {
        if (fee.getStudentName() != null && !fee.getStudentName().isBlank()) {
            return fee.getStudentName();
        }
        return fee.getCustomerName();
    }

    // Reminders print the student's full name (without the middle name), but the
    // name snapshot copied onto the payment record can be short or partial
    // (e.g. "Ali Smi"). Prefer the authoritative first/last name from the
    // students table when the student can be resolved; otherwise keep the snapshot.
    private void applyReminderFullName(StudentFee reminder) {
        Student student = resolveReminderStudent(reminder);
        if (student == null) {
            return;
        }
        String fullName = buildFullName(student);
        if (fullName != null && !fullName.isBlank()) {
            reminder.setStudentName(fullName);
        }
    }

    private Student resolveReminderStudent(StudentFee fee) {
        if (fee.getLrn() != null && !fee.getLrn().isBlank()) {
            Optional<Student> byLrn = studentRepository.findByLrn(fee.getLrn());
            if (byLrn.isPresent()) {
                return byLrn.get();
            }
        }
        if (fee.getStudentNumber() != null && !fee.getStudentNumber().isBlank()) {
            return studentRepository.findByStudentNumber(fee.getStudentNumber()).orElse(null);
        }
        return null;
    }

    private String buildFullName(Student student) {
        // Middle name is intentionally excluded from the printed reminder name.
        String first = student.getFirstName() != null ? student.getFirstName().trim() : "";
        String last = student.getLastName() != null ? student.getLastName().trim() : "";
        if (last.isEmpty() && first.isEmpty()) {
            return "";
        }
        return last + ", " + first;
    }

    private int getFeeMonthValue(StudentFee fee) {
        if (fee.getPaymentMonth() != null && !fee.getPaymentMonth().isBlank()) {
            // A statement can list several months; the latest one in the cycle is
            // what the account has actually reached.
            Month month = latestMonthlyCycleMonth(fee.getPaymentMonth());
            if (month != null) {
                return month.getValue();
            }
        }
        return fee.getDate() != null ? fee.getDate().getMonthValue() : -1;
    }

    private int monthlyPaidMonthIndex(StudentFee payment, LocalDate cycleStart, Month targetMonth) {
        if (payment == null) {
            return -1;
        }

        // The stored payment month is authoritative for WHICH installment was
        // settled. The record's date only supplies the year, so a statement issued
        // before the cycle start (e.g. billed in July for October) is still read as
        // an October payment instead of being discarded as a prior-cycle payment.
        // A statement may list several months ("Oct,Nov"); the latest one in the
        // cycle is used, since reaching November also settles October.
        Month paidMonth = payment.getPaymentMonth() != null && !payment.getPaymentMonth().isBlank()
                ? latestMonthlyCycleMonth(payment.getPaymentMonth())
                : payment.getDate() != null
                    ? payment.getDate().getMonth()
                    : null;
        if (paidMonth == null) {
            return -1;
        }

        int paidMonthIndex = MONTHLY_PAYMENT_CYCLE.indexOf(paidMonth);
        if (paidMonthIndex < 0) {
            return -1;
        }

        // Anchor the payment month to the year the payment was made for, then decide
        // whether that falls inside the current August-July cycle. Payments outside
        // it belong to the previous cycle and must not settle this one's reminders.
        //
        // The stored payment year is authoritative when present: a March payment
        // recorded for 2027 is a later, already-settled installment even when the
        // statement itself was issued earlier. Records written before payment years
        // were captured fall back to the year of their own date.
        int paidYear = paymentYearOrDateYear(payment);
        boolean hasValidPaymentYear = false;
        if (payment.getPaymentYear() != null && !payment.getPaymentYear().isBlank()) {
            try {
                Integer.parseInt(payment.getPaymentYear().trim());
                hasValidPaymentYear = true;
            } catch (NumberFormatException ignored) {
                // Legacy invalid values use the statement date below.
            }
        }

        // Legacy records without a usable payment year may be dated in Aug-Dec
        // while naming a Jan-Mar installment. In that case the installment belongs
        // to the following calendar year. Keep earlier Jan-Mar records in their
        // actual year so they do not settle the current school cycle.
        if (!hasValidPaymentYear
                && payment.getDate() != null
                && payment.getDate().getYear() == cycleStart.getYear()
                && payment.getDate().getMonthValue() >= Month.AUGUST.getValue()
                && (paidMonth == Month.JANUARY || paidMonth == Month.FEBRUARY || paidMonth == Month.MARCH)) {
            paidYear = cycleStart.getYear() + 1;
        }
        LocalDate settledOn = paidYear > 0
                ? LocalDate.of(paidYear, paidMonth, 1)
                : null;
        if (settledOn != null && settledOn.isBefore(cycleStart)) {
            return -1;
        }

        return paidMonthIndex;
    }

    // The school year the payment settles, preferring the explicit payment year and
    // falling back to the statement's own year for legacy rows. Returns -1 when
    // neither is available, which leaves the payment unattributed.
    private int paymentYearOrDateYear(StudentFee payment) {
        if (payment.getPaymentYear() != null && !payment.getPaymentYear().isBlank()) {
            try {
                return Integer.parseInt(payment.getPaymentYear().trim());
            } catch (NumberFormatException e) {
                // Unparseable year falls through to the date below.
            }
        }
        return payment.getDate() != null ? payment.getDate().getYear() : -1;
    }

    /**
     * Resolves the month a monthly reminder should be validated against.
     *
     * <p>The filter may be given more than one month, either as a comma-delimited
     * value such as {@code "Jun,Jul,Aug"} or with surrounding whitespace, so the
     * value is split first and each token parsed separately. The latest month in
     * the August-July payment cycle wins, because the reminder only has to decide
     * whether the account has reached that installment: a student who has already
     * paid up to July has settled the earlier months in the same selection too.
     *
     * <p>"Latest" follows the cycle order (Aug, Sep, ... Jul) rather than the
     * calendar, so within one school year June and July sit after August.
     *
     * @return the latest cycle month, or {@code null} when no token is a real month
     */
    private Month latestMonthlyCycleMonth(String paymentMonth) {
        Month latest = null;
        int latestIndex = -1;

        for (String token : paymentMonth.split(",")) {
            Month candidate = parseMonth(token);
            if (candidate == null) {
                continue;
            }

            int index = MONTHLY_PAYMENT_CYCLE.indexOf(candidate);
            if (index > latestIndex) {
                latestIndex = index;
                latest = candidate;
            }
        }

        return latest;
    }

    private Month parseMonth(String monthStr) {
        // A blank value is not a month. Guarding here matters because the
        // startsWith() fallback below matches an empty string against the first
        // month, which would silently read "" as January.
        if (monthStr == null || monthStr.isBlank()) {
            return null;
        }

        String value = monthStr.trim();
        try {
            return Month.valueOf(value.toUpperCase(Locale.ENGLISH));
        } catch (IllegalArgumentException e) {
            for (Month m : Month.values()) {
                if (m.name().toLowerCase(Locale.ENGLISH).startsWith(value.toLowerCase(Locale.ENGLISH))) {
                    return m;
                }
            }
        }

        // Numeric form, e.g. "8" for August. Anything else is not a month, so
        // return null and let the caller fall back to its unfiltered behaviour
        // rather than letting a parse error escape as a server error.
        try {
            return Month.of(Integer.parseInt(value));
        } catch (NumberFormatException | DateTimeException e) {
            return null;
        }
    }

    public List<StudentFee> getQuarterlyFilteredFees(String paymentMonth, List<StudentFee> fees) {
        if (paymentMonth == null || paymentMonth.isBlank()) {
            return fees;
        }

        Month targetMonth = parseMonth(paymentMonth);
        if (targetMonth == null) {
            return fees;
        }

        // Quarterly reminders are enabled starting September onwards only
        // (August and the summer months produce no quarterly reminders).
        int targetIndex = QUARTERLY_PAYMENT_CYCLE.indexOf(targetMonth);
        if (targetIndex < 0) {
            return Collections.emptyList();
        }

        int cycleStartYear = LocalDate.now().getMonthValue() >= Month.SEPTEMBER.getValue()
            ? LocalDate.now().getYear()
            : LocalDate.now().getYear() - 1;

        // 2nd quarter window: Sep 2026, Oct 2026, Nov 2026.
        boolean secondQuarterWindow = targetMonth == Month.SEPTEMBER
            || targetMonth == Month.OCTOBER
            || targetMonth == Month.NOVEMBER;

        // 3rd quarter window: Dec 2026, Jan 2027 (quarterly only).
        boolean thirdQuarterWindow = targetMonth == Month.DECEMBER
            || targetMonth == Month.JANUARY;

        // 4th quarter window: Feb 2027, Mar 2027 (quarterly only).
        boolean fourthQuarterWindow = targetMonth == Month.FEBRUARY
            || targetMonth == Month.MARCH;

        // Payment order (inclusive) that already settles the quarter this target
        // month chases: SECOND for Sep-Nov, THIRD for Dec-Jan, FOURTH for Feb-Mar.
        PaymentOrder settledOrderThreshold = secondQuarterWindow ? PaymentOrder.SECOND
            : thirdQuarterWindow ? PaymentOrder.THIRD
            : fourthQuarterWindow ? PaymentOrder.FOURTH
            : null;

        return fees.stream()
            .filter(fee -> reminderStudentKey(fee) != null)
            .collect(Collectors.groupingBy(this::reminderStudentKey))
            .values().stream()
            .map(feesForStudent -> {
                StudentFee reminder = feesForStudent.stream()
                    .max(Comparator.comparing(StudentFee::getDate, Comparator.nullsFirst(Comparator.naturalOrder())))
                    .orElse(null);
                if (reminder == null) {
                    return null;
                }
                applyReminderFullName(reminder);

                // Find the last payment record date for this student
                LocalDate lastPaymentDate = feesForStudent.stream()
                    .filter(this::hasInvoiceNumber)
                    .map(StudentFee::getDate)
                    .filter(Objects::nonNull)
                    .max(Comparator.naturalOrder())
                    .orElse(null);

                // Skip the student as soon as ANY of their payment records carries
                // the payment order for the quarter being chased (or a later one),
                // no matter how old that record is - e.g. a SECOND from June still
                // counts even when a newer FIRST record was recorded in September.
                if (settledOrderThreshold != null
                        && hasPaymentOrderAtOrAbove(feesForStudent, settledOrderThreshold)) {
                    return null;
                }
                // Skip generation when the last payment record is on or after the
                // chosen quarter's month (the student already settled it).
                if (lastPaymentDate != null) {
                    Month targetEnd = QUARTERLY_PAYMENT_CYCLE.get(targetIndex);
                    LocalDate paidBefore = targetEnd.getValue() <= Month.MARCH.getValue()
                        ? LocalDate.of(cycleStartYear + 1, targetEnd, 1)
                        : LocalDate.of(cycleStartYear, targetEnd, 1);
                    if (!lastPaymentDate.isBefore(paidBefore)) {
                        return null; // Last payment >= target quarter - exclude this student
                    }
                }

                // Count the outstanding quarterly dues up to the target month:
                // - the quarter due this month is always included,
                // - earlier quarters are included while they remain unpaid,
                // e.g. December with September unpaid = 2 installments (double the amount due).
                int installmentsDue = 0;
                int firstUnpaidIndex = -1;
                for (Month due : QUARTERLY_DUE_MONTHS) {
                    int dueIndex = QUARTERLY_PAYMENT_CYCLE.indexOf(due);
                    if (dueIndex > targetIndex) {
                        break;
                    }
                    boolean settledByPaymentOrder = switch (due) {
                        case SEPTEMBER -> hasPaymentOrderAtOrAbove(feesForStudent, PaymentOrder.SECOND);
                        case DECEMBER -> hasPaymentOrderAtOrAbove(feesForStudent, PaymentOrder.THIRD);
                        case FEBRUARY -> hasPaymentOrderAtOrAbove(feesForStudent, PaymentOrder.FOURTH);
                        default -> false;
                    };
                    boolean outstanding = dueIndex == targetIndex
                        || (!settledByPaymentOrder
                            && quarterlyWindowUnpaid(feesForStudent, due, targetIndex, cycleStartYear));
                    if (outstanding) {
                        if (firstUnpaidIndex < 0) {
                            firstUnpaidIndex = dueIndex;
                        }
                        installmentsDue++;
                    }
                }

                if (installmentsDue == 0) {
                    return null; // Fully settled - nothing to remind.
                }

                // Penalty accumulates for every month since the first unpaid
                // due month: unpaid since September -> Oct = 30, Nov = 60, Dec = 90.
                int monthsLate = targetIndex - firstUnpaidIndex;
                double installmentAmount = reminder.getInstallmentAmount() != null
                    ? reminder.getInstallmentAmount()
                    : 0.0;
                reminder.setInstallmentAmount(installmentAmount * installmentsDue);
                reminder.setPenaltyAmount(Math.max(0, monthsLate) * QUARTERLY_PENALTY_PER_MONTH);
                return reminder;
            })
            .filter(Objects::nonNull)
            .sorted(Comparator
                .comparing(StudentFee::getLevel, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                .thenComparing(this::reminderStudentName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                .thenComparing(StudentFee::getInstallmentAmount, Comparator.nullsLast(Comparator.naturalOrder())))
            .toList();
    }

    // A record settles the chased quarter as soon as its payment order matches
    // the threshold (or goes beyond it) - the record's age and the order of the
    // remaining records are irrelevant (e.g. FIRST 2026-09-16 recorded after
    // SECOND 2026-06-08 does not re-open the 2nd-quarter installment).
    private boolean hasPaymentOrderAtOrAbove(List<StudentFee> feesForStudent, PaymentOrder threshold) {
        int minOrdinal = threshold.ordinal();
        return feesForStudent.stream()
            .map(StudentFee::getPaymentOrder)
            .filter(Objects::nonNull)
            .anyMatch(paymentOrder -> paymentOrder.ordinal() >= minOrdinal);
    }

    // A quarterly window is unpaid when nothing was invoiced between the due
    // month and the target month (e.g. the September window = Sep 1 up to the
    // start of the target month).
    private boolean quarterlyWindowUnpaid(
            List<StudentFee> feesForStudent,
            Month dueMonth,
            int targetIndex,
            int cycleStartYear) {
        LocalDate paidFrom = LocalDate.of(cycleStartYear, dueMonth, 1);
        Month targetEnd = QUARTERLY_PAYMENT_CYCLE.get(targetIndex);
        LocalDate paidBefore = targetEnd.getValue() <= Month.MARCH.getValue()
            ? LocalDate.of(cycleStartYear + 1, targetEnd, 1)
            : LocalDate.of(cycleStartYear, targetEnd, 1);
        return feesForStudent.stream()
            .filter(this::hasInvoiceNumber)
            .map(StudentFee::getDate)
            .filter(Objects::nonNull)
            .noneMatch(date -> !date.isBefore(paidFrom) && date.isBefore(paidBefore));
    }

    public List<StudentFee> getSemiAnnualFilteredFees(String paymentMonth, List<StudentFee> fees) {
        if (paymentMonth == null || paymentMonth.isBlank()) {
            return fees;
        }

        Month targetMonth = parseMonth(paymentMonth);
        if (targetMonth == null) {
            return fees;
        }

        // Semi-annual reminders follow the September-March school-year window.
        int cycleStartYear = LocalDate.now().getMonthValue() >= Month.SEPTEMBER.getValue()
            ? LocalDate.now().getYear()
            : LocalDate.now().getYear() - 1;

        // The 2nd Semestral is due in November, so its penalty only starts
        // accruing for months after it: Nov = 0, Dec = 60, Jan = 120, and so on.
        // Months outside the September-March window accrue nothing.
        int dueIndex = QUARTERLY_PAYMENT_CYCLE.indexOf(SEMI_ANNUAL_DUE_MONTH);
        int targetIndex = QUARTERLY_PAYMENT_CYCLE.indexOf(targetMonth);
        int monthsLate = targetIndex - dueIndex;

        LocalDate paidBefore = targetMonth.getValue() <= Month.MARCH.getValue()
            ? LocalDate.of(cycleStartYear + 1, targetMonth, 1)
            : LocalDate.of(cycleStartYear, targetMonth, 1);

        return fees.stream()
            .filter(fee -> reminderStudentKey(fee) != null)
            .collect(Collectors.groupingBy(this::reminderStudentKey))
            .values().stream()
            .map(feesForStudent -> {
                StudentFee reminder = feesForStudent.stream()
                    .max(Comparator.comparing(StudentFee::getDate, Comparator.nullsFirst(Comparator.naturalOrder())))
                    .orElse(null);
                if (reminder == null) {
                    return null;
                }
                applyReminderFullName(reminder);

                boolean settledByOrder = hasPaymentOrderAtOrAbove(
                    feesForStudent, SEMI_ANNUAL_SETTLED_ORDER);
                if (settledByOrder) {
                    // Normally a SECOND (or later) order suppresses the reminder.
                    // Keep that rule unless the ledger still shows money owed.
                    double remainingBalance = calculateLedgerBalance(feesForStudent);
                    if (remainingBalance <= 0) {
                        return null;
                    }
                    reminder.setInstallmentAmount(remainingBalance);
                } else {
                    // Preserve the existing date-based settlement filter for
                    // students who have not reached the SECOND payment order.
                    LocalDate lastPaymentDate = feesForStudent.stream()
                        .filter(this::hasInvoiceNumber)
                        .map(StudentFee::getDate)
                        .filter(Objects::nonNull)
                        .max(Comparator.naturalOrder())
                        .orElse(null);
                    if (lastPaymentDate != null && !lastPaymentDate.isBefore(paidBefore)) {
                        return null;
                    }
                }

                // The 2nd Semestral is due in November, so the penalty only starts
                // accruing for months after it: Nov = 0, Dec = 60, Jan = 120, and so
                // on. Months outside the September-March window accrue nothing.
                reminder.setPenaltyAmount(
                        Math.max(0, monthsLate) * SEMI_ANNUAL_PENALTY_PER_MONTH);

                return reminder;
            })
            .filter(Objects::nonNull)
            .sorted(Comparator
                .comparing(StudentFee::getLevel, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                .thenComparing(this::reminderStudentName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                .thenComparing(StudentFee::getInstallmentAmount, Comparator.nullsLast(Comparator.naturalOrder())))
            .toList();
    }

    private double calculateLedgerBalance(List<StudentFee> feesForStudent) {
        List<StudentFee> entries = feesForStudent.stream()
            .filter(fee -> "Tuition Fee".equalsIgnoreCase(fee.getFeeType()))
            .sorted(Comparator.comparing(StudentFee::getDate,
                Comparator.nullsFirst(Comparator.naturalOrder())))
            .toList();

        double balance = 0;
        boolean baseSet = false;
        for (StudentFee entry : entries) {
            double payable = entry.getPayableAmount() != null ? entry.getPayableAmount() : 0;
            if (!baseSet) {
                balance = (entry.getTotalAmount() != null ? entry.getTotalAmount() : 0) - payable;
                baseSet = true;
            } else {
                balance -= payable;
                balance -= entry.getDiscountAmount() != null ? entry.getDiscountAmount() : 0;
            }
            if ("annually".equalsIgnoreCase(entry.getFrequency())) {
                balance = 0;
            }
        }
        return Math.max(0, balance);
    }

    /**
     * Applies an edit to an existing statement, located by its SOA number.
     *
     * <p>Only the fields an accountant may correct are copied across. The
     * statement's identity is deliberately left alone: the SOA number, the
     * student snapshot (lrn, studentNumber, studentName, userKey) and the
     * original creation date are never overwritten, so an edit can never
     * silently re-point a statement at a different student or renumber it.
     *
     * <p>Amount fields are copied as given rather than recomputed, because a
     * correction is exactly the case where the stored figures are the ones
     * being fixed.
     *
     * @return the updated statement, or empty when the SOA number is unknown
     */
    /**
     * Rebuilds the encoded particulars line from the amounts on a statement.
     *
     * <p>Particulars is a machine-readable list of billed items in the form
     * {@code Item Name|quantity|price~Item Name2|quantity|price}, which the
     * student ledger parses to name each charge. Quantities and prices may be
     * corrected by an editor, but this is the fallback used when an edit does
     * not supply a usable value, so the stored format is always well formed.
     *
     * <p>Tuition always produces a single "Payment for Tuition Fee" line, which
     * matches what saveFee writes. Other fee types (books, point of sale) carry
     * their real line items, so a multi-item string is left untouched; only a
     * single-item string has its price refreshed, because in that case the price
     * is simply the payable amount.
     */
    private String rebuildParticulars(String feeType, Double payableAmount, String existingParticulars) {
        String amount = payableAmount == null ? "0.0" : String.valueOf(payableAmount);

        if (feeType != null && feeType.equalsIgnoreCase("Tuition Fee")) {
            return "Payment for Tuition Fee|1|" + amount;
        }

        if (payableAmount == null || existingParticulars == null || existingParticulars.isBlank()) {
            return existingParticulars;
        }

        // Several items means a real breakdown (books, POS) whose per-item
        // prices must not be overwritten by one aggregate payable amount.
        if (existingParticulars.contains("~")) {
            return existingParticulars;
        }

        String[] parts = existingParticulars.split("\\|");
        if (parts.length != 3) {
            return existingParticulars;
        }

        return parts[0] + "|" + parts[1] + "|" + amount;
    }

    /**
     * Checks that a caller-supplied particulars string is in the encoded form the
     * ledger can parse, so an edit can adjust quantities and prices without being
     * able to corrupt the stored format.
     *
     * <p>Accepts one or more {@code Item Name|quantity|price} entries joined by
     * {@code ~}. The name must be present, and both the quantity and the price
     * must be numbers, because the ledger splits on those separators.
     *
     * @return {@code true} when the value is safe to store
     */
    private boolean isValidParticulars(String particulars) {
        if (particulars == null || particulars.isBlank()) {
            return false;
        }

        // The column is a VARCHAR(1000); a longer value would be rejected by the
        // driver, so treat it as invalid up front with a clearer message.
        if (particulars.length() > 1000) {
            return false;
        }

        for (String chunk : particulars.split("~")) {
            String[] parts = chunk.split("\\|");
            if (parts.length != 3) {
                return false;
            }
            if (parts[0].isBlank()) {
                return false;
            }
            if (!isNumeric(parts[1]) || !isNumeric(parts[2])) {
                return false;
            }
        }

        return true;
    }

    private boolean isNumeric(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        try {
            Double.parseDouble(value.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Works out the full academic year, e.g. "2026-2027", that a statement belongs to.
     *
     * <p>paymentYear is preferred because it is the authoritative statement of which
     * school year a payment settles, and it holds the <em>starting</em> year ("2026"
     * means 2026-2027). That is what keeps an enrollment-season payment collected on
     * 27 July, filed under the year that has not started yet.
     *
     * <p>Rows without a payment year -- quarterly, POS and book fees never record one
     * -- fall back to the transaction date, shifted into the August-July cycle so that
     * January to July belong to the school year that began the previous August. A
     * cashier-typed payment date is deliberately not used for this: it is overwritten
     * with the invoice date once an invoice is attached.
     */
    private String resolveSchoolYear(StudentFee fee) {
        String paymentYear = fee.getPaymentYear();
        if (paymentYear != null && !paymentYear.isBlank()) {
            try {
                int startYear = Integer.parseInt(paymentYear.trim());
                return startYear + "-" + (startYear + 1);
            } catch (NumberFormatException e) {
                // Not a usable year, so fall through to the date below.
            }
        }

        LocalDate basis = fee.getTransDate() != null ? fee.getTransDate() : fee.getDate();
        if (basis == null) {
            return DEFAULT_SCHOOL_YEAR;
        }

        int startYear = basis.getMonthValue() >= 8 ? basis.getYear() : basis.getYear() - 1;
        return startYear + "-" + (startYear + 1);
    }

    @Transactional
    public Optional<StudentFeeDTO> updateFeeBySoaNumber(String soaNumber, StudentFee updates) {
        return feeRepository.findBySoaNumber(soaNumber).map(existing -> {
            existing.setInvoiceNumber(updates.getInvoiceNumber());
            existing.setDate(updates.getDate());

            existing.setLevel(updates.getLevel());
            existing.setSection(updates.getSection());
            existing.setFeeType(updates.getFeeType());
            existing.setFrequency(updates.getFrequency());

            // Quantities and prices are editable, so a well-formed particulars
            // string from the caller wins. Anything malformed is ignored in favour
            // of the derived value, so the stored format can never be corrupted by
            // a bad edit.
            String submittedParticulars = updates.getParticulars();
            existing.setParticulars(isValidParticulars(submittedParticulars)
                    ? submittedParticulars.trim()
                    : rebuildParticulars(
                            updates.getFeeType(),
                            updates.getPayableAmount(),
                            existing.getParticulars()));

            existing.setPaymentOrder(updates.getPaymentOrder());
            existing.setPaymentMonth(updates.getPaymentMonth());
            existing.setPaymentYear(updates.getPaymentYear());

            existing.setPaymentMethod(updates.getPaymentMethod());
            existing.setBankIssuer(updates.getBankIssuer());
            existing.setCheckNumber(updates.getCheckNumber());
            existing.setCheckDate(updates.getCheckDate());

            existing.setPayableAmount(updates.getPayableAmount());
            existing.setInstallmentAmount(updates.getInstallmentAmount());
            existing.setDiscountAmount(updates.getDiscountAmount());
            existing.setPenaltyAmount(updates.getPenaltyAmount());
            existing.setTotalAmount(updates.getTotalAmount());

            existing.setCustomerName(updates.getCustomerName());
            existing.setAddress(updates.getAddress());
            existing.setCustomerContact(updates.getCustomerContact());
            existing.setCustomerGender(updates.getCustomerGender());

            return new StudentFeeDTO(feeRepository.save(existing));
        });
    }

    @Transactional
    public boolean deleteFeeBySoaNumber(String soaNumber) {
        if (feeRepository.existsBySoaNumber(soaNumber)) {
            feeRepository.deleteBySoaNumber(soaNumber);
            return true;
        }
        return false;
    }
    
}
