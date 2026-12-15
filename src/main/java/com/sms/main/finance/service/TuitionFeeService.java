package com.sms.main.finance.service;

import com.sms.main.finance.dto.TuitionCalculationResult;
import com.sms.main.finance.entity.TuitionFee;
import com.sms.main.finance.entity.TuitionFeeSnapshot;
import com.sms.main.finance.entity.TuitionRequest;
import com.sms.main.finance.repository.TuitionFeeRepository;
import com.sms.main.finance.repository.TuitionFeeSnapshotRepository;
import com.sms.main.finance.repository.TuitionRequestRepository;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@SuppressWarnings("null")
public class TuitionFeeService {

    private final TuitionFeeRepository tuitionFeeRepository;
    private final TuitionRequestRepository tuitionRequestRepository;
    private final TuitionFeeSnapshotRepository snapshotRepository;

    public TuitionFeeService(TuitionFeeRepository tuitionFeeRepository, 
        TuitionRequestRepository tuitionRequestRepository,
        TuitionFeeSnapshotRepository snapshotRepository) {
        this.tuitionFeeRepository = tuitionFeeRepository;
        this.tuitionRequestRepository = tuitionRequestRepository;
        this.snapshotRepository = snapshotRepository;
    }

    // GET all tuition fees (paged)
    public Page<TuitionFee> getAllTuitionFees(Pageable pageable) {
        return tuitionFeeRepository.findAll(pageable);
    }

    // GET single tuition fee by ID
    public TuitionFee getTuitionFeeById(Long id) {
        return tuitionFeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tuition Fee not found"));
    }

    // PUT update tuition fee
    public TuitionFee updateTuitionFee(Long id, TuitionFee updatedFee) {
        TuitionFee existing = tuitionFeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tuition Fee not found"));

        existing.setFrequency(updatedFee.getFrequency());
        existing.setInstallmentAmount(updatedFee.getInstallmentAmount());
        existing.setLevel(updatedFee.getLevel());
        existing.setPayableAmount(updatedFee.getPayableAmount());
        existing.setTotalAmount(updatedFee.getTotalAmount());

        return tuitionFeeRepository.save(existing);
    }
    
    @Transactional
    public TuitionFee applyIncrease(Long id, double percentIncrease) {
        TuitionFee fee = tuitionFeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("TuitionFee not found"));

        double multiplier = 1 + (percentIncrease / 100);

        if (fee.getPayableAmount() != null) {
            fee.setPayableAmount(Math.round(fee.getPayableAmount() * multiplier * 100.0) / 100.0);
        }
        if (fee.getInstallmentAmount() != null) {
            fee.setInstallmentAmount(Math.round(fee.getInstallmentAmount() * multiplier * 100.0) / 100.0);
        }
        if (fee.getTotalAmount() != null) {
            fee.setTotalAmount(Math.round(fee.getTotalAmount() * multiplier * 100.0) / 100.0);
        }

