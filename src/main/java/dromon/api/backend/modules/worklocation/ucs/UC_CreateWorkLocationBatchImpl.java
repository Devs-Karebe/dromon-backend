package dromon.api.backend.modules.worklocation.ucs;


import dromon.api.backend.core.exceptions.BadRequestException;
import dromon.api.backend.modules.worklocation.cmds.CreateWorkLocationBatchCommand;
import dromon.api.backend.modules.worklocation.cmds.CreateWorkLocationCommand;
import dromon.api.backend.modules.worklocation.domain.WorkLocation;
import dromon.api.backend.modules.worklocation.dtos.CreateWorkLocationBatchRes;
import dromon.api.backend.modules.worklocation.repository.WorkLocationRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.List;

@Component
class UC_CreateWorkLocationBatchImpl
        implements UC_CreateWorkLocationBatch {

    private final WorkLocationRepository repository;
    private final TransactionTemplate transactionTemplate;

    UC_CreateWorkLocationBatchImpl(
            WorkLocationRepository repository,
            PlatformTransactionManager transactionManager
    ) {
        this.repository = repository;

        this.transactionTemplate =
                new TransactionTemplate(transactionManager);

        this.transactionTemplate.setPropagationBehavior(
                TransactionDefinition.PROPAGATION_REQUIRES_NEW
        );
    }

    @Override
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public CreateWorkLocationBatchRes execute(
            CreateWorkLocationBatchCommand command
    ) {

        if (command == null
                || command.workLocations() == null
                || command.workLocations().isEmpty()) {

            throw new BadRequestException(
                    "Nenhum local de trabalho foi informado."
            );
        }

        if (command.workLocations().size() > 500) {
            throw new BadRequestException(
                    "O lote deve conter no máximo 500 registros."
            );
        }

        int created = 0;
        int unchanged = 0;

        List<CreateWorkLocationBatchRes.RejectedItem> errors =
                new ArrayList<>();

        var locations = command.workLocations();

        for (int i = 0; i < locations.size(); i++) {

            CreateWorkLocationCommand item = locations.get(i);

            String name = item == null || item.name() == null
                    ? null
                    : item.name().strip();

            int row = i + 1;

            if (name == null || name.isBlank()) {

                errors.add(
                        new CreateWorkLocationBatchRes.RejectedItem(
                                row,
                                name,
                                "Nome do local de trabalho é obrigatório."
                        )
                );

                continue;
            }

            if (name.length() > 255) {

                errors.add(
                        new CreateWorkLocationBatchRes.RejectedItem(
                                row,
                                name,
                                "Nome deve conter no máximo 255 caracteres."
                        )
                );

                continue;
            }

            try {

                Boolean inserted = transactionTemplate.execute(status -> {

                    if (repository.existsByNameIgnoreCase(name)) {
                        return false;
                    }

                    repository.saveAndFlush(
                            new WorkLocation(name)
                    );

                    return true;
                });

                if (Boolean.TRUE.equals(inserted)) {
                    created++;
                } else {
                    unchanged++;
                }

            } catch (DataIntegrityViolationException exception) {

                if (repository.existsByNameIgnoreCase(name)) {

                    unchanged++;

                } else {

                    errors.add(
                            new CreateWorkLocationBatchRes.RejectedItem(
                                    row,
                                    name,
                                    "Registro viola uma restrição de integridade."
                            )
                    );
                }
            }
        }

        return new CreateWorkLocationBatchRes(
                locations.size(),
                created,
                unchanged,
                errors.size(),
                List.copyOf(errors)
        );
    }
}