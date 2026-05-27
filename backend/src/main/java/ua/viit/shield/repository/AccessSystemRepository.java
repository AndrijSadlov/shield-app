package ua.viit.shield.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.viit.shield.model.AccessSystem;
import ua.viit.shield.model.User;

import java.util.List;
import java.util.Optional;

public interface AccessSystemRepository extends JpaRepository<AccessSystem, Long> {
    List<AccessSystem> findAllByOwnerOrderByUpdatedAtDesc(User owner);
    Optional<AccessSystem> findByIdAndOwner(Long id, User owner);
}
