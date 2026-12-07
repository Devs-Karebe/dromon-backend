package dromon.api.backend.modules.identity.ucs;

import dromon.api.backend.modules.identity.cmds.CreateUserCommand;

import java.util.UUID;

public interface UC_CreateUser {
    UUID execute(CreateUserCommand   command);
}