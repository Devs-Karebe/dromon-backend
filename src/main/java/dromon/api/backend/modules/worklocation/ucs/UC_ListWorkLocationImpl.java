package dromon.api.backend.modules.worklocation.ucs;

import dromon.api.backend.core.exceptions.BadRequestException;
import dromon.api.backend.modules.worklocation.cmds.ListWorkLocationCommand;
import dromon.api.backend.modules.worklocation.domain.WorkLocation;
import dromon.api.backend.modules.worklocation.dtos.WorkLocationRes;
import dromon.api.backend.modules.worklocation.repository.WorkLocationRepository;
import dromon.api.backend.modules.identity.domain.User;
import dromon.api.backend.modules.identity.repository.UserRepository;
import dromon.api.backend.modules.identity.enums.UserRole;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Component
class UC_ListWorkLocationImpl
        implements UC_ListWorkLocation {

    private final WorkLocationRepository repository;
    private final UserRepository userRepository;

    UC_ListWorkLocationImpl(
            WorkLocationRepository repository,
            UserRepository userRepository
    ) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('MEAL_LEADER', 'SEGMENT_CLERK', 'MANAGEMENT')")
    public Page<WorkLocationRes> execute(
            ListWorkLocationCommand command
    ) {

        if (command.page() < 0
                || command.size() < 1
                || command.size() > 100) {

            throw new BadRequestException(
                    "Parâmetros de paginação inválidos."
            );
        }

        var user = userRepository
                .findByLogin(SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getName())
                .filter(User::isActive)
                .orElseThrow(() -> new AccessDeniedException(
                        "Usuário não encontrado ou conta inativa."
                ));

        Pageable pageable = PageRequest.of(
                command.page(),
                command.size(),
                Sort.by("name").ascending()
                        .and(Sort.by("id").ascending())
        );

        if (user.getRole() == UserRole.SEGMENT_CLERK) {

            if (user.getWorkLocationId() == null) {
                throw new AccessDeniedException(
                        "Usuário sem local atribuído."
                );
            }

            var workLocation = repository
                    .findById(user.getWorkLocationId())
                    .filter(WorkLocation::isActive)
                    .orElseThrow(() -> new AccessDeniedException(
                            "Local de trabalho indisponível."
                    ));

            return assignedLocation(
                    workLocation,
                    command,
                    pageable
            );
        }

        if (user.getRole() == UserRole.MEAL_LEADER
                || user.getRole() == UserRole.MANAGEMENT) {
            return findAll(command, pageable)
                    .map(WorkLocationRes::from);
        }

        throw new AccessDeniedException(
                "Acesso não autorizado."
        );
    }

    private Page<WorkLocationRes> assignedLocation(
            WorkLocation workLocation,
            ListWorkLocationCommand command,
            Pageable pageable
    ) {

        String name = command.name() == null
                ? ""
                : command.name().strip().toLowerCase(Locale.ROOT);

        boolean matches =
                !Boolean.FALSE.equals(command.active())
                        && workLocation.getName()
                        .toLowerCase(Locale.ROOT)
                        .contains(name);

        if (!matches) {
            return Page.empty(pageable);
        }

        return new PageImpl<>(
                pageable.getPageNumber() == 0
                        ? List.of(WorkLocationRes.minimal(
                        workLocation
                ))
                        : List.of(),
                pageable,
                1
        );
    }

    private Page<WorkLocation> findAll(
            ListWorkLocationCommand command,
            Pageable pageable
    ) {

        String name = command.name() == null
                ? ""
                : command.name().strip();

        Boolean active = command.active();

        if (active == null) {

            return name.isBlank()
                    ? repository.findAll(pageable)
                    : repository.findAllByNameContainingIgnoreCase(
                    name, pageable
            );
        }

        return name.isBlank()
                ? repository.findAllByActive(active, pageable)
                : repository
                .findAllByActiveAndNameContainingIgnoreCase(
                        active, name, pageable
                );
    }
}