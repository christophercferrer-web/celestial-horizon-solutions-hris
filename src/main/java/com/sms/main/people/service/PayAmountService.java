package com.sms.main.people.service;

import com.sms.main.people.entity.PayAmount;
import com.sms.main.people.repository.PayAmountRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@SuppressWarnings("null")
public class PayAmountService {

    private final PayAmountRepository repo;

    public PayAmountService(PayAmountRepository repo) {
        this.repo = repo;
    }

    public PayAmount create(PayAmount p) {
        return repo.save(p);
    }

    public List<PayAmount> getAll() {
        return repo.findAll();
    }

    public PayAmount getById(Long id) {
        return repo.findById(id).orElseThrow();
    }

    public PayAmount update(Long id, PayAmount p) {
        PayAmount existing = repo.findById(id).orElseThrow();

        existing.setLevel(p.getLevel());
        existing.setPayInterval(p.getPayInterval());
        existing.setPayUponEnrollment(p.getPayUponEnrollment());
        existing.setInstallmentAmount(p.getInstallmentAmount());
        existing.setTotalAmount(p.getTotalAmount());

        return repo.save(existing);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }
    
}