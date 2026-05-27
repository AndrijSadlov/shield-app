package ua.viit.shield.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.viit.shield.model.Resource;

import java.util.List;

public interface ResourceRepository extends JpaRepository<Resource, Long> {
    List<Resource> findAllBySystemIdOrderByName(Long systemId);
    long countBySystemId(Long systemId);
}
