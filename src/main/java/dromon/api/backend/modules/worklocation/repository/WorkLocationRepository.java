package dromon.api.backend.modules.worklocation.repository;

import dromon.api.backend.modules.worklocation.domain.WorkLocation;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface WorkLocationRepository
        extends JpaRepository<WorkLocation, UUID> {

    Page<WorkLocation> findAllByActive(
            boolean active,
            Pageable pageable
    );

    Page<WorkLocation> findAllByNameContainingIgnoreCase(
            String name,
            Pageable pageable
    );

    Page<WorkLocation> findAllByActiveAndNameContainingIgnoreCase(
            boolean active,
            String name,
            Pageable pageable
    );

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(
            String name,
            UUID id
    );
}