package dromon.api.backend.modules.employee.ucs;

import dromon.api.backend.core.exceptions.BadRequestException;
import dromon.api.backend.core.exceptions.ConflictException;
import dromon.api.backend.modules.employee.cmds.CreateEmployeeCommand;
import dromon.api.backend.modules.employee.domain.Employee;
import dromon.api.backend.modules.employee.dtos.EmployeeRes;
import dromon.api.backend.modules.employee.repository.EmployeeRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class UC_CreateEmployeeImpl implements UC_CreateEmployee {

    private final EmployeeRepository employeeRepository;

    UC_CreateEmployeeImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public EmployeeRes execute(CreateEmployeeCommand command) {

        if (command.name() == null
                || command.name().isBlank()) {
            throw new BadRequestException(
                    "O nome é obrigatório."
            );
        }

        if (command.externalId() == null
                || command.externalId().isBlank()) {
            throw new BadRequestException(
                    "O identificador externo é obrigatório."
            );
        }

        String externalId = command.externalId().strip();

        if (employeeRepository.existsByExternalId(externalId)) {
            throw new ConflictException(
                    "Funcionário já cadastrado."
            );
        }

        Employee employee = new Employee(
                command.name(),
                externalId,
                command.jobTitle(),
                command.department()
        );

        return EmployeeRes.from(
                employeeRepository.save(employee)
        );
    }
}