package com.sms.main.finance.service;

import com.sms.main.finance.dto.CustomerDTO;
import com.sms.main.finance.dto.CustomerRequestDTO;
import com.sms.main.finance.entity.Customer;
import com.sms.main.finance.repository.CustomerRepository;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public Page<CustomerDTO> search(String name, String code, Pageable pageable) {
        Page<Customer> page = repository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(
                name != null ? name : "", code != null ? code : "", pageable);
        return page.map(this::toDto);
    }

    public List<CustomerDTO> getActiveCustomers() {
        return repository.findByIsActiveTrue().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public CustomerDTO getById(Long id) {
        Customer customer = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        return toDto(customer);
    }

    @Transactional
    public CustomerDTO create(CustomerRequestDTO request) {
        if (repository.existsByCode(request.getCode())) {
            throw new RuntimeException("Customer code already exists: " + request.getCode());
        }
        if (repository.existsByName(request.getName())) {
            throw new RuntimeException("Customer name already exists: " + request.getName());
        }
        Customer customer = new Customer();
        customer.setCode(request.getCode());
        customer.setName(request.getName());
        customer.setContactPerson(request.getContactPerson());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setPaymentTerms(request.getPaymentTerms());
        customer.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);
        return toDto(repository.save(customer));
    }

    @Transactional
    public CustomerDTO update(Long id, CustomerRequestDTO request) {
        Customer customer = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        customer.setCode(request.getCode());
        customer.setName(request.getName());
        customer.setContactPerson(request.getContactPerson());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setPaymentTerms(request.getPaymentTerms());
        customer.setIsActive(request.getIsActive());
        return toDto(repository.save(customer));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Customer not found");
        }
        repository.deleteById(id);
    }

    private CustomerDTO toDto(Customer customer) {
        CustomerDTO dto = new CustomerDTO();
        dto.setId(customer.getId());
        dto.setCode(customer.getCode());
        dto.setName(customer.getName());
        dto.setContactPerson(customer.getContactPerson());
        dto.setEmail(customer.getEmail());
        dto.setPhone(customer.getPhone());
        dto.setAddress(customer.getAddress());
        dto.setPaymentTerms(customer.getPaymentTerms());
        dto.setIsActive(customer.getIsActive());
        dto.setCreatedDate(customer.getCreatedDate());
        dto.setUpdatedDate(customer.getUpdatedDate());
        return dto;
    }
}