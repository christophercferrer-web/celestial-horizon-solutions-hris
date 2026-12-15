package com.sms.main.people.service;

import com.sms.main.people.entity.Leave;
import com.sms.main.people.entity.LeaveType;
import com.sms.main.people.repository.LeaveTypeRepository;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeaveTypeService {

    private final LeaveTypeRepository repository;

    public LeaveTypeService(LeaveTypeRepository repository) {
        this.repository = repository;
    }

    public Page<LeaveType> getAllLeaveTypes(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<LeaveType> getActiveLeaveTypes(Pageable pageable) {
        return repository.findByIsActive(true, pageable);
    }

    public LeaveType getLeaveTypeById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave type not found"));
    }

    @Transactional
    public LeaveType saveLeaveType(LeaveType leaveType) {
        return repository.save(leaveType);
    }

    @Transactional
    public void deleteLeaveType(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Leave type not found");
        }
        repository.deleteById(id);
    }
}