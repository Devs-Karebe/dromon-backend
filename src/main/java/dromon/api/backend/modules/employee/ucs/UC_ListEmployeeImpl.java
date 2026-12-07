package dromon.api.backend.modules.employee.ucs;



import dromon.api.backend.core.exceptions.BadRequestException;
import dromon.api.backend.modules.employee.cmds.ListEmployeesCommand;
import dromon.api.backend.modules.employee.domain.Employee;
import dromon.api.backend.modules.employee.dtos.EmployeeRes;
import dromon.api.backend.modules.employee.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class UC_ListEmployeeImpl implements UC_ListEmployee {

    private final EmployeeRepository employeeRepository;

    UC_ListEmployeeImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('MEAL_LEADER', 'SEGMENT_CLERK')")
    public Page<EmployeeRes> execute(
            ListEmployeesCommand command
    ) {

        if (command.page() < 0
                || command.size() < 1
                || command.size() > 100) {

            throw new BadRequestException(
                    "Parâmetros de paginação inválidos."
            );
        }

        boolean isClerk = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_SEGMENT_CLERK"));

        Boolean active = isClerk
                ? Boolean.TRUE
                : command.active();

        String name = command.name() == null
                ? ""
                : command.name().strip();

        var pageable = PageRequest.of(
                command.page(),
                command.size(),
                Sort.by("name").ascending()
                        .and(Sort.by("id").ascending())
        );

        Page<Employee> employees;

        if (active == null) {

            employees = name.isBlank()
                    ? employeeRepository.findAll(pageable)
                    : employeeRepository
                    .findAllByNameContainingIgnoreCase(
                            name, pageable
                    );

        } else {

            employees = name.isBlank()
                    ? employeeRepository.findAllByActive(
                    active, pageable
            )
                    : employeeRepository
                    .findAllByActiveAndNameContainingIgnoreCase(
                            active, name, pageable
                    );
        }

        return employees.map(employee -> isClerk
                ? EmployeeRes.minimal(employee)
                : EmployeeRes.from(employee));
    }
}
