package com.sms.main.students.repository;

import com.sms.main.students.entity.Student;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByLrn(String lrn);

    Optional<Student> findByLrnAndUserKey(String lrn, String userKey);

    @Query("SELECT s FROM Student s WHERE s.userKey = :userKey AND " +
       "(LOWER(s.firstName) LIKE LOWER(CONCAT('%', :name, '%')) " +
       "OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', :name, '%')))")
    Page<Student> findByUserKeyAndName(@Param("userKey") String userKey,
                                    @Param("name") String name,
                                    Pageable pageable);

    @Query("SELECT s FROM Student s WHERE s.userKey = :userKey AND LOWER(s.level) = LOWER(:level)")
    Page<Student> findByUserKeyAndLevel(@Param("userKey") String userKey,
                                        @Param("level") String level,
                                        Pageable pageable);

    @Query("SELECT s FROM Student s WHERE s.userKey = :userKey AND LOWER(s.level) = LOWER(:level) AND " +
       "(LOWER(s.firstName) LIKE LOWER(CONCAT('%', :name, '%')) " +
       "OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', :name, '%')))")
    Page<Student> findByUserKeyAndLevelAndName(@Param("userKey") String userKey,
                                               @Param("level") String level,
                                               @Param("name") String name,
                                               Pageable pageable);

    Optional<Student> findByStudentNumberAndUserKey(String studentNumber, String userKey);

    Optional<Student> findByStudentNumber(String studentNumber);

    @Query("SELECT s FROM Student s WHERE (LOWER(s.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', :name, '%')))")
    Page<Student> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(@Param("name") String firstName, @Param("name") String lastName, Pageable pageable);

    boolean existsByLrn(String lrn);

    List<Student> findByUserKey(String userKey);
    
    @Query("SELECT DISTINCT s.level FROM Student s WHERE s.userKey = :userKey AND s.status = 'ENROLLED'")
    List<String> findDistinctLevelsByUserKey(@Param("userKey") String userKey);
    
    @Query("SELECT s.studentNumber FROM Student s WHERE s.studentNumber LIKE :prefix% ORDER BY s.studentNumber DESC LIMIT 1")
    String findLastStudentNumber(@Param("prefix") String prefix);
    
    // One query covering every combination the enrollment list can ask for, so adding
    // a school-year filter does not mean a new repository method per branch. Each
    // scope argument is null when it does not apply, which drops that predicate.
    //
    // userKey is the load-bearing one: guardians and students are only ever meant to
    // see their own records, and staff pass null to mean "no ownership scope". Keeping
    // that in a single auditable query is safer than scattering it across branches.
    @Query("SELECT s FROM Student s WHERE (:userKey IS NULL OR s.userKey = :userKey) "
         + "AND (:level IS NULL OR LOWER(s.level) = LOWER(:level)) "
         + "AND (:section IS NULL OR LOWER(s.section) = LOWER(:section)) "
         + "AND (:schoolYear IS NULL OR s.schoolYear = :schoolYear) "
         + "AND (:studentName IS NULL "
         + "     OR LOWER(s.firstName) LIKE LOWER(CONCAT('%', :studentName, '%')) "
         + "     OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', :studentName, '%')))")
    Page<Student> findBySchoolYearFilters(@Param("userKey") String userKey,
                                         @Param("level") String level,
                                         @Param("section") String section,
                                         @Param("studentName") String studentName,
                                         @Param("schoolYear") String schoolYear,
                                         Pageable pageable);

    Page<Student> findByUserKey(String userKey, Pageable pageable);

    Page<Student> findByLevelAndSection(String level, String section, Pageable pageable);

    Page<Student> findByLevelIgnoreCaseAndSectionIgnoreCase(String level, String section, Pageable pageable);

    Page<Student> findByLevelIgnoreCase(String level, Pageable pageable);

    Page<Student> findByLevelAndSectionAndFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            String level, String section, String firstName, String lastName, Pageable pageable);

    @Query("SELECT s FROM Student s WHERE LOWER(s.level) = LOWER(:level) AND " +
       "(LOWER(s.firstName) LIKE LOWER(CONCAT('%', :name, '%')) " +
       "OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', :name, '%')))")
    Page<Student> findByLevelAndName(@Param("level") String level,
                                     @Param("name") String name,
                                     Pageable pageable);
    
}
