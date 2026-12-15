package com.sms.main.finance.service;

import com.sms.main.finance.entity.TuitionFee;
import com.sms.main.finance.entity.TuitionFeeSnapshot;
import com.sms.main.finance.entity.TuitionRequest;
import com.sms.main.finance.repository.TuitionFeeRepository;
import com.sms.main.finance.repository.TuitionFeeSnapshotRepository;
import com.sms.main.finance.repository.TuitionRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TuitionFeeServiceTest {

    @Mock
    private TuitionFeeRepository repository;

    @Mock
    private TuitionRequestRepository tuitionRequestRepository;

    @Mock
    private TuitionFeeSnapshotRepository snapshotRepository;

    @InjectMocks
    private TuitionFeeService service;

    @Test
    void getAllTuitionFees_delegatesToRepository() {
        TuitionFee tf = new TuitionFee();
        tf.setId(1L);
        when(repository.findAll(any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(tf), PageRequest.of(0, 10), 1));

        var page = service.getAllTuitionFees(PageRequest.of(0, 10));

        assertEquals(1, page.getTotalElements());
        verify(repository).findAll(any(org.springframework.data.domain.Pageable.class));
    }

    @Test
    void getTuitionFeeById_delegatesToRepository() {
        TuitionFee tf = new TuitionFee();
        tf.setId(2L);
        when(repository.findById(2L)).thenReturn(java.util.Optional.of(tf));

        var res = service.getTuitionFeeById(2L);
        assertEquals(tf, res);
        verify(repository).findById(2L);
    }

    @Test
    void calculatePreview_includesBothMiscellaneousExpenseFields() {
        // Baseline implies 100/student, so the 400 submitted total is +300%.
        when(tuitionRequestRepository.findFirstByRevertedAtIsNullOrderByIdDesc())
                .thenReturn(java.util.Optional.of(baseline(200, 2)));

        TuitionRequest request = new TuitionRequest();
        request.setStudentCount(2);
        request.setMiscCost(100);
        request.setCostOfMiscellaneous(300);

        var result = service.calculatePreview(request);

        assertEquals(400, result.getTotalExpenses());
        assertEquals(200, result.getNewTuition());
        assertEquals(100, result.getPercentIncrease());
    }

    // Baseline helper: 200/student implies a 200 per-student tuition.
    private TuitionRequest baseline(double totalExpenses, int studentCount) {
        TuitionRequest b = new TuitionRequest();
        b.setId(1L);
        b.setTotalExpenses(totalExpenses);
        b.setStudentCount(studentCount);
        return b;
    }

    @Test
    void calculatePreview_unchangedBaselineYieldsZeroPercentIncrease() {
        when(tuitionRequestRepository.findFirstByRevertedAtIsNullOrderByIdDesc())
                .thenReturn(java.util.Optional.of(baseline(400, 2)));

        TuitionRequest request = new TuitionRequest();
        request.setStudentCount(2);
        request.setMiscCost(400);

        var result = service.calculatePreview(request);

        assertEquals(400, result.getTotalExpenses());
        assertEquals(200, result.getNewTuition());
        // Same figures as the baseline, so nothing changed: 0%.
        assertEquals(0.0, result.getPercentIncrease(), 1e-9);
        assertEquals(200.0, result.getBaselineTuition(), 1e-9);
        assertTrue(result.isBaselineFound());
    }

    @Test
    void calculatePreview_measuresIncreaseAgainstBaselineNotOldTuition() {
        // Baseline implies 200/student. The submitted budget implies 250/student,
        // which is +25% even though oldTuition says 100 (+150% on the old logic).
        when(tuitionRequestRepository.findFirstByRevertedAtIsNullOrderByIdDesc())
                .thenReturn(java.util.Optional.of(baseline(400, 2)));

        TuitionRequest request = new TuitionRequest();
        request.setOldTuition(100);
        request.setStudentCount(2);
        request.setMiscCost(500);

        var result = service.calculatePreview(request);

        assertEquals(250.0, result.getNewTuition(), 1e-9);
        assertEquals(25.0, result.getPercentIncrease(), 1e-9);
    }

    @Test
    void calculatePreview_fallsBackToZeroWhenNoBaselineExists() {
        when(tuitionRequestRepository.findFirstByRevertedAtIsNullOrderByIdDesc())
                .thenReturn(java.util.Optional.empty());

        TuitionRequest request = new TuitionRequest();
        request.setStudentCount(2);
        request.setMiscCost(400);

        var result = service.calculatePreview(request);

        // No reference point, so report no change rather than a bogus percentage.
        assertEquals(0.0, result.getPercentIncrease());
        assertFalse(result.isBaselineFound());
    }

    @Test
    void calculateAndApplyAll_leavesFeesUntouchedWhenNothingChanged() {
        when(tuitionRequestRepository.findFirstByRevertedAtIsNullOrderByIdDesc())
                .thenReturn(java.util.Optional.of(baseline(400, 2)));
        when(repository.findAll()).thenReturn(List.of(fee(1L, "GRADE_1", "Monthly", 1000.0, 500.0, 1500.0)));
        when(tuitionRequestRepository.save(any(TuitionRequest.class))).thenAnswer(inv -> {
            TuitionRequest saved = inv.getArgument(0);
            saved.setId(8L);
            return saved;
        });

        TuitionRequest request = new TuitionRequest();
        request.setStudentCount(2);
        request.setMiscCost(400);

        service.calculateAndApplyAll(request);

        assertEquals(0.0, request.getPercentIncrease(), 1e-9);
        // Multiplier of exactly 1.0, so the fee amounts must be preserved.
        TuitionFeeSnapshot snap = onlySnapshot();
        assertEquals(1000.0, snap.getPayableAmount());
        assertEquals(500.0, snap.getInstallmentAmount());
        assertEquals(1500.0, snap.getTotalAmount());
    }

    private TuitionFeeSnapshot onlySnapshot() {
        org.mockito.ArgumentCaptor<List<TuitionFeeSnapshot>> captor =
                org.mockito.ArgumentCaptor.forClass(List.class);
        verify(snapshotRepository).saveAll(captor.capture());
        return captor.getValue().get(0);
    }

    @Test
    void calculateAndApplyAll_persistsBothMiscellaneousExpenseFields() {
        TuitionRequest request = new TuitionRequest();
        request.setOldTuition(100);
        request.setStudentCount(2);
        request.setMiscCost(100);
        request.setCostOfMiscellaneous(300);
        when(repository.findAll()).thenReturn(List.of());

        service.calculateAndApplyAll(request);

        assertEquals(400, request.getTotalExpenses());
        verify(tuitionRequestRepository).save(request);
    }

    @Test
    void calculateAndApplyAll_writesNoSnapshotWhenThereAreNoFeeRows() {
        TuitionRequest request = new TuitionRequest();
        request.setOldTuition(100);
        request.setStudentCount(2);
        request.setMiscCost(400);
        when(repository.findAll()).thenReturn(List.of());

        service.calculateAndApplyAll(request);

        // An empty fee table means there is nothing worth snapshotting.
        verify(snapshotRepository, never()).saveAll(anyList());
    }

    @Test
    void calculateAndApplyAll_recordsPreApplyValuesForEachFee() {
        // Baseline implies 100/student; a 400 total over 2 students is 200/student,
        // so the multiplier is 2.0.
        when(tuitionRequestRepository.findFirstByRevertedAtIsNullOrderByIdDesc())
                .thenReturn(java.util.Optional.of(baseline(200, 2)));

        TuitionRequest request = new TuitionRequest();
        request.setStudentCount(2);
        request.setMiscCost(400); // newTuition 200 -> +100%
        when(repository.findAll()).thenReturn(List.of(fee(1L, "GRADE_1", "Monthly", 1000.0, 500.0, 1500.0)));
        when(tuitionRequestRepository.save(any(TuitionRequest.class))).thenAnswer(inv -> {
            TuitionRequest saved = inv.getArgument(0);
            saved.setId(7L);
            return saved;
        });

        service.calculateAndApplyAll(request);

        org.mockito.ArgumentCaptor<List<TuitionFeeSnapshot>> captor =
                org.mockito.ArgumentCaptor.forClass(List.class);
        verify(snapshotRepository).saveAll(captor.capture());
        TuitionFeeSnapshot snap = captor.getValue().get(0);
        assertEquals(7L, snap.getTuitionRequestId());
        assertEquals(1L, snap.getTuitionFeeId());
        // Pre-apply values, not the doubled post-apply ones.
        assertEquals(1000.0, snap.getPayableAmount());
        assertEquals(500.0, snap.getInstallmentAmount());
        assertEquals(1500.0, snap.getTotalAmount());
    }

    @Test
    void revertToRequest_restoresTheSnapshottedAmounts() {
        TuitionFeeSnapshot snap = new TuitionFeeSnapshot();
        snap.setTuitionRequestId(7L);
        snap.setTuitionFeeId(1L);
        snap.setPayableAmount(1000.0);
        snap.setInstallmentAmount(500.0);
        snap.setTotalAmount(1500.0);
        when(snapshotRepository.findByTuitionRequestIdOrderByIdAsc(7L)).thenReturn(List.of(snap));

        TuitionFee current = fee(1L, "GRADE_1", "Monthly", 2000.0, 1000.0, 3000.0);
        when(repository.findById(1L)).thenReturn(java.util.Optional.of(current));
        when(repository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        service.revertToRequest(7L);

        assertEquals(1000.0, current.getPayableAmount());
        assertEquals(500.0, current.getInstallmentAmount());
        assertEquals(1500.0, current.getTotalAmount());
    }

    @Test
    void revertToRequest_throwsWhenNoSnapshotWasRecorded() {
        when(snapshotRepository.findByTuitionRequestIdOrderByIdAsc(99L)).thenReturn(List.of());

        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class, () -> service.revertToRequest(99L));
    }

    @Test
    void calculateAndApplyAll_treatsMissingBaselineAsNoIncrease() {
        when(tuitionRequestRepository.findFirstByRevertedAtIsNullOrderByIdDesc())
                .thenReturn(java.util.Optional.empty());
        when(repository.findAll()).thenReturn(List.of(fee(1L, "GRADE_1", "Monthly", 1000.0, 500.0, 1500.0)));
        when(tuitionRequestRepository.save(any(TuitionRequest.class))).thenAnswer(inv -> {
            TuitionRequest saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        TuitionRequest request = new TuitionRequest();
        request.setStudentCount(2);
        request.setMiscCost(400);

        service.calculateAndApplyAll(request);

        assertEquals(0.0, request.getPercentIncrease());
    }

    @Test
    void calculateAndApplyAll_treatsZeroStudentCountBaselineAsNoIncrease() {
        // A baseline with no headcount cannot imply a per-student figure.
        when(tuitionRequestRepository.findFirstByRevertedAtIsNullOrderByIdDesc())
                .thenReturn(java.util.Optional.of(baseline(400, 0)));
        when(repository.findAll()).thenReturn(List.of(fee(1L, "GRADE_1", "Monthly", 1000.0, 500.0, 1500.0)));
        when(tuitionRequestRepository.save(any(TuitionRequest.class))).thenAnswer(inv -> {
            TuitionRequest saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        TuitionRequest request = new TuitionRequest();
        request.setStudentCount(2);
        request.setMiscCost(400);

        service.calculateAndApplyAll(request);

        assertEquals(0.0, request.getPercentIncrease());
    }

    @Test
    void revertToRequest_marksRevertedRequestAndLaterOnesAsNoLongerInEffect() {
        TuitionFeeSnapshot snap = new TuitionFeeSnapshot();
        snap.setTuitionRequestId(3L);
        snap.setTuitionFeeId(1L);
        snap.setLevel("GRADE_1");
        snap.setFrequency("Monthly");
        snap.setPayableAmount(1000.0);
        snap.setInstallmentAmount(500.0);
        snap.setTotalAmount(1500.0);
        when(snapshotRepository.findByTuitionRequestIdOrderByIdAsc(3L)).thenReturn(List.of(snap));

        TuitionFee current = fee(1L, "GRADE_1", "Monthly", 2000.0, 1000.0, 3000.0);
        when(repository.findById(1L)).thenReturn(java.util.Optional.of(current));
        when(repository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        // Reverting #3 rewinds to just before #3, so #3 and #4 both stop counting.
        TuitionRequest third = applied(3L);
        TuitionRequest fourth = applied(4L);
        when(tuitionRequestRepository.findByIdGreaterThanEqualAndAppliedAtIsNotNullOrderByIdAsc(3L))
                .thenReturn(List.of(third, fourth));

        service.revertToRequest(3L);

        // Fees restored to the pre-apply state.
        assertEquals(1000.0, current.getPayableAmount());
        // Baseline rewound alongside them, so the forecast page no longer measures
        // against a history the revert discarded.
        assertNotNull(third.getRevertedAt());
        assertNotNull(fourth.getRevertedAt());
        verify(tuitionRequestRepository).saveAll(List.of(third, fourth));
    }

    @Test
    void revertToRequest_doesNotMarkAnythingWhenNoRequestsAreAffected() {
        TuitionFeeSnapshot snap = new TuitionFeeSnapshot();
        snap.setTuitionRequestId(3L);
        snap.setTuitionFeeId(1L);
        snap.setLevel("GRADE_1");
        snap.setFrequency("Monthly");
        snap.setPayableAmount(1000.0);
        snap.setInstallmentAmount(500.0);
        snap.setTotalAmount(1500.0);
        when(snapshotRepository.findByTuitionRequestIdOrderByIdAsc(3L)).thenReturn(List.of(snap));

        TuitionFee current = fee(1L, "GRADE_1", "Monthly", 2000.0, 1000.0, 3000.0);
        when(repository.findById(1L)).thenReturn(java.util.Optional.of(current));
        when(repository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));
        when(tuitionRequestRepository.findByIdGreaterThanEqualAndAppliedAtIsNotNullOrderByIdAsc(3L))
                .thenReturn(List.of());

        service.revertToRequest(3L);

        verify(tuitionRequestRepository, never()).saveAll(anyList());
    }

    private TuitionRequest applied(Long id) {
        TuitionRequest r = new TuitionRequest();
        r.setId(id);
        r.setAppliedAt(java.time.LocalDateTime.now());
        return r;
    }

    private TuitionFee fee(Long id, String level, String frequency,
                           double payable, double installment, double total) {
        TuitionFee fee = new TuitionFee();
        fee.setId(id);
        fee.setLevel(level);
        fee.setFrequency(frequency);
        fee.setPayableAmount(payable);
        fee.setInstallmentAmount(installment);
        fee.setTotalAmount(total);
        return fee;
    }
}
