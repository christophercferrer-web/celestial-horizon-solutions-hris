package com.sms.main.shared.repository;

import com.sms.main.academics.repository.CharacterTraitsRepository;
import com.sms.main.academics.repository.GradeRepository;
import com.sms.main.academics.repository.InitialGradeRepository;
import com.sms.main.academics.repository.QuarterlyRemarksRepository;
import com.sms.main.academics.repository.SubjectRepository;
import com.sms.main.academics.repository.TeacherRepository;
import com.sms.main.academics.repository.TeacherScheduleRepository;
import com.sms.main.finance.repository.AssetRepository;
import com.sms.main.finance.repository.ChartAccountRepository;
import com.sms.main.finance.repository.JournalEntryRepository;
import com.sms.main.finance.repository.JournalLineRepository;
import com.sms.main.finance.repository.PointOfSaleRepository;
import com.sms.main.finance.repository.StudentFeeRepository;
import com.sms.main.finance.repository.TuitionFeeRepository;
import com.sms.main.governance.repository.UserRepository;
import com.sms.main.health.repository.MedicalActivityRepository;
import com.sms.main.health.repository.MedicalRecordRepository;
import com.sms.main.inventory.repository.BookRepository;
import com.sms.main.people.repository.PayAmountRepository;
import com.sms.main.students.repository.StudentActivityRepository;
import com.sms.main.students.repository.StudentAttendanceRepository;
import com.sms.main.students.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class RepositoryBeanLoadTest {

    @Autowired
    private MedicalActivityRepository medicalActivityRepository;

    @Autowired
    private InitialGradeRepository initialGradeRepository;

    @Autowired
    private GradeRepository gradeRepository;

    @Autowired
    private CharacterTraitsRepository characterTraitsRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private StudentFeeRepository studentFeeRepository;

    @Autowired
    private StudentAttendanceRepository studentAttendanceRepository;

    @Autowired
    private StudentActivityRepository studentActivityRepository;

    @Autowired
    private QuarterlyRemarksRepository quarterlyRemarksRepository;

    @Autowired
    private PointOfSaleRepository pointOfSaleRepository;

    @Autowired
    private PayAmountRepository payAmountRepository;

    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TuitionFeeRepository tuitionFeeRepository;

    @Autowired
    private TeacherScheduleRepository teacherScheduleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AssetRepository assetRepository;

    @Autowired
    private ChartAccountRepository chartAccountRepository;

    @Autowired
    private JournalEntryRepository journalEntryRepository;

    @Autowired
    private JournalLineRepository journalLineRepository;

    @Test
    public void repositoriesShouldBeLoadedAndAccessible() {
        // Verify beans are injected
        assertThat(medicalActivityRepository).isNotNull();
        assertThat(initialGradeRepository).isNotNull();
        assertThat(gradeRepository).isNotNull();
        assertThat(characterTraitsRepository).isNotNull();
        assertThat(bookRepository).isNotNull();
        assertThat(studentFeeRepository).isNotNull();
        assertThat(studentAttendanceRepository).isNotNull();
        assertThat(studentActivityRepository).isNotNull();
        assertThat(quarterlyRemarksRepository).isNotNull();
        assertThat(pointOfSaleRepository).isNotNull();
        assertThat(payAmountRepository).isNotNull();
        assertThat(medicalRecordRepository).isNotNull();
        assertThat(teacherRepository).isNotNull();
        assertThat(subjectRepository).isNotNull();
        assertThat(studentRepository).isNotNull();
        assertThat(tuitionFeeRepository).isNotNull();
        assertThat(teacherScheduleRepository).isNotNull();
        assertThat(userRepository).isNotNull();
        assertThat(assetRepository).isNotNull();
        assertThat(chartAccountRepository).isNotNull();
        assertThat(journalEntryRepository).isNotNull();
        assertThat(journalLineRepository).isNotNull();
    }
}