package com.sms.main.finance.service;

import com.sms.main.finance.dto.CustomerFeeDTO;
import com.sms.main.finance.entity.Customer;
import com.sms.main.finance.entity.CustomerFee;
import com.sms.main.finance.entity.StudentFee;
import com.sms.main.finance.repository.CustomerFeeRepository;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.Random;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpSession;

@Service
public class CustomerFeeService {

    private final CustomerFeeRepository customerFeeRepository;

    public CustomerFeeService(CustomerFeeRepository customerFeeRepository) {
        this.customerFeeRepository = customerFeeRepository;
    }

    @Transactional
    public CustomerFeeDTO create(CustomerFee fee, String userKey, String cashierName) {
        // 👨‍💼 Stamp the record with the logged-in user
        fee.setUserKey(userKey);
        if (cashierName != null && !cashierName.isBlank()) {
            fee.setCashierName(cashierName.trim());
        }

        // ✅ Apply defaults, mirroring the StudentFee flow
        if (fee.getSoaNumber() == null || fee.getSoaNumber().isBlank()) {
            fee.setSoaNumber(generateSoaNumber());
        }
        if (fee.getInvoiceNumber() == null) {
            fee.setInvoiceNumber("");
        }
        if (fee.getTransDate() == null) {
            fee.setTransDate(LocalDate.now());
        }
        if (fee.getDate() == null) {
            fee.setDate(LocalDate.now());
        }

        // Uniqueness guard for the Statement of Account number
        if (customerFeeRepository.existsBySoaNumber(fee.getSoaNumber())) {
            throw new IllegalArgumentException("SOA number already exists: " + fee.getSoaNumber());
        }

        return new CustomerFeeDTO(customerFeeRepository.save(fee));
    }

    @Transactional
    public Optional<CustomerFeeDTO> updateInvoiceNumberBySoaNumber(String soaNumber, String invoiceNumber, LocalDate invoiceDate) {
        return customerFeeRepository.findBySoaNumber(soaNumber).map(fee -> {
            fee.setInvoiceNumber(invoiceNumber);
            fee.setDate(invoiceDate);
            return new CustomerFeeDTO(customerFeeRepository.save(fee));
        });
    }

    @Transactional(readOnly = true)
    public Optional<CustomerFeeDTO> getById(Long id) {
        return customerFeeRepository.findById(id).map(CustomerFeeDTO::new);
    }

    @Transactional(readOnly = true)
    public Optional<CustomerFeeDTO> getBySoaNumber(String soaNumber) {
        return customerFeeRepository.findBySoaNumber(soaNumber).map(CustomerFeeDTO::new);
    }

    @Transactional(readOnly = true)
    public Page<CustomerFeeDTO> findAll(
            int page, int size, String search, String feeType, LocalDate startDate, LocalDate endDate) {
        return findAll(page, size, search, feeType, null, startDate, endDate);
    }

    /**
     * Statement list, optionally scoped to a single school year.
     *
     * <p>{@code schoolYear} is the full label, e.g. "2026-2027", which is what
     * customer_fees.school_year stores. A blank value leaves the query on dates alone.
     */
    @Transactional(readOnly = true)
    public Page<CustomerFeeDTO> findAll(
            int page, int size, String search, String feeType, String schoolYear,
            LocalDate startDate, LocalDate endDate) {
        Pageable pageable = PageRequest.of(page, size);
        String normalizedSchoolYear = schoolYear == null || schoolYear.isBlank()
                ? null
                : schoolYear.trim();

        Page<CustomerFee> feePage;
        if ((feeType != null && !feeType.isBlank()) || normalizedSchoolYear != null
                || startDate != null || endDate != null) {
            feePage = customerFeeRepository.searchByFilters(
                    search == null ? null : search.trim(),
                    feeType == null || feeType.isBlank() ? null : feeType.trim(),
                    normalizedSchoolYear,
                    startDate,
                    endDate,
                    pageable);
        } else if (search != null && !search.isBlank()) {
            feePage = customerFeeRepository.search(search.trim(), pageable);
        } else {
            feePage = customerFeeRepository.findAllByOrderByIdDesc(pageable);
        }

        return feePage.map(CustomerFeeDTO::new);
    }

    @Transactional(readOnly = true)
    public Page<CustomerFeeDTO> findByFrequency(String frequency, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<CustomerFee> feePage = customerFeeRepository.findByFrequency(frequency, pageable);
        return feePage.map(CustomerFeeDTO::new);
    }

    @Transactional(readOnly = true)
    public Page<CustomerFeeDTO> findByPaymentMethod(String paymentMethod, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<CustomerFee> feePage = customerFeeRepository.findByPaymentMethod(paymentMethod, pageable);
        return feePage.map(CustomerFeeDTO::new);
    }

