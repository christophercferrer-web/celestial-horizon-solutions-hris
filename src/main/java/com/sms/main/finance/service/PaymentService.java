package com.sms.main.finance.service;

import com.sms.main.finance.dto.PaymentDTO;
import com.sms.main.finance.dto.PaymentRequestDTO;
import com.sms.main.finance.entity.Payment;
import com.sms.main.finance.repository.PaymentRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    private final PaymentRepository repository;

    public PaymentService(PaymentRepository repository) {
        this.repository = repository;
    }

    public Page<PaymentDTO> search(String payeeName, String paymentNumber, Pageable pageable) {
        Page<Payment> page = repository.findByPayeeNameContainingIgnoreCaseOrPaymentNumberContainingIgnoreCase(
                payeeName != null ? payeeName : "", paymentNumber != null ? paymentNumber : "", pageable);
        return page.map(this::toDto);
    }

    public Page<PaymentDTO> searchByDate(LocalDate startDate, LocalDate endDate, Pageable pageable) {
        return repository.findByPaymentDateBetween(startDate, endDate, pageable)
                .map(this::toDto);
    }

    public List<PaymentDTO> getDraftPayments() {
        return repository.findByStatus(Payment.PaymentStatus.DRAFT).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public PaymentDTO getById(Long id) {
        Payment payment = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        return toDto(payment);
    }

    @Transactional
    public PaymentDTO create(PaymentRequestDTO request, String createdBy) {
        Payment payment = new Payment();
        payment.setPaymentNumber(generatePaymentNumber(request.getPaymentDate()));
        payment.setPaymentDate(request.getPaymentDate());
        payment.setPaymentMethod(Payment.PaymentMethod.valueOf(request.getPaymentMethod()));
        payment.setReferenceCode(request.getReferenceCode());
        payment.setPayeeName(request.getPayeeName());
        payment.setPayeeType(request.getPayeeType());
        payment.setPayeeId(request.getPayeeId());
        payment.setAmount(request.getAmount());
        payment.setBankAccountId(request.getBankAccountId());
        payment.setMemo(request.getMemo());
        payment.setStatus(Payment.PaymentStatus.DRAFT);
        payment.setCreatedBy(createdBy);
        return toDto(repository.save(payment));
    }

    @Transactional
    public PaymentDTO postPayment(Long id, String createdBy) {
        Payment payment = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        if (payment.getStatus() == Payment.PaymentStatus.POSTED) {
            throw new RuntimeException("Payment already posted");
        }
        payment.setStatus(Payment.PaymentStatus.POSTED);
        payment.setUpdatedDate(java.time.LocalDateTime.now());
        return toDto(repository.save(payment));
    }

    @Transactional
    public void voidPayment(Long id) {
        Payment payment = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        if (payment.getStatus() == Payment.PaymentStatus.POSTED) {
            throw new RuntimeException("Cannot void a posted payment");
        }
        payment.setStatus(Payment.PaymentStatus.VOID);
        payment.setUpdatedDate(java.time.LocalDateTime.now());
        repository.save(payment);
    }

    private String generatePaymentNumber(LocalDate date) {
        int year = date != null ? date.getYear() : java.time.LocalDate.now().getYear();
        long seq = repository.findAll().stream()
                .map(Payment::getPaymentNumber)
                .filter(n -> n != null && n.startsWith("PAY-" + year + "-"))
                .map(n -> { try { return Long.parseLong(n.substring(8)); } catch (NumberFormatException ex) { return 0L; } })
                .max(Long::compareTo)
                .orElse(0L) + 1;
        return String.format("PAY-%d-%04d", year, seq);
    }

    private PaymentDTO toDto(Payment payment) {
        PaymentDTO dto = new PaymentDTO();
        dto.setId(payment.getId());
        dto.setPaymentNumber(payment.getPaymentNumber());
        dto.setPaymentDate(payment.getPaymentDate());
        dto.setPaymentMethod(payment.getPaymentMethod() != null ? payment.getPaymentMethod().name() : null);
        dto.setReferenceCode(payment.getReferenceCode());
        dto.setPayeeName(payment.getPayeeName());
        dto.setPayeeType(payment.getPayeeType());
        dto.setPayeeId(payment.getPayeeId());
        dto.setAmount(payment.getAmount());
        dto.setBankAccountId(payment.getBankAccountId());
        dto.setMemo(payment.getMemo());
        dto.setStatus(payment.getStatus() != null ? payment.getStatus().name() : null);
        dto.setJournalEntryId(payment.getJournalEntryId());
        dto.setCreatedBy(payment.getCreatedBy());
        dto.setCreatedDate(payment.getCreatedDate());
        return dto;
    }
}