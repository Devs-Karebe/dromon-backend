package dromon.api.backend.modules.identity.ucs;

import dromon.api.backend.core.exceptions.BadRequestException;
import dromon.api.backend.modules.identity.cmds.ListUserCommand;
import dromon.api.backend.modules.identity.dtos.UserRes;
import dromon.api.backend.modules.identity.enums.UserRole;
import dromon.api.backend.modules.identity.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
class UC_ListUserImpl implements UC_ListUser {

    private final UserRepository userRepository;

    UC_ListUserImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public Page<UserRes> execute(ListUserCommand command) {

        if (command.page() < 0) {
            throw new BadRequestException(
                    "Página não pode ser negativa."
            );
        }

        if (command.size() < 1 || command.size() > 100) {
            throw new BadRequestException(
                    "O tamanho da página deve estar entre 1 e 100."
            );
        }

        var pageable = PageRequest.of(
                command.page(),
                command.size(),
                Sort.by(Sort.Direction.ASC, "login")
        );

        return userRepository
                .findAll(pageable)
                .map(user -> new UserRes(
                        user.getId(),
                        user.getEmployeeId(),
                        user.getWorkLocationId(),
                        user.getLogin(),
                        user.getRole(),
                        user.isActive(),
                        user.isMustChangePassword(),
                        user.getCreatedAt(),
                        user.getUpdatedAt()
                ));
    }
}