    @Transactional(readOnly = true)
    public Page<CustomerFeeDTO> findByFeeType(String feeType, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<CustomerFee> feePage = customerFeeRepository.findByFeeType(feeType, pageable);
        return feePage.map(CustomerFeeDTO::new);
    }

    @Transactional(readOnly = true)
    public Page<CustomerFeeDTO> findByDateRange(LocalDate startDate, LocalDate endDate, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<CustomerFee> feePage = customerFeeRepository.findByDateRange(startDate, endDate, pageable);
        return feePage.map(CustomerFeeDTO::new);
    }

    @Transactional(readOnly = true)
    public Page<CustomerFeeDTO> getSummaryReport(int page, int size, String search, HttpSession session) {
        String userKey = (String) session.getAttribute("userKey");
        String role = (String) session.getAttribute("role");

        Pageable pageable = PageRequest.of(page, size);

        if (userKey == null) {
            return Page.empty();
        }

        Page<CustomerFee> feePage;
        if (search != null && !search.isBlank()) {
            feePage = customerFeeRepository.search(search.trim(), pageable);
        } else if (role != null && (role.equals("ADMIN") || role.equals("REGISTRAR") || role.equals("CASHIER"))) {
            feePage = customerFeeRepository.findAllByOrderByIdDesc(pageable);
        } else {
            feePage = customerFeeRepository.findByUserKey(userKey, pageable);
        }

        return feePage.map(CustomerFeeDTO::new);
    }

    /**
     * Checks that a caller-supplied particulars string is in the encoded form the
     * statement printout and ledger parse, so an edit can adjust quantities and
     * prices without being able to corrupt the stored format.
     *
     * <p>Accepts one or more {@code Item Name|quantity|price} entries joined by
     * {@code ~}. The name must be present, and both the quantity and the price
     * must be numbers, because the values are split on those separators.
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

    @Transactional
    public CustomerFeeDTO update(Long id, CustomerFee updates, String userKey) {
        CustomerFee existing = customerFeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer fee not found with id: " + id));

        // Preserve system/audit fields & keep an existing SOA when none is supplied
        updates.setId(id);
        updates.setUserKey(existing.getUserKey() != null ? existing.getUserKey() : userKey);
        updates.setCashierName(existing.getCashierName() != null ? existing.getCashierName() : updates.getCashierName());
        if (updates.getTransDate() == null) {
            updates.setTransDate(existing.getTransDate());
        }
        if (updates.getDate() == null) {
            updates.setDate(existing.getDate());
        }
        if (updates.getSoaNumber() == null || updates.getSoaNumber().isBlank()) {
            updates.setSoaNumber(existing.getSoaNumber());
        }
        if (customerFeeRepository.existsBySoaNumber(updates.getSoaNumber())
                && !updates.getSoaNumber().equals(existing.getSoaNumber())) {
            throw new IllegalArgumentException("SOA number already exists: " + updates.getSoaNumber());
        }

        // Quantities and prices are editable, so a well-formed particulars string
        // from the caller wins. Anything malformed falls back to the stored value
        // rather than replacing it, so a bad edit cannot corrupt the format that
        // the statement printout and ledger parse.
        if (updates.getParticulars() == null || updates.getParticulars().isBlank()) {
            updates.setParticulars(existing.getParticulars());
        } else if (!isValidParticulars(updates.getParticulars())) {
            throw new IllegalArgumentException(
                    "Particulars must be in the form Item Name|quantity|price, with items separated by ~");
        } else {
            updates.setParticulars(updates.getParticulars().trim());
        }

        return new CustomerFeeDTO(customerFeeRepository.save(updates));
    }

    @Transactional
    public boolean delete(Long id) {
        if (!customerFeeRepository.existsById(id)) {
            return false;
        }
        customerFeeRepository.deleteById(id);
        return true;
    }

    @Transactional
    public boolean deleteBySoaNumber(String soaNumber) {
        Optional<CustomerFee> found = customerFeeRepository.findBySoaNumber(soaNumber);
        if (found.isEmpty()) {
            return false;
        }
        customerFeeRepository.delete(found.get());
        return true;
    }

    private String generateSoaNumber() {
        String soaNumber;
        do {
            String datePart = LocalDate.now()
                    .format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            int randomPart = 100000 + new Random().nextInt(900000);
            soaNumber = "SOA-" + datePart + "-" + randomPart;
        } while (customerFeeRepository.existsBySoaNumber(soaNumber));

        return soaNumber;
    }

}
