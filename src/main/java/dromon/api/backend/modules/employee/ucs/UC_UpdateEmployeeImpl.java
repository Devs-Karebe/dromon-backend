package dromon.api.backend.modules.employee.ucs;

import dromon.api.backend.core.exceptions.BadRequestException;
import dromon.api.backend.core.exceptions.ConflictException;
import dromon.api.backend.core.exceptions.ResourceNotFoundException;
import dromon.api.backend.modules.employee.cmds.UpdateEmployeeCommand;
import dromon.api.backend.modules.employee.repository.EmployeeRepository;
import dromon.api.backend.modules.identity.repository.UserRepository;
import dromon.api.backend.modules.identity.service.SessionRevocationService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class UC_UpdateEmployeeImpl implements UC_UpdateEmployee {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final SessionRevocationService sessionRevocationService;

    UC_UpdateEmployeeImpl(
            EmployeeRepository employeeRepository,
            UserRepository userRepository,
            SessionRevocationService sessionRevocationService
    ) {
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.sessionRevocationService = sessionRevocationService;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public void execute(UpdateEmployeeCommand command) {

        var employee = employeeRepository
                .findById(command.employeeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Funcionário não encontrado."
                ));

        if (command.name() == null
                && command.externalId() == null
                && command.jobTitle() == null
                && command.department() == null
                && command.active() == null) {

            throw new BadRequestException(
                    "Nenhuma alteração foi informada."
            );
        }

        if (command.name() != null) {

            if (command.name().isBlank()) {
                throw new BadRequestException(
                        "O nome não pode ser vazio."
                );
            }

            employee.rename(command.name());
        }

        if (command.externalId() != null) {

            if (command.externalId().isBlank()) {
                throw new BadRequestException(
                        "O identificador externo não pode ser vazio."
                );
            }

            String externalId = command.externalId().strip();

            employeeRepository.findByExternalId(externalId)
                    .filter(existing ->
                            !existing.getId().equals(employee.getId()))
                    .ifPresent(existing -> {
                        throw new ConflictException(
                                "Identificador externo já cadastrado."
                        );
                    });

            employee.changeExternalId(externalId);
        }

        if (command.jobTitle() != null) {
            employee.changeJobTitle(command.jobTitle());
        }

        if (command.department() != null) {
            employee.changeDepartment(command.department());
        }

        if (command.active() != null) {

            if (command.active()) {

                employee.activate();

            } else {

                employee.deactivate();

                userRepository.findByEmployeeId(employee.getId())
                        .ifPresent(user -> {

                            user.deactivate();
                            userRepository.save(user);

                            sessionRevocationService
                                    .revokeAllAfterCommit(user.getId());
                        });
            }
        }

        employeeRepository.save(employee);
    }
}