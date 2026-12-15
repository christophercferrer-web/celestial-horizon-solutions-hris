package com.sms.main.academics.controller;

import com.sms.main.academics.entity.InlineGrade;
import com.sms.main.academics.service.InlineGradeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inline-grade")
public class InlineGradeQuarterController {

    private final InlineGradeService service;

    public InlineGradeQuarterController(InlineGradeService service) {
        this.service = service;
    }

    @GetMapping("/{quarterId}")
    public InlineGrade getByQuarterId(
            @PathVariable Long quarterId,
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String section,
            @RequestParam(required = false) Long teacherId
    ) {
        return service.getByQuarterId(quarterId, subjectId, level, section, teacherId);
    }

    @PutMapping("/{quarterId}")
    public InlineGrade updateByQuarterId(@PathVariable Long quarterId, @RequestBody InlineGrade updated) {
        return service.upsertByQuarterId(quarterId, updated);
    }
}
