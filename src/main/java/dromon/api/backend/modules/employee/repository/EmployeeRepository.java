package dromon.api.backend.modules.employee.repository;

import dromon.api.backend.modules.employee.domain.Employee;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    Optional<Employee> findByExternalId(String externalId);

    boolean existsByExternalId(String externalId);

    List<Employee> findAllByExternalIdIn(
            Collection<String> externalIds
    );

    Page<Employee> findAllByActive(
            boolean active,
            Pageable pageable
    );

    Page<Employee> findAllByActiveAndNameContainingIgnoreCase(
            boolean active,
            String name,
            Pageable pageable
    );

    Page<Employee> findAllByNameContainingIgnoreCase(
            String name,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT e FROM Employee e
        WHERE e.externalId = :externalId
        """)
    Optional<Employee> findByExternalIdForUpdate(
            @Param("externalId") String externalId
    );
}