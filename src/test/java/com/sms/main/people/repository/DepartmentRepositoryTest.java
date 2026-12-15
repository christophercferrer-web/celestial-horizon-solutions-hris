package com.sms.main.people.repository;

import com.sms.main.people.entity.Department;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class DepartmentRepositoryTest {

    @Autowired
    private DepartmentRepository repository;

    @Test
    void repositoryIsNotNull() {
        assertNotNull(repository);
    }

    @Test
    void testFindByIsActive() {
        Department active = new Department();
        active.setDeptCode("ACAD");
        active.setDeptName("Academics");
        active.setIsActive(true);
        Department inactive = new Department();
        inactive.setDeptCode("MAINT");
        inactive.setDeptName("Maintenance");
        inactive.setIsActive(false);

        repository.save(active);
        repository.save(inactive);

        List<Department> result = repository.findByIsActive(true, org.springframework.data.domain.PageRequest.of(0, 10)).getContent();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDeptCode()).isEqualTo("ACAD");
    }
}