package com.sms.main.governance.repository;

import com.sms.main.governance.entity.Roles;
import com.sms.main.governance.entity.User;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {

    @Query("SELECT u FROM User u WHERE UPPER(COALESCE(u.status, 'ACTIVE')) <> 'DELETED'")
    List<User> findAllNotDeleted();

    @Query("SELECT u FROM User u WHERE UPPER(COALESCE(u.status, 'ACTIVE')) <> 'DELETED'")
    Page<User> findAllNotDeleted(Pageable pageable);

    Optional<User> findByEmail(String email);

    Optional<User> findUserByEmail(String email);

    boolean existsByEmail(String email);
    
    Optional<User> findByUserKey(String userKey);

    Optional<User> findByVerificationToken(String verificationToken);

    Page<User> findByEmailContainingIgnoreCase(String email, Pageable pageable);

        @Query("SELECT u FROM User u WHERE UPPER(COALESCE(u.status, 'ACTIVE')) <> 'DELETED' AND (" +
            "LOWER(u.email) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(COALESCE(u.firstName, '')) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(COALESCE(u.lastName, '')) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(COALESCE(u.fullName, '')) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(CONCAT(COALESCE(u.firstName, ''), CONCAT(' ', COALESCE(u.lastName, '')))) " +
            "LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(CONCAT(COALESCE(u.lastName, ''), CONCAT(' ', COALESCE(u.firstName, '')))) " +
            "LIKE LOWER(CONCAT('%', :query, '%')))")
        Page<User> searchByEmailOrNameIgnoreCase(@Param("query") String query, Pageable pageable);

    Optional<User> findByEmailAndVerifiedTrue(String email);

    List<User> findByRoleInAndStatusIgnoreCase(List<Roles> roles, String status);

    List<User> findByIdInAndRoleInAndStatusIgnoreCase(List<Long> ids, List<Roles> roles, String status);

    // Staff accounts for the Employees HR list: payroll-eligible roles only
    // (never students/guardians), excluding soft-deleted rows. Unlike payroll,
    // INACTIVE rows are kept so resigned/retired employees stay on record.
    @Query("SELECT u FROM User u WHERE u.role IN :roles AND UPPER(COALESCE(u.status, 'ACTIVE')) <> 'DELETED'")
    List<User> findStaffNotDeleted(@Param("roles") List<Roles> roles);

    // Users flagged as employees (isEmployee = true) with an ACTIVE account —
    // the pool shown by the Add Employee picker on employees-list.html.
    @Query("SELECT u FROM User u WHERE u.isEmployee = true AND UPPER(COALESCE(u.status, 'ACTIVE')) = 'ACTIVE'")
    List<User> findActiveFlaggedEmployees();
    
}