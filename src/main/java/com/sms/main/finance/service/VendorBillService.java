package com.sms.main.finance.service;

import com.sms.main.finance.dto.VendorBillDTO;
import com.sms.main.finance.dto.VendorBillRequestDTO;
import com.sms.main.finance.entity.Vendor;
import com.sms.main.finance.entity.VendorBill;
import com.sms.main.finance.repository.VendorBillRepository;
import com.sms.main.finance.repository.VendorRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VendorBillService {

    private final VendorBillRepository billRepository;
    private final VendorRepository vendorRepository;

    public VendorBillService(VendorBillRepository billRepository, VendorRepository vendorRepository) {
        this.billRepository = billRepository;
        this.vendorRepository = vendorRepository;
    }

    public Page<VendorBillDTO> search(String vendorName, String billNumber, Pageable pageable) {
        Page<VendorBill> page = billRepository.findByVendorNameContainingIgnoreCaseOrBillNumberContainingIgnoreCase(
                vendorName != null ? vendorName : "", billNumber != null ? billNumber : "", pageable);
        return page.map(this::toDto);
    }

    public List<VendorBillDTO> getOpenBills() {
        return billRepository.findByStatus(VendorBill.BillStatus.OPEN).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<VendorBillDTO> getOverdueBills(LocalDate asOfDate) {
        return billRepository.findByStatusAndDueDateBefore(VendorBill.BillStatus.OPEN, asOfDate, org.springframework.data.domain.Pageable.unpaged())
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public VendorBillDTO getById(Long id) {
        VendorBill bill = billRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vendor bill not found"));
        return toDto(bill);
    }

    @Transactional
    public VendorBillDTO create(VendorBillRequestDTO request, String createdBy) {
        if (billRepository.existsByBillNumber(request.getBillNumber())) {
            throw new RuntimeException("Bill number already exists: " + request.getBillNumber());
        }
        Vendor vendor = vendorRepository.findById(request.getVendorId())
                .orElseThrow(() -> new RuntimeException("Vendor not found"));
        VendorBill bill = new VendorBill();
        bill.setBillNumber(request.getBillNumber());
        bill.setVendorId(request.getVendorId());
        bill.setVendorName(vendor.getName());
        bill.setBillDate(request.getBillDate());
        bill.setDueDate(request.getDueDate());
        bill.setAmount(request.getAmount());
        bill.setAmountPaid(BigDecimal.ZERO);
        bill.setReferenceCode(request.getReferenceCode());
        bill.setMemo(request.getMemo());
        bill.setStatus(VendorBill.BillStatus.OPEN);
        bill.setCreatedBy(createdBy);
        return toDto(billRepository.save(bill));
    }

    @Transactional
    public VendorBillDTO recordPayment(Long billId, BigDecimal amountPaid, String createdBy) {
        VendorBill bill = billRepository.findById(billId)
                .orElseThrow(() -> new RuntimeException("Vendor bill not found"));
        BigDecimal newPaid = bill.getAmountPaid() != null ? bill.getAmountPaid().add(amountPaid) : amountPaid;
        bill.setAmountPaid(newPaid);
        if (newPaid.compareTo(bill.getAmount()) >= 0) {
            bill.setStatus(VendorBill.BillStatus.PAID);
        } else if (newPaid.compareTo(BigDecimal.ZERO) > 0) {
            bill.setStatus(VendorBill.BillStatus.PARTIAL);
        }
        bill.setUpdatedDate(java.time.LocalDateTime.now());
        return toDto(billRepository.save(bill));
    }

    @Transactional
    public void voidBill(Long id) {
        VendorBill bill = billRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vendor bill not found"));
        if (bill.getStatus() == VendorBill.BillStatus.PAID) {
            throw new RuntimeException("Cannot void a paid bill");
        }
        bill.setStatus(VendorBill.BillStatus.VOID);
        bill.setUpdatedDate(java.time.LocalDateTime.now());
        billRepository.save(bill);
    }

    private VendorBillDTO toDto(VendorBill bill) {
        VendorBillDTO dto = new VendorBillDTO();
        dto.setId(bill.getId());
        dto.setBillNumber(bill.getBillNumber());
        dto.setVendorId(bill.getVendorId());
        dto.setVendorName(bill.getVendorName());
        dto.setBillDate(bill.getBillDate());
        dto.setDueDate(bill.getDueDate());
        dto.setAmount(bill.getAmount());
        dto.setAmountPaid(bill.getAmountPaid());
        dto.setReferenceCode(bill.getReferenceCode());
        dto.setMemo(bill.getMemo());
        dto.setStatus(bill.getStatus() != null ? bill.getStatus().name() : null);
        dto.setJournalEntryId(bill.getJournalEntryId());
        dto.setCreatedBy(bill.getCreatedBy());
        dto.setCreatedDate(bill.getCreatedDate());
        return dto;
    }
}