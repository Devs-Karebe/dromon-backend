package dromon.api.backend.modules.identity.ucs;

import dromon.api.backend.core.exceptions.BadRequestException;
import dromon.api.backend.core.exceptions.BusinessException;
import dromon.api.backend.core.exceptions.ResourceNotFoundException;
import dromon.api.backend.modules.employee.repository.EmployeeRepository;
import dromon.api.backend.modules.identity.cmds.UpdateUserCommand;
import dromon.api.backend.modules.identity.enums.UserRole;
import dromon.api.backend.modules.identity.repository.UserRepository;
import dromon.api.backend.modules.identity.service.SessionRevocationService;
import dromon.api.backend.modules.worklocation.repository.WorkLocationRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Component
class UC_UpdateUserImpl implements UC_UpdateUser {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final WorkLocationRepository workLocationRepository;
    private final SessionRevocationService sessionRevocationService;

    UC_UpdateUserImpl(
            UserRepository userRepository,
            EmployeeRepository employeeRepository,
            WorkLocationRepository workLocationRepository,
            SessionRevocationService sessionRevocationService
    ) {
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.workLocationRepository = workLocationRepository;
        this.sessionRevocationService = sessionRevocationService;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public void execute(UpdateUserCommand command) {

        var user = userRepository
                .findById(command.userId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuário não encontrado."
                ));

        if (user.getRole() != UserRole.SEGMENT_CLERK) {
            throw new AccessDeniedException(
                    "Somente contas de apontadores podem ser alteradas."
            );
        }

        if (command.active() == null
                && command.workLocationId() == null) {
            throw new BadRequestException(
                    "Nenhuma alteração foi informada."
            );
        }

        boolean locationChanged = command.workLocationId() != null
                && !Objects.equals(
                command.workLocationId(),
                user.getWorkLocationId()
        );

        boolean statusChanged = command.active() != null
                && command.active() != user.isActive();

        if (locationChanged) {

            var workLocation = workLocationRepository
                    .findById(command.workLocationId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Local de trabalho não encontrado."
                    ));

            if (!workLocation.isActive()) {
                throw new BusinessException(
                        "Local de trabalho está inativo."
                );
            }

            user.changeWorkLocation(
                    command.workLocationId()
            );
        }

        if (statusChanged) {

            if (command.active()) {

                validateActivation(
                        user.getEmployeeId(),
                        user.getWorkLocationId()
                );

                user.activate();

            } else {
                user.deactivate();
            }
        }

        if (locationChanged || statusChanged) {

            userRepository.save(user);

            sessionRevocationService.revokeAllAfterCommit(
                    user.getId()
            );
        }
    }

    private void validateActivation(
            java.util.UUID employeeId,
            java.util.UUID workLocationId
    ) {
        var employee = employeeRepository
                .findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Funcionário não encontrado."
                ));

        if (!employee.isActive()) {
            throw new BusinessException(
                    "Funcionário está inativo."
            );
        }

        var workLocation = workLocationRepository
                .findById(workLocationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Local de trabalho não encontrado."
                ));

        if (!workLocation.isActive()) {
            throw new BusinessException(
                    "Local de trabalho está inativo."
            );
        }
    }
}