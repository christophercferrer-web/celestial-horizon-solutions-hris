package com.sms.main.students.controller;

import com.sms.main.academics.entity.Grade;
import com.sms.main.academics.entity.Teacher;
import com.sms.main.academics.service.TeacherService;
import com.sms.main.students.dto.StudentQuarterDTO;
import com.sms.main.students.entity.EnrollmentStatus;
import com.sms.main.students.entity.Student;
import com.sms.main.students.service.StudentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
@AutoConfigureMockMvc(addFilters = false)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private StudentService studentService;

    @MockBean
    private TeacherService teacherService;

    private Student sample;

    @BeforeEach
    void setUp() {
        sample = new Student();
        sample.setId(1L);
        sample.setLrn("LRN001");
        sample.setFirstName("Alice");
        sample.setLastName("Smith");
        sample.setLevel("Grade 1");
        sample.setStatus(EnrollmentStatus.CREATED);
    }

    @Test
    void testGetStudentsAdminScopedToSchoolYear() throws Exception {
        Page<Student> page = new PageImpl<>(List.of(sample), PageRequest.of(0, 10), 1);
        when(studentService.getStudentsBySchoolYear(
                isNull(), isNull(), isNull(), isNull(), eq("2026-2027"), any()))
                .thenReturn(page);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userKey", "admin-user");
        session.setAttribute("role", "ADMIN");

        mockMvc.perform(get("/api/students/enrollment?page=0&size=10&schoolYear=2026-2027")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].lrn").value("LRN001"));

        // Staff are unscoped, so the userKey argument must stay null.
        verify(studentService).getStudentsBySchoolYear(
                isNull(), isNull(), isNull(), isNull(), eq("2026-2027"), any());
    }

    /**
     * The school-year filter must never widen what a guardian can see. They stay
     * pinned to their own userKey; only the year narrows the result.
     */
    @Test
    void testGetStudentsGuardianScopedToSchoolYearKeepsOwnRecordsOnly() throws Exception {
        Page<Student> page = new PageImpl<>(List.of(sample), PageRequest.of(0, 10), 1);
        when(studentService.getStudentsBySchoolYear(
                eq("user456"), isNull(), isNull(), isNull(), eq("2027-2028"), any()))
                .thenReturn(page);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userKey", "user456");

        mockMvc.perform(get("/api/students/enrollment?schoolYear=2027-2028").session(session))
                .andExpect(status().isOk());

        verify(studentService).getStudentsBySchoolYear(
                eq("user456"), isNull(), isNull(), isNull(), eq("2027-2028"), any());
        verify(studentService, never()).getStudentsBySchoolYear(
                isNull(), any(), any(), any(), any(), any());
    }

    /**
     * Teachers stay confined to their advisory class. Preschool and Kindergarten have
     * no sections, so the section argument is dropped exactly as the unfiltered path does.
     */
    @Test
    void testGetStudentsTeacherScopedToSchoolYearUsesAdvisoryClass() throws Exception {
        Teacher teacher = new Teacher();
        teacher.setId(50L);
        teacher.setAdvisoryLevel("Preschool");
        teacher.setAdvisorySection("RAINBOW");

        when(teacherService.getTeacherByUserId(88L)).thenReturn(Optional.of(teacher));
        when(studentService.getStudentsBySchoolYear(
                isNull(), eq("Preschool"), isNull(), isNull(), eq("2026-2027"), any()))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userKey", "teacher-key");
        session.setAttribute("role", "TEACHER");
        session.setAttribute("userId", 88L);

        mockMvc.perform(get("/api/students/enrollment?schoolYear=2026-2027").session(session))
                .andExpect(status().isOk());

        verify(studentService).getStudentsBySchoolYear(
                isNull(), eq("Preschool"), isNull(), isNull(), eq("2026-2027"), any());
    }

    @Test
    void testGetStudentsAdmin() throws Exception {
        Page<Student> page = new PageImpl<>(List.of(sample), PageRequest.of(0, 10), 1);
        when(studentService.getAllStudents(any())).thenReturn(page);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userKey", "admin-user");
        session.setAttribute("role", "ADMIN");

        mockMvc.perform(get("/api/students/enrollment?page=0&size=10").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].lrn").value("LRN001"));
    }

    @Test
    void testGetStudentsSecretary() throws Exception {
        Page<Student> page = new PageImpl<>(List.of(sample), PageRequest.of(0, 10), 1);
        when(studentService.getAllStudents(any())).thenReturn(page);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userKey", "secretary-user");
        session.setAttribute("role", "SECRETARY");

        mockMvc.perform(get("/api/students/enrollment?page=0&size=10").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].lrn").value("LRN001"));

        verify(studentService).getAllStudents(any());
        verify(studentService, never()).getStudentsByUserKey(any(), any());
    }

    @Test
    void testGetStudentsSecretaryWithSchoolYear() throws Exception {
        Page<Student> page = new PageImpl<>(List.of(sample), PageRequest.of(0, 10), 1);
        when(studentService.getStudentsBySchoolYear(
                isNull(), eq("Preschool"), isNull(), isNull(), eq("2026-2027"), any()))
                .thenReturn(page);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userKey", "secretary-user");
        session.setAttribute("role", "SECRETARY");

        mockMvc.perform(get("/api/students/enrollment?page=0&size=10&level=Preschool&schoolYear=2026-2027").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].lrn").value("LRN001"));

        verify(studentService).getStudentsBySchoolYear(
                isNull(), eq("Preschool"), isNull(), isNull(), eq("2026-2027"), any());
        verify(studentService, never()).getStudentsByUserKey(any(), any());
    }

    @Test
    void testGetStudentsGuidance() throws Exception {
        Page<Student> page = new PageImpl<>(List.of(sample), PageRequest.of(0, 10), 1);
        when(studentService.getAllStudents(any())).thenReturn(page);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userKey", "guidance-user");
        session.setAttribute("role", "GUIDANCE");

        mockMvc.perform(get("/api/students/enrollment?page=0&size=10").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].lrn").value("LRN001"));

        verify(studentService).getAllStudents(any());
        verify(studentService, never()).getStudentsByUserKey(any(), any());
    }

    @Test
    void testGetStudentsGuidanceWithSchoolYear() throws Exception {
        Page<Student> page = new PageImpl<>(List.of(sample), PageRequest.of(0, 10), 1);
        when(studentService.getStudentsBySchoolYear(
                isNull(), isNull(), isNull(), isNull(), eq("2026-2027"), any()))
                .thenReturn(page);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userKey", "guidance-user");
        session.setAttribute("role", "GUIDANCE");

        mockMvc.perform(get("/api/students/enrollment?page=0&size=10&schoolYear=2026-2027").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].lrn").value("LRN001"));

        verify(studentService).getStudentsBySchoolYear(
                isNull(), isNull(), isNull(), isNull(), eq("2026-2027"), any());
        verify(studentService, never()).getStudentsByUserKey(any(), any());
    }



        @Test
        void testGetStudentsLibrarian() throws Exception {
                Page<Student> page = new PageImpl<>(List.of(sample), PageRequest.of(0, 10), 1);
                when(studentService.getAllStudents(any())).thenReturn(page);

                MockHttpSession session = new MockHttpSession();
                session.setAttribute("userKey", "librarian-user");
                session.setAttribute("role", "LIBRARIAN");

                mockMvc.perform(get("/api/students/enrollment?page=0&size=10").session(session))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.content[0].lrn").value("LRN001"));

                verify(studentService).getAllStudents(any());
                verify(studentService, never()).getStudentsByUserKey(any(), any());
        }

    @Test
    void testGetStudentsGuardian() throws Exception {
        Page<Student> page = new PageImpl<>(List.of(sample), PageRequest.of(0, 10), 1);
        when(studentService.getStudentsByUserKey(eq("user456"), any())).thenReturn(page);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userKey", "user456");

        mockMvc.perform(get("/api/students/enrollment?page=0&size=10").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].lrn").value("LRN001"));
    }

    @Test
    void testGetStudentsTeacher() throws Exception {
        Teacher teacher = new Teacher();
        teacher.setId(50L);
        teacher.setAdvisoryLevel("Preschool");
        teacher.setAdvisorySection("RAINBOW");

        Student s = new Student();
        s.setId(3L);
        s.setStudentNumber("SN-3");

        when(teacherService.getTeacherByUserId(88L)).thenReturn(Optional.of(teacher));
        when(studentService.getStudentsByLevel(eq("Preschool"), any())).thenReturn(new PageImpl<>(List.of(s), PageRequest.of(0,10),1));

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userKey", "teacher-key");
        session.setAttribute("role", "TEACHER");
        session.setAttribute("userId", 88L);

        mockMvc.perform(get("/api/students/enrollment").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].studentNumber").value("SN-3"));

        verify(studentService).getStudentsByLevel(eq("Preschool"), any());
    }

    @Test
    void testActivateStudent() throws Exception {
        Student activated = new Student();
        activated.setId(1L);
        activated.setLrn("LRN001");
        activated.setFirstName("Alice");
        activated.setLastName("Smith");
        activated.setStatus(EnrollmentStatus.ENROLLED);

        when(studentService.activateStudent(1L)).thenReturn(activated);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userKey", "admin-user");

        mockMvc.perform(put("/api/students/1/activate").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENROLLED"));
    }

    @Test
    void testDeactivateStudent() throws Exception {
        Student deactivated = new Student();
        deactivated.setId(2L);
        deactivated.setLrn("LRN002");
        deactivated.setStatus(EnrollmentStatus.DROPPED);

        when(studentService.deactivateStudent(2L)).thenReturn(deactivated);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userKey", "admin-user");

        mockMvc.perform(put("/api/students/2/deactivate").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DROPPED"));
    }

    @Test
    void testPatchQuarters() throws Exception {
        StudentQuarterDTO dto = new StudentQuarterDTO();
        dto.setEnableQ1(true);
        dto.setEnableQ2(false);

        Student updated = new Student();
        updated.setId(7L);

        when(studentService.updateQuarters(eq(7L), any(StudentQuarterDTO.class))).thenReturn(updated);

        mockMvc.perform(patch("/api/students/7/quarters")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7));

        verify(studentService).updateQuarters(eq(7L), any(StudentQuarterDTO.class));
    }

    @Test
    void testGetStudentLRNs() throws Exception {
        when(studentService.getStudentsByUserKey("user123")).thenReturn(List.of(sample));

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userKey", "user123");

        mockMvc.perform(get("/api/students/lrn").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("LRN001"));
    }

    @Test
    void testGetStudentNumbers() throws Exception {
        Student s1 = new Student();
        s1.setStudentNumber("SN1");
        when(studentService.getStudentsByUserKey("uk")).thenReturn(List.of(s1));

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userKey", "uk");
        session.setAttribute("role", "GUARDIAN");

        mockMvc.perform(get("/api/students/student-numbers").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("SN1"));
    }

        @Test
        void testNurseGetsAllStudentNumbers() throws Exception {
                Student student = new Student();
                student.setStudentNumber("SN-NURSE");
                when(studentService.getAllStudents()).thenReturn(List.of(student));

                MockHttpSession session = new MockHttpSession();
                session.setAttribute("userKey", "nurse-key");
                session.setAttribute("role", "NURSE");

                mockMvc.perform(get("/api/students/student-numbers").session(session))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0]").value("SN-NURSE"));

                verify(studentService).getAllStudents();
                verify(studentService, never()).getStudentsByUserKey("nurse-key");
        }

        @Test
        void testNurseGetsStudentNameByNumber() throws Exception {
                when(studentService.getStudentNameByNumber("SN-NURSE")).thenReturn("Nurse Student");

                MockHttpSession session = new MockHttpSession();
                session.setAttribute("userKey", "nurse-key");
                session.setAttribute("role", "NURSE");

                mockMvc.perform(get("/api/students/SN-NURSE/name").session(session))
                                .andExpect(status().isOk())
                                .andExpect(content().string("Nurse Student"));

                verify(studentService).getStudentNameByNumber("SN-NURSE");
                verify(studentService, never()).getStudentNameByNumber("SN-NURSE", "nurse-key");
        }

        @Test
        void testStaffGetsFullStudentDirectory() throws Exception {
                Student student = new Student();
                student.setStudentNumber("SN-STAFF");
                when(studentService.getAllStudents()).thenReturn(List.of(student));
                when(studentService.getStudentNameByNumber("SN-STAFF")).thenReturn("Staff Student");

                MockHttpSession session = new MockHttpSession();
                session.setAttribute("userKey", "staff-key");
                session.setAttribute("role", "STAFF");

                mockMvc.perform(get("/api/students/student-numbers").session(session))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0]").value("SN-STAFF"));
                mockMvc.perform(get("/api/students/SN-STAFF/name").session(session))
                                .andExpect(status().isOk())
                                .andExpect(content().string("Staff Student"));
        }

    @Test
    void testGetStudentNameByNumber_AdminAndGuardian() throws Exception {
        when(studentService.getStudentNameByNumber("SNUM")).thenReturn("Admin Name");
        when(studentService.getStudentNameByNumber(eq("SNUM2"), eq("ukx"))).thenReturn("Guardian Name");

        MockHttpSession admin = new MockHttpSession();
        admin.setAttribute("userKey", "adm");
        admin.setAttribute("role", "ADMIN");

        mockMvc.perform(get("/api/students/SNUM/name").session(admin))
                .andExpect(status().isOk())
                .andExpect(content().string("Admin Name"));

        MockHttpSession guardian = new MockHttpSession();
        guardian.setAttribute("userKey", "ukx");
        guardian.setAttribute("role", "GUARDIAN");

        mockMvc.perform(get("/api/students/SNUM2/name").session(guardian))
                .andExpect(status().isOk())
                .andExpect(content().string("Guardian Name"));
    }

    @Test
    void testGetStudentDetailsByNumber_AdminAndGuardian() throws Exception {
        Student adminStudent = new Student();
        adminStudent.setFirstName("Alice");
        adminStudent.setLastName("Smith");
        adminStudent.setLevel("Grade 1");
        adminStudent.setSection("COLLINS");
        Student guardianStudent = new Student();
        guardianStudent.setFirstName("Bob");
        guardianStudent.setLastName("Jones");
        guardianStudent.setLevel("Grade 2");
        when(studentService.getStudentProfileByStudentNumber("SNUM")).thenReturn(adminStudent);
        when(studentService.getStudentProfileByStudentNumber("SNUM2", "ukx")).thenReturn(guardianStudent);

        MockHttpSession admin = new MockHttpSession();
        admin.setAttribute("userKey", "adm");
        admin.setAttribute("role", "ADMIN");

        mockMvc.perform(get("/api/students/SNUM/details").session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice Smith"))
                .andExpect(jsonPath("$.level").value("Grade 1"))
                .andExpect(jsonPath("$.section").value("COLLINS"));

        MockHttpSession guardian = new MockHttpSession();
        guardian.setAttribute("userKey", "ukx");
        guardian.setAttribute("role", "GUARDIAN");

        mockMvc.perform(get("/api/students/SNUM2/details").session(guardian))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Bob Jones"))
                .andExpect(jsonPath("$.level").value("Grade 2"));
    }

    @Test
    void testGetStudentNameByLrn_AdminAndGuardian() throws Exception {
        when(studentService.getStudentNameByLrn("LRN1")).thenReturn("Name1");
        when(studentService.getStudentNameByLrn(eq("LRN2"), eq("uky"))).thenReturn("Name2");

        MockHttpSession admin = new MockHttpSession();
        admin.setAttribute("userKey", "adm");
        admin.setAttribute("role", "ADMIN");

        mockMvc.perform(get("/api/students/lrn/LRN1/name").session(admin))
                .andExpect(status().isOk())
                .andExpect(content().string("Name1"));

        MockHttpSession guardian = new MockHttpSession();
        guardian.setAttribute("userKey", "uky");
        guardian.setAttribute("role", "GUARDIAN");

        mockMvc.perform(get("/api/students/lrn/LRN2/name").session(guardian))
                .andExpect(status().isOk())
                .andExpect(content().string("Name2"));
    }

    @Test
    void testGetStudentDetailsByLrn_AdminAndGuardian() throws Exception {
        Student adminStudent = new Student();
        adminStudent.setFirstName("Alice");
        adminStudent.setLastName("Smith");
        adminStudent.setLevel("Grade 1");
        adminStudent.setSection("COLLINS");
        Student guardianStudent = new Student();
        guardianStudent.setFirstName("Bob");
        guardianStudent.setLastName("Jones");
        guardianStudent.setLevel("Grade 2");
        when(studentService.getStudentByLrn("LRN1")).thenReturn(adminStudent);
        when(studentService.getStudentByLrn("LRN2", "uky")).thenReturn(guardianStudent);

        MockHttpSession admin = new MockHttpSession();
        admin.setAttribute("userKey", "adm");
        admin.setAttribute("role", "ADMIN");

        mockMvc.perform(get("/api/students/lrn/LRN1/details").session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice Smith"))
                .andExpect(jsonPath("$.level").value("Grade 1"))
                .andExpect(jsonPath("$.section").value("COLLINS"));

        MockHttpSession guardian = new MockHttpSession();
        guardian.setAttribute("userKey", "uky");
        guardian.setAttribute("role", "GUARDIAN");

        mockMvc.perform(get("/api/students/lrn/LRN2/details").session(guardian))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Bob Jones"))
                .andExpect(jsonPath("$.level").value("Grade 2"));
    }

    @Test
    void testGetStudentProfileAndUpdate() throws Exception {
        Student profile = new Student();
        profile.setStudentNumber("SNPROF");
        profile.setFirstName("PName");

        when(studentService.getStudentProfileByStudentNumber(eq("SNPROF"))).thenReturn(profile);
        when(studentService.getStudentProfileByStudentNumber(eq("SNPROF"), eq("ukx"))).thenReturn(profile);

        MockHttpSession admin = new MockHttpSession();
        admin.setAttribute("userKey", "adm");
        admin.setAttribute("role", "ADMIN");

        mockMvc.perform(get("/api/students/profile/SNPROF").session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentNumber").value("SNPROF"));

        Student updated = new Student();
        updated.setFirstName("NewName");

        when(studentService.updateStudentProfile(eq("SNPROF"), any(Student.class))).thenReturn(updated);
        when(studentService.updateStudentProfile(eq("SNPROF"), any(Student.class), eq("ukx"))).thenReturn(updated);

        mockMvc.perform(put("/api/students/profile/SNPROF")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updated))
                .session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("NewName"));
    }

    @Test
    void testSecretaryCanReadAndUpdateAnyStudentProfile() throws Exception {
        Student profile = new Student();
        profile.setStudentNumber("SN-SECRETARY");
        profile.setFirstName("Secretary View");
        when(studentService.getStudentProfileByStudentNumber("SN-SECRETARY")).thenReturn(profile);

        Student updated = new Student();
        updated.setFirstName("Secretary Updated");
        when(studentService.updateStudentProfile(eq("SN-SECRETARY"), any(Student.class))).thenReturn(updated);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userKey", "secretary-user");
        session.setAttribute("role", "SECRETARY");

        mockMvc.perform(get("/api/students/profile/SN-SECRETARY").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentNumber").value("SN-SECRETARY"))
                .andExpect(jsonPath("$.firstName").value("Secretary View"));

        mockMvc.perform(put("/api/students/profile/SN-SECRETARY")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated))
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Secretary Updated"));

        verify(studentService).getStudentProfileByStudentNumber("SN-SECRETARY");
        verify(studentService, never()).getStudentProfileByStudentNumber("SN-SECRETARY", "secretary-user");
        verify(studentService).updateStudentProfile(eq("SN-SECRETARY"), any(Student.class));
        verify(studentService, never()).updateStudentProfile(
                eq("SN-SECRETARY"), any(Student.class), eq("secretary-user"));
    }

        @Test
        void testNurseGetsStudentProfileWithoutUserKeyRestriction() throws Exception {
                Student profile = new Student();
                profile.setStudentNumber("SN-NURSE-PROFILE");
                profile.setFirstName("Nurse View");
                when(studentService.getStudentProfileByStudentNumber("SN-NURSE-PROFILE")).thenReturn(profile);

                MockHttpSession session = new MockHttpSession();
                session.setAttribute("userKey", "nurse-key");
                session.setAttribute("role", "NURSE");

                mockMvc.perform(get("/api/students/profile/SN-NURSE-PROFILE").session(session))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.studentNumber").value("SN-NURSE-PROFILE"))
                                .andExpect(jsonPath("$.firstName").value("Nurse View"));

                verify(studentService).getStudentProfileByStudentNumber("SN-NURSE-PROFILE");
                verify(studentService, never()).getStudentProfileByStudentNumber("SN-NURSE-PROFILE", "nurse-key");
        }

    @Test
    void testDeleteStudent_notFoundAndFound() throws Exception {
        when(studentService.getStudentById(100L)).thenReturn(null);
        mockMvc.perform(delete("/api/students/100"))
                .andExpect(status().isNotFound());

        Student s = new Student();
        s.setId(200L);
        when(studentService.getStudentById(200L)).thenReturn(s);
        doNothing().when(studentService).deleteStudent(200L);

        mockMvc.perform(delete("/api/students/200"))
                .andExpect(status().isNoContent());

        verify(studentService).deleteStudent(200L);
    }
    
}