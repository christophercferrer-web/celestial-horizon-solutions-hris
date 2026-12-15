package com.sms.main.finance.controller;

import com.sms.main.finance.dto.CustomerFeeDTO;
import com.sms.main.finance.entity.Customer;
import com.sms.main.finance.entity.CustomerFee;
import com.sms.main.finance.service.CustomerFeeService;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/customer-fees")
@CrossOrigin
public class CustomerFeeController {

    private final CustomerFeeService customerFeeService;

    public CustomerFeeController(CustomerFeeService customerFeeService) {
        this.customerFeeService = customerFeeService;
    }

    // POST /api/customer-fees
    @PostMapping
    public ResponseEntity<?> create(@RequestBody CustomerFee fee, HttpSession session) {
        String userKey = (String) session.getAttribute("userKey");
        if (userKey == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        try {
            return ResponseEntity.ok(customerFeeService.create(fee, userKey, buildCashierName(session)));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    // GET /api/customer-fees?page=0&size=10&search=
    @GetMapping
    public ResponseEntity<?> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String feeType,
            @RequestParam(required = false) String schoolYear,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            HttpSession session) {

        if (session.getAttribute("userKey") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Page<CustomerFeeDTO> result = customerFeeService.findAll(
            page, size, search, feeType, schoolYear, startDate, endDate);
        return ResponseEntity.ok(result);
    }

    // GET /api/customer-fees/frequency?frequency=Monthly&page=0&size=10
    @GetMapping("/frequency")
    public ResponseEntity<?> getByFrequency(
            @RequestParam String frequency,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {

        if (session.getAttribute("userKey") == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        Page<CustomerFeeDTO> result = customerFeeService.findByFrequency(frequency, page, size);
        return ResponseEntity.ok(result);
    }

    // GET /api/customer-fees/payment-method?paymentMethod=Credit Card&page=0&size=10
    @GetMapping("/payment-method")
    public ResponseEntity<?> getByPaymentMethod(
            @RequestParam String paymentMethod,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {

        if (session.getAttribute("userKey") == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        Page<CustomerFeeDTO> result = customerFeeService.findByPaymentMethod(paymentMethod, page, size);
        return ResponseEntity.ok(result);
    }

    // GET /api/customer-fees/fee-type?feeType=Tuition&page=0&size=10
    @GetMapping("/fee-type")
    public ResponseEntity<?> getByFeeType(
            @RequestParam String feeType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {

        if (session.getAttribute("userKey") == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        Page<CustomerFeeDTO> result = customerFeeService.findByFeeType(feeType, page, size);
        return ResponseEntity.ok(result);
    }

    // GET /api/customer-fees/date-range?startDate=2024-01-01&endDate=2024-12-31&page=0&size=10
    @GetMapping("/date-range")
    public ResponseEntity<?> getByDateRange(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {

        if (session.getAttribute("userKey") == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        Page<CustomerFeeDTO> result = customerFeeService.findByDateRange(startDate, endDate, page, size);
        return ResponseEntity.ok(result);
    }

    // GET /api/customer-fees/summary-report?search=&page=0&size=10
    @GetMapping("/summary-report")
    public ResponseEntity<?> getSummaryReport(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {

        if (session.getAttribute("userKey") == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        Page<CustomerFeeDTO> result = customerFeeService.getSummaryReport(page, size, search, session);
        return ResponseEntity.ok(result);
    }

    // GET /api/customer-fees/{id}
    @GetMapping("/{id}")
    public ResponseEntity<CustomerFeeDTO> getById(@PathVariable Long id) {
        return customerFeeService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/customer-fees/soa/{soaNumber}
    @GetMapping("/soa/{soaNumber}")
    public ResponseEntity<CustomerFeeDTO> getBySoaNumber(@PathVariable String soaNumber) {
        return customerFeeService.getBySoaNumber(soaNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{soaNumber}/invoice")
    public ResponseEntity<CustomerFeeDTO> updateInvoiceNumber(
            @PathVariable String soaNumber,
            @RequestBody Map<String, String> payload) {

        String invoiceNumber = payload.get("invoiceNumber");
        String invoiceDateStr = payload.get("invoiceDate");

        if (invoiceNumber == null || invoiceNumber.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        LocalDate invoiceDate = null;
        if (invoiceDateStr != null && !invoiceDateStr.isBlank()) {
            try {
                invoiceDate = LocalDate.parse(invoiceDateStr);
            } catch (DateTimeParseException e) {
                return ResponseEntity.badRequest().build(); // invalid date format
            }
        }

        // If you want invoiceDate to be required, enforce it here:
        if (invoiceDate == null) {
            return ResponseEntity.badRequest().build();
        }

        return customerFeeService.updateInvoiceNumberBySoaNumber(soaNumber, invoiceNumber, invoiceDate)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // PUT /api/customer-fees/{id}
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody CustomerFee fee, HttpSession session) {
        if (session.getAttribute("userKey") == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        try {
            return ResponseEntity.ok(customerFeeService.update(id, fee, (String) session.getAttribute("userKey")));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    // DELETE /api/customer-fees/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("userKey") == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        if (customerFeeService.delete(id)) {
            return ResponseEntity.ok("Customer fee deleted successfully");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer fee not found");
    }

    // DELETE /api/customer-fees/soa/{soaNumber}
    @DeleteMapping("/soa/{soaNumber}")
    public ResponseEntity<?> deleteBySoaNumber(@PathVariable String soaNumber, HttpSession session) {
        if (session.getAttribute("userKey") == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        if (customerFeeService.deleteBySoaNumber(soaNumber)) {
            return ResponseEntity.ok("Customer fee deleted successfully");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer fee not found");
    }

    private String buildCashierName(HttpSession session) {
        String firstName = (String) session.getAttribute("firstName");
        String lastName = (String) session.getAttribute("lastName");

        if (firstName == null && lastName == null) {
            return null;
        }

        return (firstName == null ? "" : firstName) + " " + (lastName == null ? "" : lastName);
    }

}