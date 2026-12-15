package com.sms.main.academics.controller;

import com.sms.main.academics.entity.CharacterTraits;
import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.Quarter;
import com.sms.main.academics.service.CharacterTraitsService;
import com.sms.main.shared.entity.Section;
import com.sms.main.students.entity.Student;
import com.sms.main.students.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/traits")
public class CharacterTraitsController {

    private final CharacterTraitsService service;
    private final StudentRepository studentRepository;

    public CharacterTraitsController(CharacterTraitsService service, StudentRepository studentRepository) {
        this.service = service;
        this.studentRepository = studentRepository;
    }

    // ✅ CREATE
    @PostMapping
    public CharacterTraits createTraitsWithStudentInfo(@RequestBody CharacterTraits traits) {
        Student student = studentRepository.findByStudentNumber(traits.getStudentNumber())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        traits.setStudentName(student.getLastName() + ", " + student.getFirstName());
        traits.setGender(student.getGender());

        return service.saveTraits(traits);
    }

    // 📖 READ ALL
    @GetMapping
    public Page<CharacterTraits> getAllTraits(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) Level level,
            @RequestParam(required = false) Section section,
            @RequestParam(required = false) Quarter quarter,
            HttpSession session) {

        String role = (String) session.getAttribute("role");
        PageRequest pageable = PageRequest.of(page, size);

        if (role == null) {
            throw new RuntimeException("Unauthorized");
        }

        switch (role.toUpperCase()) {
            case "ADMIN":
            case "REGISTRAR":
                // If full teacher-scope params are provided, use the scoped query.
                if (teacherId != null && level != null && section != null) {
                    if (quarter != null) {
                        return service.getTraitsByTeacherAndFiltersAndQuarter(teacherId, level, section, quarter, pageable);
                    }
                    return service.getTraitsByTeacherAndFilters(teacherId, level, section, pageable);
                }
                if (quarter != null) {
                    return service.getTraitsByQuarter(quarter, pageable);
                }
                // Otherwise, return all traits.
                return service.getAllTraits(pageable);

            case "TEACHER":
                // Teachers see only their own traits, filtered by advisory or params
                if (quarter != null) {
                    return service.getTraitsByTeacherAndFiltersAndQuarter(teacherId, level, section, quarter, pageable);
                }
                return service.getTraitsByTeacherAndFilters(teacherId, level, section, pageable);

            default:
                // Other roles: return empty page
                return Page.empty(pageable);
        }
    }

    // 📖 READ ONE
    @GetMapping("/{id}")
    public CharacterTraits getTraitsById(@PathVariable Long id) {
        return service.getTraitsById(id);
    }

    @GetMapping("/student/{studentNumber}")
    public Page<CharacterTraits> getTraitsByStudentNumber(
            @PathVariable String studentNumber,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size,
            @RequestParam(required = false) String schoolYear) {
        return service.getTraitsByStudentNumberAndSchoolYear(
                studentNumber, schoolYear, PageRequest.of(page, size));
    }

    // ✏️ UPDATE
    @PutMapping("/{id}")
    public CharacterTraits updateTraits(@PathVariable Long id, @RequestBody CharacterTraits updatedTraits) {
        CharacterTraits existing = service.getTraitsById(id);

        if (updatedTraits.getTraits1() != null) {
            existing.setTraits1(updatedTraits.getTraits1());
        }
        if (updatedTraits.getTraits2() != null) {
            existing.setTraits2(updatedTraits.getTraits2());
        }
        if (updatedTraits.getTraits3() != null) {
            existing.setTraits3(updatedTraits.getTraits3());
        }
        if (updatedTraits.getTraits4() != null) {
            existing.setTraits4(updatedTraits.getTraits4());
        }
        if (updatedTraits.getQuarter() != null) {
            existing.setQuarter(updatedTraits.getQuarter());
        }

        return service.saveTraits(existing);
    }

    // 🗑 DELETE
    @DeleteMapping("/{id}")
    public void deleteTraits(@PathVariable Long id) {
        service.deleteTraits(id);
    }
    
}