package dromon.api.backend.modules.worklocation.ucs;

import dromon.api.backend.core.exceptions.BadRequestException;
import dromon.api.backend.core.exceptions.ConflictException;
import dromon.api.backend.core.exceptions.ResourceNotFoundException;
import dromon.api.backend.modules.identity.service.SessionRevocationService;
import dromon.api.backend.modules.worklocation.cmds.UpdateWorkLocationCommand;
import dromon.api.backend.modules.worklocation.repository.WorkLocationRepository;
import dromon.api.backend.modules.identity.repository.UserRepository;
import dromon.api.backend.modules.identity.enums.UserRole;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class UC_UpdateWorkLocationImpl
        implements UC_UpdateWorkLocation {

    private final WorkLocationRepository repository;
    private final UserRepository userRepository;
    private final SessionRevocationService sessionRevocationService;

    UC_UpdateWorkLocationImpl(
            WorkLocationRepository repository,
            UserRepository userRepository,
            SessionRevocationService sessionRevocationService
    ) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.sessionRevocationService = sessionRevocationService;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public void execute(UpdateWorkLocationCommand command) {

        var workLocation = repository
                .findById(command.workLocationId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Local de trabalho não encontrado."
                ));

        if (command.name() == null
                && command.active() == null) {
            throw new BadRequestException(
                    "Nenhuma alteração foi informada."
            );
        }

        if (command.name() != null) {

            if (command.name().isBlank()) {
                throw new BadRequestException(
                        "Nome do local de trabalho é obrigatório."
                );
            }

            String name = command.name().strip();

            if (repository.existsByNameIgnoreCaseAndIdNot(
                    name,
                    workLocation.getId()
            )) {
                throw new ConflictException(
                        "Já existe outro local de trabalho com esse nome."
                );
            }

            workLocation.rename(name);
        }

        if (command.active() != null) {

            if (command.active()) {

                workLocation.activate();

            } else if (workLocation.isActive()) {

                workLocation.deactivate();

                userRepository
                        .findAllByWorkLocationId(workLocation.getId())
                        .stream()
                        .filter(user ->
                                user.getRole() == UserRole.SEGMENT_CLERK)
                        .forEach(user -> {

                            user.deactivate();

                            userRepository.save(user);

                            sessionRevocationService
                                    .revokeAllAfterCommit(user.getId());
                        });
            }
        }

        repository.save(workLocation);
    }
}