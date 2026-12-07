package dromon.api.backend.modules.employee.service;

import dromon.api.backend.modules.employee.cmds.*;
import dromon.api.backend.modules.employee.dtos.*;
import dromon.api.backend.modules.employee.ucs.*;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class EmployeeService {

    private final UC_CreateEmployee createEmployee;
    private final UC_UpdateEmployee updateEmployee;
    private final UC_ListEmployee listEmployee;
    private final UC_CreateEmployeeBatch createEmployeesBatch;

    public EmployeeService(
            UC_CreateEmployee createEmployee,
            UC_UpdateEmployee updateEmployee,
            UC_ListEmployee listEmployees,
            UC_CreateEmployeeBatch createEmployeesBatch
    ) {
        this.createEmployee = createEmployee;
        this.updateEmployee = updateEmployee;
        this.listEmployee = listEmployees;
        this.createEmployeesBatch = createEmployeesBatch;
    }

    public EmployeeRes createEmployee(
            CreateEmployeeReq request
    ) {
        return createEmployee.execute(
                new CreateEmployeeCommand(
                        request.name(),
                        request.externalId(),
                        request.jobTitle(),
                        request.department()
                )
        );
    }

    public CreateEmployeeBatchRes createEmployeesBatch(
            CreateEmployeeBatchReq request
    ) {
        return createEmployeesBatch.execute(
                new CreateEmployeeBatchCommand(
                        request.employees()
                                .stream()
                                .map(item -> item == null
                                        ? null
                                        : new CreateEmployeeBatchCommand.EmployeeItem(
                                        item.name(),
                                        item.externalId(),
                                        item.jobTitle(),
                                        item.department(),
                                        item.active()
                                ))
                                .toList()
                )
        );
    }

    public void updateEmployee(
            UUID employeeId,
            UpdateEmployeeReq request
    ) {
        updateEmployee.execute(
                new UpdateEmployeeCommand(
                        employeeId,
                        request.name(),
                        request.externalId(),
                        request.jobTitle(),
                        request.department(),
                        request.active()
                )
        );
    }

    public Page<EmployeeRes> listEmployees(
            String name,
            Boolean active,
            int page,
            int size
    ) {
        return listEmployee.execute(
                new ListEmployeesCommand(
                        name,
                        active,
                        page,
                        size
                )
        );
    }
}