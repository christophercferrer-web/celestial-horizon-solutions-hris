package com.sms.main.governance.service;

import com.sms.main.governance.entity.SchoolEvent;
import com.sms.main.governance.repository.SchoolEventRepository;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@SuppressWarnings("null")
public class SchoolEventService {

    private final SchoolEventRepository schoolEventRepository;

    SchoolEventService(SchoolEventRepository schoolEventRepository) {
        this.schoolEventRepository = schoolEventRepository;
    }

    public SchoolEvent saveEvent(SchoolEvent event) {
        return schoolEventRepository.save(event);
    }

    public Page<SchoolEvent> getEvents(String schoolYear, String search, Pageable pageable) {
        boolean hasYear = schoolYear != null && !schoolYear.isBlank();
        boolean hasSearch = search != null && !search.isBlank();

        if (hasYear && hasSearch) {
            return schoolEventRepository.findBySchoolYearAndEventNameContainingIgnoreCase(
                    schoolYear, search, pageable);
        }
        if (hasYear) {
            return schoolEventRepository.findBySchoolYear(schoolYear, pageable);
        }
        if (hasSearch) {
            return schoolEventRepository.findByEventNameContainingIgnoreCase(search, pageable);
        }
        return schoolEventRepository.findAll(pageable);
    }

    public Optional<SchoolEvent> getEventById(Long id) {
        return schoolEventRepository.findById(id);
    }

    public void deleteEvent(Long id) {
        schoolEventRepository.deleteById(id);
    }

    public List<String> getDistinctSchoolYears() {
        return schoolEventRepository.findDistinctSchoolYears();
    }

    public long countBySchoolYear(String schoolYear) {
        return schoolEventRepository.countBySchoolYear(schoolYear);
    }
}
