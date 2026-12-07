package dromon.api.backend.modules.worklocation.service;

import dromon.api.backend.modules.worklocation.cmds.CreateWorkLocationBatchCommand;
import dromon.api.backend.modules.worklocation.cmds.CreateWorkLocationCommand;
import dromon.api.backend.modules.worklocation.cmds.ListWorkLocationCommand;
import dromon.api.backend.modules.worklocation.cmds.UpdateWorkLocationCommand;
import dromon.api.backend.modules.worklocation.dtos.*;
import dromon.api.backend.modules.worklocation.ucs.UC_CreateWorkLocation;
import dromon.api.backend.modules.worklocation.ucs.UC_CreateWorkLocationBatch;
import dromon.api.backend.modules.worklocation.ucs.UC_ListWorkLocation;
import dromon.api.backend.modules.worklocation.ucs.UC_UpdateWorkLocation;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class WorkLocationService {

    private final UC_CreateWorkLocation createWorkLocation;
    private final UC_UpdateWorkLocation updateWorkLocation;
    private final UC_ListWorkLocation listWorkLocations;
    private final UC_CreateWorkLocationBatch createWorkLocationsBatch;

    public WorkLocationService(
            UC_CreateWorkLocation createWorkLocation,
            UC_UpdateWorkLocation updateWorkLocation,
            UC_ListWorkLocation listWorkLocations,
            UC_CreateWorkLocationBatch createWorkLocationsBatch
    ) {
        this.createWorkLocation = createWorkLocation;
        this.updateWorkLocation = updateWorkLocation;
        this.listWorkLocations = listWorkLocations;
        this.createWorkLocationsBatch = createWorkLocationsBatch;
    }

    public WorkLocationRes createWorkLocation(
            CreateWorkLocationReq request
    ) {
        return createWorkLocation.execute(
                new CreateWorkLocationCommand(
                        request.name()
                )
        );
    }

    public CreateWorkLocationBatchRes createWorkLocationsBatch(
            CreateWorkLocationBatchReq request
    ) {
        return createWorkLocationsBatch.execute(
                new CreateWorkLocationBatchCommand(
                        request.workLocations()
                                .stream()
                                .map(item -> item == null
                                        ? null
                                        : new CreateWorkLocationCommand(
                                        item.name()
                                ))
                                .toList()
                )
        );
    }

    public void updateWorkLocation(
            UUID workLocationId,
            UpdateWorkLocationReq request
    ) {
        updateWorkLocation.execute(
                new UpdateWorkLocationCommand(
                        workLocationId,
                        request.name(),
                        request.active()
                )
        );
    }

    public Page<WorkLocationRes> listWorkLocations(
            String name,
            Boolean active,
            int page,
            int size
    ) {
        return listWorkLocations.execute(
                new ListWorkLocationCommand(
                        name,
                        active,
                        page,
                        size
                )
        );
    }
}