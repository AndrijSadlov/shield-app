package ua.viit.shield.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.viit.shield.model.Subject;

import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    List<Subject> findAllBySystemIdOrderByName(Long systemId);
    long countBySystemId(Long systemId);
}
