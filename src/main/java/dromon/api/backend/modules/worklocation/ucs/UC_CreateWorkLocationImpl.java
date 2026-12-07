package dromon.api.backend.modules.worklocation.ucs;

import dromon.api.backend.core.exceptions.BadRequestException;
import dromon.api.backend.core.exceptions.ConflictException;
import dromon.api.backend.modules.worklocation.cmds.CreateWorkLocationCommand;
import dromon.api.backend.modules.worklocation.domain.WorkLocation;
import dromon.api.backend.modules.worklocation.dtos.WorkLocationRes;
import dromon.api.backend.modules.worklocation.repository.WorkLocationRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class UC_CreateWorkLocationImpl
        implements UC_CreateWorkLocation {

    private final WorkLocationRepository repository;

    UC_CreateWorkLocationImpl(
            WorkLocationRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public WorkLocationRes execute(
            CreateWorkLocationCommand command
    ) {

        if (command.name() == null
                || command.name().isBlank()) {
            throw new BadRequestException(
                    "Nome do local de trabalho é obrigatório."
            );
        }

        String name = command.name().strip();

        if (repository.existsByNameIgnoreCase(name)) {
            throw new ConflictException(
                    "Local de trabalho já cadastrado."
            );
        }

        WorkLocation workLocation = new WorkLocation(name);

        return WorkLocationRes.from(
                repository.save(workLocation)
        );
    }
}