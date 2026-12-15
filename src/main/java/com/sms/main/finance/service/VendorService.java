package com.sms.main.finance.service;

import com.sms.main.finance.dto.VendorDTO;
import com.sms.main.finance.dto.VendorRequestDTO;
import com.sms.main.finance.entity.Vendor;
import com.sms.main.finance.repository.VendorRepository;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VendorService {

    private final VendorRepository repository;

    public VendorService(VendorRepository repository) {
        this.repository = repository;
    }

    public Page<VendorDTO> search(String name, String code, Pageable pageable) {
        Page<Vendor> page = repository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(
                name != null ? name : "", code != null ? code : "", pageable);
        return page.map(this::toDto);
    }

    public List<VendorDTO> getActiveVendors() {
        return repository.findByIsActiveTrue().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public VendorDTO getById(Long id) {
        Vendor vendor = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vendor not found"));
        return toDto(vendor);
    }

    @Transactional
    public VendorDTO create(VendorRequestDTO request) {
        if (repository.existsByCode(request.getCode())) {
            throw new RuntimeException("Vendor code already exists: " + request.getCode());
        }
        if (repository.existsByName(request.getName())) {
            throw new RuntimeException("Vendor name already exists: " + request.getName());
        }
        Vendor vendor = new Vendor();
        vendor.setCode(request.getCode());
        vendor.setName(request.getName());
        vendor.setContactPerson(request.getContactPerson());
        vendor.setEmail(request.getEmail());
        vendor.setPhone(request.getPhone());
        vendor.setAddress(request.getAddress());
        vendor.setPaymentTerms(request.getPaymentTerms());
        vendor.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);
        return toDto(repository.save(vendor));
    }

    @Transactional
    public VendorDTO update(Long id, VendorRequestDTO request) {
        Vendor vendor = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vendor not found"));
        vendor.setCode(request.getCode());
        vendor.setName(request.getName());
        vendor.setContactPerson(request.getContactPerson());
        vendor.setEmail(request.getEmail());
        vendor.setPhone(request.getPhone());
        vendor.setAddress(request.getAddress());
        vendor.setPaymentTerms(request.getPaymentTerms());
        vendor.setIsActive(request.getIsActive());
        return toDto(repository.save(vendor));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Vendor not found");
        }
        repository.deleteById(id);
    }

    private VendorDTO toDto(Vendor vendor) {
        VendorDTO dto = new VendorDTO();
        dto.setId(vendor.getId());
        dto.setCode(vendor.getCode());
        dto.setName(vendor.getName());
        dto.setContactPerson(vendor.getContactPerson());
        dto.setEmail(vendor.getEmail());
        dto.setPhone(vendor.getPhone());
        dto.setAddress(vendor.getAddress());
        dto.setPaymentTerms(vendor.getPaymentTerms());
        dto.setIsActive(vendor.getIsActive());
        dto.setCreatedDate(vendor.getCreatedDate());
        dto.setUpdatedDate(vendor.getUpdatedDate());
        return dto;
    }
}