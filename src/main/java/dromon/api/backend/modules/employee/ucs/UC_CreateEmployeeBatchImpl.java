package dromon.api.backend.modules.employee.ucs;

import dromon.api.backend.core.exceptions.BadRequestException;
import dromon.api.backend.modules.employee.cmds.CreateEmployeeBatchCommand;
import dromon.api.backend.modules.employee.domain.Employee;
import dromon.api.backend.modules.employee.dtos.CreateEmployeeBatchRes;
import dromon.api.backend.modules.employee.repository.EmployeeRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.List;

@Component
class UC_CreateEmployeeBatchImpl
        implements UC_CreateEmployeeBatch {

    private final EmployeeRepository employeeRepository;
    private final TransactionTemplate transactionTemplate;

    UC_CreateEmployeeBatchImpl(
            EmployeeRepository employeeRepository,
            PlatformTransactionManager transactionManager
    ) {
        this.employeeRepository = employeeRepository;

        this.transactionTemplate =
                new TransactionTemplate(transactionManager);

        this.transactionTemplate.setPropagationBehavior(
                TransactionDefinition.PROPAGATION_REQUIRES_NEW
        );
    }

    @Override
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public CreateEmployeeBatchRes execute(
            CreateEmployeeBatchCommand command
    ) {

        if (command == null
                || command.employees() == null
                || command.employees().isEmpty()) {

            throw new BadRequestException(
                    "Nenhum funcionário foi informado."
            );
        }

        if (command.employees().size() > 500) {
            throw new BadRequestException(
                    "O lote deve conter no máximo 500 registros."
            );
        }

        int created = 0;
        int updated = 0;
        int unchanged = 0;

        List<CreateEmployeeBatchRes.RejectedItem> errors =
                new ArrayList<>();

        var employees = command.employees();

        for (int i = 0; i < employees.size(); i++) {

            var item = employees.get(i);

            int row = i + 1;

            String externalId = item == null
                    ? null
                    : normalize(item.externalId());

            String validationError = validate(item);

            if (validationError != null) {

                errors.add(
                        new CreateEmployeeBatchRes.RejectedItem(
                                row,
                                externalId,
                                validationError
                        )
                );

                continue;
            }

            try {

                ProcessingResult result;

                try {
                    result = process(item, externalId);

                } catch (DataIntegrityViolationException exception) {

                    if (!employeeRepository
                            .existsByExternalId(externalId)) {
                        throw exception;
                    }

                    result = process(item, externalId);
                }

                switch (result) {
                    case CREATED -> created++;
                    case UPDATED -> updated++;
                    case UNCHANGED -> unchanged++;
                }

            } catch (DataIntegrityViolationException exception) {

                errors.add(
                        new CreateEmployeeBatchRes.RejectedItem(
                                row,
                                externalId,
                                "Registro viola uma restrição de integridade."
                        )
                );
            }
        }

        return new CreateEmployeeBatchRes(
                employees.size(),
                created,
                updated,
                unchanged,
                errors.size(),
                List.copyOf(errors)
        );
    }

    private ProcessingResult process(
            CreateEmployeeBatchCommand.EmployeeItem item,
            String externalId
    ) {

        return transactionTemplate.execute(status -> {

            var existing = employeeRepository
                    .findByExternalIdForUpdate(externalId);

            if (existing.isPresent()) {

                Employee employee = existing.get();

                boolean changed = employee.complementMissingData(
                        item.jobTitle(),
                        item.department()
                );

                if (changed) {

                    employeeRepository.saveAndFlush(employee);

                    return ProcessingResult.UPDATED;
                }

                return ProcessingResult.UNCHANGED;
            }

            Employee employee = new Employee(
                    item.name(),
                    externalId,
                    item.jobTitle(),
                    item.department()
            );

            if (Boolean.FALSE.equals(item.active())) {
                employee.deactivate();
            }

            employeeRepository.saveAndFlush(employee);

            return ProcessingResult.CREATED;
        });
    }

    private static String validate(
            CreateEmployeeBatchCommand.EmployeeItem item
    ) {

        if (item == null) {
            return "Registro não informado.";
        }

        String name = normalize(item.name());
        String externalId = normalize(item.externalId());
        String jobTitle = normalize(item.jobTitle());
        String department = normalize(item.department());

        if (externalId == null) {
            return "Identificador externo é obrigatório.";
        }

        if (name == null) {
            return "Nome do funcionário é obrigatório.";
        }

        if (externalId.length() > 255) {
            return "Identificador externo excede 255 caracteres.";
        }

        if (name.length() > 255) {
            return "Nome excede 255 caracteres.";
        }

        if (jobTitle != null && jobTitle.length() > 255) {
            return "Cargo excede 255 caracteres.";
        }

        if (department != null && department.length() > 255) {
            return "Setor excede 255 caracteres.";
        }

        return null;
    }

    private static String normalize(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.strip();
    }

    private enum ProcessingResult {
        CREATED,
        UPDATED,
        UNCHANGED
    }
}