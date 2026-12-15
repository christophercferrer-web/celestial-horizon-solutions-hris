package com.sms.main.governance.service;

import com.sms.main.governance.entity.User;
import com.sms.main.governance.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@SuppressWarnings("null")
public class UserService {

    private static final String DELETED_STATUS = "DELETED";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> getAllUsers() {
        return userRepository.findAllNotDeleted();
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id).filter(this::isNotDeleted);
    }

    public User createUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreatedDate(LocalDateTime.now());
        if (user.getUserKey() == null || user.getUserKey().isBlank()) {
            user.setUserKey(UUID.randomUUID().toString());
        }
        if (user.getIsEmployee() == null) {
            user.setIsEmployee(false);
        }
        return userRepository.save(user);
    }

    public Optional<User> updateUser(Long id, User updatedUser) {
        return userRepository.findById(id).filter(this::isNotDeleted).map(existing -> {
            if (updatedUser.getFirstName() != null) {
                existing.setFirstName(updatedUser.getFirstName());
            }
            if (updatedUser.getMiddleName() != null) {
                existing.setMiddleName(updatedUser.getMiddleName());
            }
            if (updatedUser.getLastName() != null) {
                existing.setLastName(updatedUser.getLastName());
            }
            if (updatedUser.getRole() != null) {
                existing.setRole(updatedUser.getRole());
            }
            if (updatedUser.getGender() != null) {
                existing.setGender(updatedUser.getGender());
            }
            if (updatedUser.getPhone() != null) {
                existing.setPhone(updatedUser.getPhone());
            }
            if (updatedUser.getAddress() != null) {
                existing.setAddress(updatedUser.getAddress());
            }
            if (updatedUser.getEmployeeNumber() != null) {
                existing.setEmployeeNumber(updatedUser.getEmployeeNumber());
            }
            if (updatedUser.getAccountNumber() != null) {
                existing.setAccountNumber(updatedUser.getAccountNumber());
            }
            if (updatedUser.getStatus() != null) {
                existing.setStatus(updatedUser.getStatus());
            }
            if (updatedUser.getIsEmployee() != null) {
                existing.setIsEmployee(updatedUser.getIsEmployee());
            }
            
            existing.setVerified(updatedUser.isVerified());
            existing.setUpdatedDate(LocalDateTime.now());
            return userRepository.save(existing);
        });
    }


    public boolean deleteUser(Long id) {
        return userRepository.findById(id).filter(this::isNotDeleted).map(existing -> {
            existing.setStatus(DELETED_STATUS);
            existing.setVerified(false);
            existing.setUpdatedDate(LocalDateTime.now());
            userRepository.save(existing);
            return true;
        }).orElse(false);
    }

    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAllNotDeleted(pageable);
    }

    public Page<User> getUsersByEmailContainingIgnoreCase(String email, Pageable pageable) {
        return userRepository.findByEmailContainingIgnoreCase(email, pageable);
    }

    public Page<User> searchUsers(String query, Pageable pageable) {
        return userRepository.searchByEmailOrNameIgnoreCase(query, pageable);
    }

    private boolean isNotDeleted(User user) {
        return !DELETED_STATUS.equalsIgnoreCase(user.getStatus());
    }
    
}
