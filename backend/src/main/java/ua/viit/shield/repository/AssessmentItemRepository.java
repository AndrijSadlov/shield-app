package ua.viit.shield.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.viit.shield.model.AssessmentItem;

import java.util.List;

public interface AssessmentItemRepository extends JpaRepository<AssessmentItem, Long> {
    List<AssessmentItem> findAllByAssessmentIdOrderByMetricCode(Long assessmentId);
}
