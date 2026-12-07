package dromon.api.backend.modules.identity.ucs;

import dromon.api.backend.core.exceptions.BadRequestException;
import dromon.api.backend.core.exceptions.BusinessException;
import dromon.api.backend.core.exceptions.ConflictException;
import dromon.api.backend.core.exceptions.ResourceNotFoundException;
import dromon.api.backend.modules.employee.repository.EmployeeRepository;
import dromon.api.backend.modules.identity.cmds.CreateUserCommand;
import dromon.api.backend.modules.identity.domain.User;
import dromon.api.backend.modules.identity.enums.UserRole;
import dromon.api.backend.modules.identity.repository.UserRepository;
import dromon.api.backend.modules.worklocation.repository.WorkLocationRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
class UC_CreateUserImpl implements UC_CreateUser {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final WorkLocationRepository workLocationRepository;
    private final PasswordEncoder passwordEncoder;

    UC_CreateUserImpl(
            UserRepository userRepository,
            EmployeeRepository employeeRepository,
            WorkLocationRepository workLocationRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.workLocationRepository = workLocationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public UUID execute(CreateUserCommand command) {

        if (userRepository.existsByLogin(command.login())) {
            throw new ConflictException(
                    "Login já está em uso."
            );
        }

        if (userRepository.existsByEmployeeId(command.employeeId())) {
            throw new ConflictException(
                    "Funcionário já possui uma conta."
            );
        }

        var employee = employeeRepository
                .findById(command.employeeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Funcionário não encontrado."
                ));

        if (!employee.isActive()) {
            throw new BusinessException(
                    "Funcionário está inativo."
            );
        }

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

        String passwordHash = passwordEncoder.encode(
                command.temporaryPassword()
        );

        User user = new User(
                command.employeeId(),
                command.workLocationId(),
                command.login(),
                passwordHash,
                UserRole.SEGMENT_CLERK
        );

        return userRepository.save(user).getId();
    }
}