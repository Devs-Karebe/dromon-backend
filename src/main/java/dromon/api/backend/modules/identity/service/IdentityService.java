package dromon.api.backend.modules.identity.service;

import dromon.api.backend.modules.identity.cmds.*;
import dromon.api.backend.modules.identity.dtos.*;
import dromon.api.backend.modules.identity.ucs.*;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

@Service
public class IdentityService {

    private final UC_CreateUser createUser;
    private final UC_Login login;
    private final UC_Logout logout;
    private final UC_GetCurrentUser getCurrentUser;
    private final UC_ChangePassword changePassword;
    private final UC_ResetPassword resetPassword;
    private final UC_UpdateUser updateUser;
    private final UC_ListUser listUsers;

    private final SecureRandom secureRandom = new SecureRandom();

    public IdentityService(
            UC_CreateUser createUser,
            UC_Login login,
            UC_Logout logout,
            UC_GetCurrentUser getCurrentUser,
            UC_ChangePassword changePassword,
            UC_ResetPassword resetPassword,
            UC_UpdateUser updateUser,
            UC_ListUser listUsers
    ) {
        this.createUser = createUser;
        this.login = login;
        this.logout = logout;
        this.getCurrentUser = getCurrentUser;
        this.changePassword = changePassword;
        this.resetPassword = resetPassword;
        this.updateUser = updateUser;
        this.listUsers = listUsers;
    }

    public TemporaryPasswordRes createUser(
            CreateUserReq request
    ) {
        String temporaryPassword = generateTemporaryPassword();

        UUID userId = createUser.execute(
                new CreateUserCommand(
                        request.employeeId(),
                        request.workLocationId(),
                        request.login(),
                        temporaryPassword
                )
        );

        return new TemporaryPasswordRes(
                userId,
                temporaryPassword
        );
    }

    public LoginUserRes login(LoginUserReq request) {
        return login.execute(
                new LoginCommand(
                        request.login(),
                        request.password()
                )
        );
    }

    public void logout() {
        logout.execute();
    }

    public CurrentUserRes getCurrentUser() {
        return getCurrentUser.execute();
    }

    public void changePassword(
            ChangePasswordReq request
    ) {
        changePassword.execute(
                new ChangePasswordCommand(
                        request.currentPassword(),
                        request.newPassword()
                )
        );
    }

    public TemporaryPasswordRes resetPassword(UUID userId) {

        String temporaryPassword = generateTemporaryPassword();

        resetPassword.execute(
                new ResetPasswordCommand(
                        userId,
                        temporaryPassword
                )
        );

        return new TemporaryPasswordRes(
                userId,
                temporaryPassword
        );
    }

    public void updateUser(
            UUID userId,
            UpdateUserReq request
    ) {
        updateUser.execute(
                new UpdateUserCommand(
                        userId,
                        request.workLocationId(),
                        request.active()
                )
        );
    }

    public Page<UserRes> listUsers(
            int page,
            int size
    ) {
        return listUsers.execute(
                new ListUserCommand(page, size)
        );
    }

    private String generateTemporaryPassword() {

        byte[] bytes = new byte[18];

        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }
}