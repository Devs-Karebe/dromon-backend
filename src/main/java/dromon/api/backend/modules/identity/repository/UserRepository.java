package dromon.api.backend.modules.identity.repository;

import dromon.api.backend.modules.identity.domain.User;
import dromon.api.backend.modules.identity.enums.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByLogin(String login);

    boolean existsByLogin(String login);

    boolean existsByEmployeeId(UUID employeeId);

    Page<User> findAllByRole(UserRole role, Pageable pageable);

    Optional<User> findByEmployeeId(UUID employeeId);

    List<User> findAllByWorkLocationId(UUID workLocationId);
}