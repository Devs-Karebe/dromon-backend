package dromon.api.backend.modules.identity.ucs;


import dromon.api.backend.modules.identity.dtos.CurrentUserRes;
import dromon.api.backend.modules.identity.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class UC_GetCurrentUserImpl implements UC_GetCurrentUser {

    private final UserRepository userRepository;

    UC_GetCurrentUserImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("isAuthenticated()")
    public CurrentUserRes execute() {

        String login = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        var user = userRepository
                .findByLogin(login)
                .orElseThrow(() -> new AccessDeniedException(
                        "Usuário indisponível."
                ));

        if (!user.isActive()) {
            throw new AccessDeniedException(
                    "Conta está inativa."
            );
        }

        return new CurrentUserRes(
                user.getId(),
                user.getEmployeeId(),
                user.getWorkLocationId(),
                user.getLogin(),
                user.getRole(),
                user.isMustChangePassword()
        );
    }
}