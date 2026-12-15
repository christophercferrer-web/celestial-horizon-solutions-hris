package com.sms.main.academics.repository;

import com.sms.main.academics.entity.InlineGrade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InlineGradeRepository extends JpaRepository<InlineGrade, Long> {

	Optional<InlineGrade> findByQuarterIgnoreCase(String quarter);

	/**
	 * Returns every row matching the quarter + context tuple, oldest first.
	 *
	 * <p>Deliberately returns a {@link List} rather than an {@link Optional}: the
	 * inline_grades table has no unique constraint on
	 * (quarter, subject_id, teacher_id, level, section), so more than one match can
	 * exist. Spring Data throws {@code IncorrectResultSizeDataAccessException} when a
	 * query declared to return {@code Optional} matches several rows, which surfaced
	 * as an HTTP 500 when saving inline grades. Callers choose between the matches.
	 */
	@Query("""
			select ig from InlineGrade ig
			where upper(ig.quarter) = upper(:quarter)
			  and ((:subjectId is null and ig.subjectId is null) or ig.subjectId = :subjectId)
			  and ((:teacherId is null and ig.teacherId is null) or ig.teacherId = :teacherId)
			  and ((:level is null and ig.level is null) or upper(ig.level) = upper(:level))
			  and ((:section is null and ig.section is null) or upper(ig.section) = upper(:section))
			order by ig.id asc
			""")
	List<InlineGrade> findAllByQuarterAndContext(
			@Param("quarter") String quarter,
			@Param("subjectId") Long subjectId,
			@Param("level") String level,
			@Param("section") String section,
			@Param("teacherId") Long teacherId
	);
}
