package ua.viit.shield.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.viit.shield.model.Permission;

import java.util.List;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
    List<Permission> findAllBySystemId(Long systemId);
    List<Permission> findAllBySystemIdAndGrantedTrue(Long systemId);
}
