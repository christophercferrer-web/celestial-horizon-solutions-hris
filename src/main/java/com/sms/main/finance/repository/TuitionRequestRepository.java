package com.sms.main.finance.repository;

import com.sms.main.finance.entity.TuitionRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TuitionRequestRepository extends JpaRepository<TuitionRequest, Long> {

    // The standing baseline: the newest request that is still in effect, i.e.
    // not yet applied or not since reverted. The forecast page pre-fills from it
    // and every percentage it reports is a delta against it, so re-submitting it
    // unchanged yields 0%.
    Optional<TuitionRequest> findFirstByRevertedAtIsNullOrderByIdDesc();

    // This update plus every update applied after it. A revert rewinds the fee
    // table to just before the target update, so those later rows no longer
    // describe the state in effect and must stop counting as current.
    List<TuitionRequest> findByIdGreaterThanEqualAndAppliedAtIsNotNullOrderByIdAsc(Long id);

}