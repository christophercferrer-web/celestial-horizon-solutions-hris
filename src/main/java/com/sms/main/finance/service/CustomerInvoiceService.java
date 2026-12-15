package com.sms.main.finance.service;

import com.sms.main.finance.dto.CustomerInvoiceDTO;
import com.sms.main.finance.dto.CustomerInvoiceRequestDTO;
import com.sms.main.finance.entity.Customer;
import com.sms.main.finance.entity.CustomerInvoice;
import com.sms.main.finance.repository.CustomerInvoiceRepository;
import com.sms.main.finance.repository.CustomerRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerInvoiceService {

    private final CustomerInvoiceRepository invoiceRepository;
    private final CustomerRepository customerRepository;

    public CustomerInvoiceService(CustomerInvoiceRepository invoiceRepository, CustomerRepository customerRepository) {
        this.invoiceRepository = invoiceRepository;
        this.customerRepository = customerRepository;
    }

    public Page<CustomerInvoiceDTO> search(String customerName, String invoiceNumber, Pageable pageable) {
        Page<CustomerInvoice> page = invoiceRepository.findByCustomerNameContainingIgnoreCaseOrInvoiceNumberContainingIgnoreCase(
                customerName != null ? customerName : "", invoiceNumber != null ? invoiceNumber : "", pageable);
        return page.map(this::toDto);
    }

    public List<CustomerInvoiceDTO> getOpenInvoices() {
        return invoiceRepository.findByStatus(CustomerInvoice.InvoiceStatus.OPEN).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<CustomerInvoiceDTO> getOverdueInvoices(LocalDate asOfDate) {
        return invoiceRepository.findByStatusAndDueDateBefore(CustomerInvoice.InvoiceStatus.OPEN, asOfDate, org.springframework.data.domain.Pageable.unpaged())
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public CustomerInvoiceDTO getById(Long id) {
        CustomerInvoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer invoice not found"));
        return toDto(invoice);
    }

    @Transactional
    public CustomerInvoiceDTO create(CustomerInvoiceRequestDTO request, String createdBy) {
        if (invoiceRepository.existsByInvoiceNumber(request.getInvoiceNumber())) {
            throw new RuntimeException("Invoice number already exists: " + request.getInvoiceNumber());
        }
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        CustomerInvoice invoice = new CustomerInvoice();
        invoice.setInvoiceNumber(request.getInvoiceNumber());
        invoice.setCustomerId(request.getCustomerId());
        invoice.setCustomerName(customer.getName());
        invoice.setInvoiceDate(request.getInvoiceDate());
        invoice.setDueDate(request.getDueDate());
        invoice.setAmount(request.getAmount());
        invoice.setAmountPaid(BigDecimal.ZERO);
        invoice.setReferenceCode(request.getReferenceCode());
        invoice.setMemo(request.getMemo());
        invoice.setStatus(CustomerInvoice.InvoiceStatus.OPEN);
        invoice.setCreatedBy(createdBy);
        return toDto(invoiceRepository.save(invoice));
    }

    @Transactional
    public CustomerInvoiceDTO recordPayment(Long invoiceId, BigDecimal amountPaid, String createdBy) {
        CustomerInvoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Customer invoice not found"));
        BigDecimal newPaid = invoice.getAmountPaid() != null ? invoice.getAmountPaid().add(amountPaid) : amountPaid;
        invoice.setAmountPaid(newPaid);
        if (newPaid.compareTo(invoice.getAmount()) >= 0) {
            invoice.setStatus(CustomerInvoice.InvoiceStatus.PAID);
        } else if (newPaid.compareTo(BigDecimal.ZERO) > 0) {
            invoice.setStatus(CustomerInvoice.InvoiceStatus.PARTIAL);
        }
        invoice.setUpdatedDate(java.time.LocalDateTime.now());
        return toDto(invoiceRepository.save(invoice));
    }

    @Transactional
    public void voidInvoice(Long id) {
        CustomerInvoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer invoice not found"));
        if (invoice.getStatus() == CustomerInvoice.InvoiceStatus.PAID) {
            throw new RuntimeException("Cannot void a paid invoice");
        }
        invoice.setStatus(CustomerInvoice.InvoiceStatus.VOID);
        invoice.setUpdatedDate(java.time.LocalDateTime.now());
        invoiceRepository.save(invoice);
    }

    private CustomerInvoiceDTO toDto(CustomerInvoice invoice) {
        CustomerInvoiceDTO dto = new CustomerInvoiceDTO();
        dto.setId(invoice.getId());
        dto.setInvoiceNumber(invoice.getInvoiceNumber());
        dto.setCustomerId(invoice.getCustomerId());
        dto.setCustomerName(invoice.getCustomerName());
        dto.setInvoiceDate(invoice.getInvoiceDate());
        dto.setDueDate(invoice.getDueDate());
        dto.setAmount(invoice.getAmount());
        dto.setAmountPaid(invoice.getAmountPaid());
        dto.setReferenceCode(invoice.getReferenceCode());
        dto.setMemo(invoice.getMemo());
        dto.setStatus(invoice.getStatus() != null ? invoice.getStatus().name() : null);
        dto.setJournalEntryId(invoice.getJournalEntryId());
        dto.setCreatedBy(invoice.getCreatedBy());
        dto.setCreatedDate(invoice.getCreatedDate());
        return dto;
    }
}