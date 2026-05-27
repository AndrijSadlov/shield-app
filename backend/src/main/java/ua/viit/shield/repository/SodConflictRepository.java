package ua.viit.shield.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.viit.shield.model.SodConflict;

import java.util.List;

public interface SodConflictRepository extends JpaRepository<SodConflict, Long> {
    List<SodConflict> findAllBySystemId(Long systemId);
}
