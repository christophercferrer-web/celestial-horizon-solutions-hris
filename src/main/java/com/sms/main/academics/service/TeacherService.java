package com.sms.main.academics.service;

import com.sms.main.academics.dto.TeacherWithUserDTO;
import com.sms.main.academics.entity.Teacher;
import com.sms.main.academics.repository.TeacherRepository;
import com.sms.main.governance.entity.User;
import com.sms.main.governance.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@SuppressWarnings("null")
public class TeacherService {

    private final TeacherRepository teacherRepository;

    private final UserRepository userRepository;

    TeacherService(TeacherRepository teacherRepository, UserRepository userRepository) {
        this.teacherRepository = teacherRepository;
        this.userRepository = userRepository;
    }

    public Teacher saveTeacher(Teacher teacher) {
        return teacherRepository.save(teacher);
    }

    public Page<Teacher> getAllTeachers(Pageable pageable) {
        return teacherRepository.findAll(pageable);
    }

    public Page<TeacherWithUserDTO> getAllTeachersWithUser(Pageable pageable) {
        Page<Teacher> teachersPage = teacherRepository.findAll(pageable);

        return teachersPage.map(teacher -> {
            User user = userRepository.findById(teacher.getUserId())
                    .orElse(new User()); // fallback if user not found
            return new TeacherWithUserDTO(teacher, user);
        });
    }

    public Optional<Teacher> getTeacherById(Long id) {
        return teacherRepository.findById(id);
    }

    public Optional<Teacher> getTeacherByUserId(Long userId) {
        return teacherRepository.findByUserId(userId);
    }

    public void deleteTeacher(Long id) {
        teacherRepository.deleteById(id);
    }

    public Optional<Teacher> addTeacherIfVerified(String email, Teacher teacherDetails) {
        return userRepository.findByEmailAndVerifiedTrue(email)
                .map(user -> {
                    // Check if teacher already exists for this user
                    if (teacherRepository.findByUserId(user.getId()).isPresent()) {
                        throw new IllegalStateException("Teacher record already exists for this user");
                    }

                    Teacher teacher = new Teacher();
                    teacher.setUserId(user.getId());
                    teacher.setEmployeeNumber(teacherDetails.getEmployeeNumber());
                    teacher.setStatus(teacherDetails.getStatus());
                    teacher.setAdvisoryLevel(teacherDetails.getAdvisoryLevel());
                    teacher.setAdvisorySection(teacherDetails.getAdvisorySection());

                    return teacherRepository.save(teacher);
                });
    }

    public Map<String, Object> getUserAndTeachersByEmail(String email, Pageable pageable) {
        return userRepository.findByEmail(email)
                .map(user -> {
                    Page<Teacher> teachersPage = teacherRepository.findAllByUserId(user.getId(), pageable);

                    Map<String, Object> result = new HashMap<>();
                    result.put("email", user.getEmail());
                    result.put("firstName", user.getFirstName());
                    result.put("lastName", user.getLastName());
                    result.put("gender", user.getGender());
                    result.put("teachers", teachersPage.getContent());
                    result.put("page", teachersPage.getNumber());
                    result.put("size", teachersPage.getSize());
                    result.put("totalElements", teachersPage.getTotalElements());
                    result.put("totalPages", teachersPage.getTotalPages());

                    return result;
                })
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

}