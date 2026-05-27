package ua.viit.shield.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.viit.shield.model.Assessment;

import java.util.List;
import java.util.Optional;

public interface AssessmentRepository extends JpaRepository<Assessment, Long> {
    List<Assessment> findAllBySystemIdOrderByCreatedAtDesc(Long systemId);
    Optional<Assessment> findFirstBySystemIdOrderByCreatedAtDesc(Long systemId);
}