        return tuitionFeeRepository.save(fee);
    }

    // Newest first so the history page reads top-down.
    public List<TuitionRequest> getAppliedRequests() {
        return tuitionRequestRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @Transactional
    public List<TuitionFee> calculateAndApplyAll(TuitionRequest request) {
        // 1. Sum all expenses
        double totalExpenses = request.getSalariesWages() + request.getProfessionalFees() + request.getSssPremiums()
                + request.getPhilHealth() + request.getPagIbig() + request.getRetirement() + request.getRental()
                + request.getRepairsMaintenance() + request.getSecurity() + request.getInsurance()
                + request.getElectricityWater() + request.getCommunications() + request.getSupplies()
                + request.getPrintingCost() + request.getBooksCost() + request.getMiscCost()
                + request.getCostOfMiscellaneous()
                + request.getTaxesLicenses() + request.getSubscriptions() + request.getTransportation()
                + request.getRepresentation() + request.getCharitableContribution() + request.getCapitalExpenditures();

        // 2. Compute new tuition per student
        double newTuition = request.getStudentCount() == 0 ? 0 : totalExpenses / request.getStudentCount();

        // 3. Measure the change against the standing baseline rather than against
        //    oldTuition. The baseline record is the same one the forecast page
        //    pre-fills from, so submitting it untouched yields 0% and only a real
        //    edit moves the number. oldTuition is the per-student figure printed on
        //    the fee schedule and does not have to reconcile with the budget.
        double baselineTuition = resolveBaselineTuition();
        double percentIncrease = baselineTuition > 0
                ? ((newTuition - baselineTuition) / baselineTuition) * 100
                : 0.0;
        double multiplier = 1 + (percentIncrease / 100);

        // 4. Persist the request first so it has an id to attach the snapshot to.
        request.setTotalExpenses(totalExpenses);
        request.setNewTuition(newTuition);
        request.setPercentIncrease(percentIncrease);
        request.setAppliedAt(LocalDateTime.now());
        tuitionRequestRepository.save(request);
        // IDENTITY generation populates the id on the instance that was passed in,
        // so rely on that rather than on the value save() returns.
        Long requestId = request.getId();

        // 5. Fetch all TuitionFee records
        List<TuitionFee> fees = tuitionFeeRepository.findAll();

        // 6. Capture the pre-apply values, otherwise this update is irreversible.
        captureSnapshot(requestId, fees);

        // 7. Apply increase to each record
        for (TuitionFee fee : fees) {
            if (fee.getPayableAmount() != null) {
                fee.setPayableAmount(Math.round(fee.getPayableAmount() * multiplier * 100.0) / 100.0);
            }
            if (fee.getInstallmentAmount() != null) {
                fee.setInstallmentAmount(Math.round(fee.getInstallmentAmount() * multiplier * 100.0) / 100.0);
            }
            if (fee.getTotalAmount() != null) {
                fee.setTotalAmount(Math.round(fee.getTotalAmount() * multiplier * 100.0) / 100.0);
            }
        }

        tuitionFeeRepository.saveAll(fees);

        return fees;
    }

    // Stores a copy of every tuition fee row as it stands right now, so the
    // request can later be reverted to this exact state.
    private void captureSnapshot(Long tuitionRequestId, List<TuitionFee> fees) {
        if (tuitionRequestId == null || snapshotRepository == null) {
            return;
        }

        List<TuitionFeeSnapshot> snapshots = new ArrayList<>(fees.size());
        for (TuitionFee fee : fees) {
            TuitionFeeSnapshot snapshot = new TuitionFeeSnapshot();
            snapshot.setTuitionRequestId(tuitionRequestId);
            snapshot.setTuitionFeeId(fee.getId());
            snapshot.setLevel(fee.getLevel());
            snapshot.setFrequency(fee.getFrequency());
            snapshot.setPayableAmount(fee.getPayableAmount());
            snapshot.setInstallmentAmount(fee.getInstallmentAmount());
            snapshot.setTotalAmount(fee.getTotalAmount());
            snapshots.add(snapshot);
        }

        if (!snapshots.isEmpty()) {
            snapshotRepository.saveAll(snapshots);
        }
    }

    // Restores the tuition fee table to the state it held just before the given
    // request was applied.
    @Transactional
    public List<TuitionFee> revertToRequest(Long tuitionRequestId) {
        List<TuitionFeeSnapshot> snapshots =
                snapshotRepository.findByTuitionRequestIdOrderByIdAsc(tuitionRequestId);

        if (snapshots.isEmpty()) {
            throw new IllegalArgumentException(
                    "No tuition fee snapshot was recorded for this update, so it cannot be reverted.");
        }

        List<TuitionFee> restored = new ArrayList<>();
        for (TuitionFeeSnapshot snapshot : snapshots) {
            // A fee row deleted since the snapshot is simply skipped.
            TuitionFee fee = tuitionFeeRepository.findById(snapshot.getTuitionFeeId()).orElse(null);
            if (fee == null) {
                continue;
            }

            fee.setPayableAmount(snapshot.getPayableAmount());
            fee.setInstallmentAmount(snapshot.getInstallmentAmount());
            fee.setTotalAmount(snapshot.getTotalAmount());
            restored.add(fee);
        }

        tuitionFeeRepository.saveAll(restored);
        markRevertedFrom(tuitionRequestId);

        return restored;
    }

    // A revert is a rewind, not an undo: the fee table returns to just before the
    // target update, so that update and every later one stop describing the state
    // in effect. Without this the baseline would keep pointing at figures the
    // revert has already discarded, and the forecast page would measure against a
    // history that no longer applies. The rows are kept for the audit trail.
    private void markRevertedFrom(Long tuitionRequestId) {
        List<TuitionRequest> affected = tuitionRequestRepository
                .findByIdGreaterThanEqualAndAppliedAtIsNotNullOrderByIdAsc(tuitionRequestId);

        if (affected.isEmpty()) {
            return;
        }

        LocalDateTime revertedAt = LocalDateTime.now();
        for (TuitionRequest request : affected) {
            request.setRevertedAt(revertedAt);
        }

        tuitionRequestRepository.saveAll(affected);
    }

    // 1. Preview calculation (no DB update)
    public TuitionCalculationResult calculatePreview(TuitionRequest request) {
        double totalExpenses =
                request.getSalariesWages() +
                request.getProfessionalFees() +
                request.getSssPremiums() +
                request.getPhilHealth() +
                request.getPagIbig() +
                request.getRetirement() +
                request.getRental() +
                request.getRepairsMaintenance() +
                request.getSecurity() +
                request.getInsurance() +
                request.getElectricityWater() +
                request.getCommunications() +
                request.getSupplies() +
                request.getPrintingCost() +
                request.getBooksCost() +
                request.getMiscCost() +
                request.getCostOfMiscellaneous() +
                request.getTaxesLicenses() +
                request.getSubscriptions() +
                request.getTransportation() +
                request.getRepresentation() +
                request.getCharitableContribution() +
                request.getCapitalExpenditures();

        // Guarded like calculateAndApplyAll: dividing by a zero headcount would
        // yield Infinity and then an infinite fee multiplier.
        double newTuition = request.getStudentCount() == 0 ? 0 : totalExpenses / request.getStudentCount();

        // Same baseline-relative comparison as calculateAndApplyAll, so Preview
        // and Calculate & Apply can never disagree.
        double baselineTuition = resolveBaselineTuition();
        double percentIncrease = baselineTuition > 0
                ? ((newTuition - baselineTuition) / baselineTuition) * 100
                : 0.0;

        TuitionCalculationResult result = new TuitionCalculationResult();
        result.setTotalExpenses(totalExpenses);
        result.setNewTuition(newTuition);
        result.setPercentIncrease(percentIncrease);
        result.setBaselineTuition(baselineTuition);
        result.setBaselineFound(baselineTuition > 0);

        return result;
    }

    // Per-student tuition implied by the standing baseline record. This is the
    // "no change" reference point: identical inputs reproduce it exactly, giving
    // 0%. A zero or missing baseline yields 0, which leaves fees untouched
    // rather than dividing by zero and handing every fee an infinite multiplier.
    private double resolveBaselineTuition() {
        return tuitionRequestRepository.findFirstByRevertedAtIsNullOrderByIdDesc()
                .filter(baseline -> baseline.getStudentCount() > 0)
                .map(baseline -> baseline.getTotalExpenses() / baseline.getStudentCount())
                .orElse(0.0);
    }
    
}