package com.sms.main.governance.controller;

import com.sms.main.governance.entity.SchoolEvent;
import com.sms.main.governance.service.SchoolEventService;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/events")
public class SchoolEventController {

    // Only ADMIN, REGISTRAR, PRINCIPAL, FINANCE, and ACCOUNTANT can create, edit, or
    // delete events. Reads stay open to any signed-in user so the
    // calendar-style list is visible school-wide.
    private static final Set<String> EVENT_WRITE_ROLES = Set.of("ADMIN", "REGISTRAR", "FINANCE", "ACCOUNTANT", "PRINCIPAL");

    private final SchoolEventService schoolEventService;

    SchoolEventController(SchoolEventService schoolEventService) {
        this.schoolEventService = schoolEventService;
    }

    private void requireWriteAccess(HttpSession session) {
        String userKey = (String) session.getAttribute("userKey");
        String role = (String) session.getAttribute("role");
        if (userKey == null || role == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not logged in");
        }
        if (!EVENT_WRITE_ROLES.contains(role.trim().toUpperCase(Locale.ROOT))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only ADMIN, REGISTRAR, FINANCE, PRINICIPAL, and ACCOUNTANT can manage events");
        }
    }

    @PostMapping
    public SchoolEvent createEvent(@RequestBody SchoolEvent event, HttpSession session) {
        requireWriteAccess(session);
        return schoolEventService.saveEvent(event);
    }

    @GetMapping
    public Page<SchoolEvent> getEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String schoolYear,
            @RequestParam(required = false) String search) {
        return schoolEventService.getEvents(schoolYear, search, PageRequest.of(page, size));
    }

    @GetMapping("/school-years")
    public List<String> getSchoolYears() {
        return schoolEventService.getDistinctSchoolYears();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SchoolEvent> getEventById(@PathVariable Long id) {
        Optional<SchoolEvent> event = schoolEventService.getEventById(id);
        return event.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<SchoolEvent> updateEvent(@PathVariable Long id, @RequestBody SchoolEvent event, HttpSession session) {
        requireWriteAccess(session);
        return schoolEventService.getEventById(id)
                .map(existing -> {
                    event.setId(id);
                    return ResponseEntity.ok(schoolEventService.saveEvent(event));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteEvent(@PathVariable Long id, HttpSession session) {
        requireWriteAccess(session);
        Map<String, Object> response = new HashMap<>();
        if (schoolEventService.getEventById(id).isEmpty()) {
            response.put("success", false);
            response.put("message", "Event not found");
            return ResponseEntity.status(404).body(response);
        }
        schoolEventService.deleteEvent(id);
        response.put("success", true);
        response.put("message", "Event deleted");
        return ResponseEntity.ok(response);
    }
}

