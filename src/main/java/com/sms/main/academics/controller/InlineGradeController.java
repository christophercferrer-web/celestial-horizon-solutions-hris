package com.sms.main.academics.controller;

import com.sms.main.academics.entity.InlineGrade;
import com.sms.main.academics.service.InlineGradeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inline-grades")
public class InlineGradeController {

    private final InlineGradeService service;

    public InlineGradeController(InlineGradeService service) {
        this.service = service;
    }

    @PostMapping
    public InlineGrade create(@RequestBody InlineGrade grade) {
        return service.save(grade);
    }

    @GetMapping
    public List<InlineGrade> getAll() {
        return service.findAll();
    }

    @PutMapping("/{id}")
    public InlineGrade update(@PathVariable Long id, @RequestBody InlineGrade updated) {
        return service.update(id, updated);
    }

    @GetMapping("/{id}")
    public InlineGrade getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
    
}