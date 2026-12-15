package com.sms.main.people.service;

import com.sms.main.academics.entity.Teacher;
import com.sms.main.governance.entity.Roles;
import com.sms.main.governance.entity.User;
import com.sms.main.governance.repository.UserRepository;
import com.sms.main.people.dto.EmployeeDetailsDTO;
import com.sms.main.people.dto.EmployeeSelfUpdateDTO;
import com.sms.main.people.entity.EmployeeDetails;
import com.sms.main.people.repository.EmployeeDetailsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;


class EmployeeDetailsServiceTest {

    private UserRepository userRepository;
    private EmployeeDetailsRepository employeeDetailsRepository;
    private EmployeeDetailsService service;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        employeeDetailsRepository = mock(EmployeeDetailsRepository.class);
        service = new EmployeeDetailsService(userRepository, employeeDetailsRepository);
    }

    private User staffUser(Long id, String lastName) {
        User user = new User();
        user.setId(id);
        user.setFirstName("Jane");
        user.setLastName(lastName);
        user.setRole(Roles.TEACHER);
        user.setStatus("ACTIVE");
        user.setEmployeeNumber("EMP-00" + id);
        user.setIsEmployee(true);
        return user;
    }

    @Test
    void testGetAllEmployeesMergesDetailsAndSortsByLastName() {
        User cruz = staffUser(1L, "Cruz");
        User abad = staffUser(2L, "Abad");
        when(userRepository.findStaffNotDeleted(anyList())).thenReturn(List.of(cruz, abad));

        EmployeeDetails details = new EmployeeDetails();
        details.setUserId(1L);
        details.setSssNumber("12-345678901-2");
        when(employeeDetailsRepository.findAll()).thenReturn(List.of(details));

        List<EmployeeDetailsDTO> result = service.getAllEmployees(null);

        assertEquals(2, result.size());
        assertEquals("Abad", result.get(0).getLastName());
        assertEquals("Cruz", result.get(1).getLastName());
        assertEquals("12-345678901-2", result.get(1).getSssNumber());
        assertNull(result.get(0).getSssNumber());
        assertEquals("Cruz, Jane", result.get(1).getFullName());
    }

    @Test
    void testGetAllEmployeesFiltersBySearch() {
        User cruz = staffUser(1L, "Cruz");
        when(userRepository.findStaffNotDeleted(anyList())).thenReturn(List.of(cruz));
        when(employeeDetailsRepository.findAll()).thenReturn(List.of());

        assertTrue(service.getAllEmployees("nomatch").isEmpty());
        assertEquals(1, service.getAllEmployees("cruz").size());
        assertEquals(1, service.getAllEmployees("EMP-001").size());
    }

    @Test
    void testGetAllEmployeesNoStaffAndNoDetailsIsEmpty() {
        when(userRepository.findStaffNotDeleted(anyList())).thenReturn(List.of());
        when(employeeDetailsRepository.findAll()).thenReturn(List.of());

        assertTrue(service.getAllEmployees(null).isEmpty());
    }

    @Test
    void testGetAllEmployeesIncludesNonStaffUserWithHrRecord() {
        User staff = staffUser(1L, "Cruz");
        when(userRepository.findStaffNotDeleted(anyList())).thenReturn(List.of(staff));

        EmployeeDetails details = new EmployeeDetails();
        details.setUserId(50L);
        when(employeeDetailsRepository.findAll()).thenReturn(List.of(details));

        User contractor = new User();
        contractor.setId(50L);
        contractor.setLastName("Reyes");
        contractor.setStatus("ACTIVE");
        when(userRepository.findAllById(List.of(50L))).thenReturn(List.of(contractor));

        List<EmployeeDetailsDTO> result = service.getAllEmployees(null);

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(dto -> Long.valueOf(50L).equals(dto.getUserId())));
    }

    @Test
    void testGetAddableEmployeesExcludesAlreadyAdded() {
        User active = staffUser(1L, "Cruz");
        when(userRepository.findActiveFlaggedEmployees()).thenReturn(List.of(active));

        EmployeeDetails existing = new EmployeeDetails();
        existing.setUserId(1L);
        when(employeeDetailsRepository.findAll()).thenReturn(List.of(existing));
        assertTrue(service.getAddableEmployees().isEmpty());

        when(employeeDetailsRepository.findAll()).thenReturn(List.of());
        assertEquals(1, service.getAddableEmployees().size());
    }

    @Test
    void testAddEmployeesCreatesBlankRecords() {
        User user = staffUser(3L, "Dela Cruz");
        when(userRepository.findById(3L)).thenReturn(Optional.of(user));
        when(employeeDetailsRepository.findByUserId(3L)).thenReturn(Optional.empty());
        when(employeeDetailsRepository.save(any(EmployeeDetails.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // 3L appears twice (deduplicated), 404L is unknown and skipped.
        List<EmployeeDetailsDTO> added = service.addEmployees(List.of(3L, 3L, 404L));

        assertEquals(1, added.size());
        assertEquals(Long.valueOf(3L), added.get(0).getUserId());
        assertNull(added.get(0).getSssNumber());
        assertNull(added.get(0).getJobTitle());
        verify(employeeDetailsRepository, times(1)).save(any(EmployeeDetails.class));
        verify(userRepository, times(2)).findById(any());
    }

    @Test
    void testAddEmployeesSkipsUsersThatNoLongerQualify() {
        User inactive = staffUser(1L, "Cruz");
        inactive.setStatus("INACTIVE");
        when(userRepository.findById(1L)).thenReturn(Optional.of(inactive));

        User notFlagged = staffUser(2L, "Abad");
        notFlagged.setIsEmployee(false);
        when(userRepository.findById(2L)).thenReturn(Optional.of(notFlagged));

        assertTrue(service.addEmployees(List.of(1L, 2L)).isEmpty());
        verify(employeeDetailsRepository, never()).save(any());
    }

    @Test
    void testUpdateOwnDetailsWritesOnlyWhitelistedFields() {
        User user = staffUser(1L, "Cruz");
        user.setGender("Male");
        user.setPhone("09110000000");
        user.setEmployeeNumber("EMP-001");
        user.setRole(Roles.TEACHER);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        EmployeeDetails existing = new EmployeeDetails();
        existing.setUserId(1L);
        existing.setDepartment("Math");
        existing.setEmploymentStatus("Regular");
        when(employeeDetailsRepository.findByUserId(1L)).thenReturn(Optional.of(existing));
        when(employeeDetailsRepository.save(any(EmployeeDetails.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeSelfUpdateDTO incoming = new EmployeeSelfUpdateDTO();
        incoming.setPhone(" 09170000000 ");
        incoming.setGender("Female");
        incoming.setSssNumber("12-345678901-2");
        incoming.setDateOfBirth("1990-05-01");

        EmployeeDetailsDTO result = service.updateOwnDetails(1L, incoming);

        assertNotNull(result);
        assertEquals("09170000000", user.getPhone());
        assertEquals("Female", user.getGender());
        // Never reachable through self-service: role and employee number stay.
        assertEquals(Roles.TEACHER, user.getRole());
        assertEquals("EMP-001", user.getEmployeeNumber());
        // Whitelisted HR fields are written (trimmed); admin-only fields stay.
        assertEquals("12-345678901-2", existing.getSssNumber());
        assertEquals("1990-05-01", existing.getDateOfBirth());
        assertEquals("Math", existing.getDepartment());
        assertEquals("Regular", existing.getEmploymentStatus());
        assertEquals("Math", result.getDepartment());
    }

    @Test
    void testUpdateOwnDetailsBlankClearsUsersColumn() {
        User user = staffUser(1L, "Cruz");
        user.setPhone("09110000000");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(employeeDetailsRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(employeeDetailsRepository.save(any(EmployeeDetails.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeSelfUpdateDTO incoming = new EmployeeSelfUpdateDTO();
        incoming.setPhone("   ");

        EmployeeDetailsDTO result = service.updateOwnDetails(1L, incoming);

        assertNotNull(result);
        assertNull(user.getPhone());
        assertNull(result.getPhone());
    }

    @Test
    void testUpdateOwnDetailsRejectsNonEmployees() {
        User inactive = staffUser(1L, "Cruz");
        inactive.setStatus("INACTIVE");
        User unflagged = staffUser(2L, "Abad");
        unflagged.setIsEmployee(false);
        User deleted = staffUser(3L, "Reyes");
        deleted.setStatus("DELETED");
        when(userRepository.findById(1L)).thenReturn(Optional.of(inactive));
        when(userRepository.findById(2L)).thenReturn(Optional.of(unflagged));
        when(userRepository.findById(3L)).thenReturn(Optional.of(deleted));
        when(userRepository.findById(4L)).thenReturn(Optional.empty());

        EmployeeSelfUpdateDTO incoming = new EmployeeSelfUpdateDTO();
        incoming.setPhone("09170000000");

        assertNull(service.updateOwnDetails(1L, incoming));
        assertNull(service.updateOwnDetails(2L, incoming));
        assertNull(service.updateOwnDetails(3L, incoming));
        assertNull(service.updateOwnDetails(4L, incoming));
        assertNull(service.updateOwnDetails(null, incoming));
        assertNull(service.updateOwnDetails(1L, null));
        verify(employeeDetailsRepository, never()).save(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void testGetEmployeeReturnsEmptyWhenUserMissing() {
        when(userRepository.findById(9L)).thenReturn(Optional.empty());

        assertTrue(service.getEmployee(9L).isEmpty());
    }

    @Test
    void testGetEmployeeReturnsEmptyWhenDeleted() {
        User deleted = staffUser(1L, "Cruz");
        deleted.setStatus("DELETED");
        when(userRepository.findById(1L)).thenReturn(Optional.of(deleted));

        assertTrue(service.getEmployee(1L).isEmpty());
    }

    @Test
    void testUpsertCreatesRecordForNewUser() {
        User user = staffUser(1L, "Cruz");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(employeeDetailsRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(employeeDetailsRepository.save(any(EmployeeDetails.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeDetails incoming = new EmployeeDetails();
        incoming.setSssNumber(" 12-345 ");
        incoming.setJobTitle("Teacher");

        Optional<EmployeeDetailsDTO> result = service.upsertDetails(1L, incoming);

        assertTrue(result.isPresent());
        ArgumentCaptor<EmployeeDetails> captor = ArgumentCaptor.forClass(EmployeeDetails.class);
        verify(employeeDetailsRepository).save(captor.capture());
        assertEquals(Long.valueOf(1L), captor.getValue().getUserId());
        assertEquals("12-345", captor.getValue().getSssNumber());
        assertEquals("Teacher", captor.getValue().getJobTitle());
        assertNotNull(captor.getValue().getCreatedDate());
        assertEquals("EMP-001", result.get().getEmployeeNumber());
    }

    @Test
    void testUpsertUpdatesExistingRecordAndBlanksToNull() {
        User user = staffUser(1L, "Cruz");
        EmployeeDetails existing = new EmployeeDetails();
        existing.setUserId(1L);
        existing.setSssNumber("OLD-111");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(employeeDetailsRepository.findByUserId(1L)).thenReturn(Optional.of(existing));
        when(employeeDetailsRepository.save(any(EmployeeDetails.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeDetails incoming = new EmployeeDetails();
        incoming.setSssNumber("   ");
        incoming.setBiometricId("RF-99");

        Optional<EmployeeDetailsDTO> result = service.upsertDetails(1L, incoming);

        assertTrue(result.isPresent());
        assertNull(existing.getSssNumber());
        assertEquals("RF-99", existing.getBiometricId());
        assertNotNull(existing.getUpdatedDate());
        assertEquals("RF-99", result.get().getBiometricId());
    }

    @Test
    void testUpsertUnknownUserReturnsEmpty() {
        when(userRepository.findById(404L)).thenReturn(Optional.empty());

        assertTrue(service.upsertDetails(404L, new EmployeeDetails()).isEmpty());
        verify(employeeDetailsRepository, never()).save(any());
    }

    @Test
    void testGetEmployeesPaginatesCorrectly() {
        when(userRepository.findStaffNotDeleted(anyList())).thenReturn(List.of());
        when(employeeDetailsRepository.findAll()).thenReturn(List.of());

        Page<EmployeeDetailsDTO> page = service.getEmployees(PageRequest.of(0, 10), null);

        assertTrue(page.isEmpty());
        assertEquals(0, page.getTotalElements());
        assertEquals(0, page.getTotalPages());
        assertTrue(page.getContent().isEmpty());
    }

    @Test
    void testGetEmployeesReturnsPaginatedContent() {
        User cruz = staffUser(1L, "Cruz");
        User abad = staffUser(2L, "Abad");
        User diaz = staffUser(3L, "Diaz");
        when(userRepository.findStaffNotDeleted(anyList())).thenReturn(List.of(cruz, abad, diaz));
        when(employeeDetailsRepository.findAll()).thenReturn(List.of());

        Page<EmployeeDetailsDTO> page = service.getEmployees(PageRequest.of(1, 2), null);

        assertFalse(page.isEmpty());
        assertEquals(3, page.getTotalElements());
        assertEquals(2, page.getTotalPages());
        assertEquals(1, page.getNumber());
        assertEquals(2, page.getSize());
        assertEquals(1, page.getContent().size());
        assertEquals("Diaz", page.getContent().get(0).getLastName());
    }

}
