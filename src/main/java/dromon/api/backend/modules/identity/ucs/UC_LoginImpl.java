package dromon.api.backend.modules.identity.ucs;

import dromon.api.backend.core.jwt.JwtService;
import dromon.api.backend.modules.identity.cmds.LoginCommand;
import dromon.api.backend.modules.identity.dtos.LoginUserRes;
import dromon.api.backend.modules.identity.repository.UserRepository;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class UC_LoginImpl implements UC_Login {

    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    UC_LoginImpl(
            UserRepository userRepository,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional(readOnly = true)
    public LoginUserRes execute(LoginCommand command) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                command.login(),
                                command.password()
                        )
                );

        var user = userRepository
                .findByLogin(authentication.getName())
                .orElseThrow(() -> new BadCredentialsException(
                        "Credenciais inválidas."
                ));

        if (!user.isActive()) {
            throw new DisabledException(
                    "Conta indisponível."
            );
        }

        String accessToken = jwtService.generateToken(
                user.getLogin()
        );

        return new LoginUserRes(
                user.getId(),
                user.getLogin(),
                user.getRole(),
                accessToken,
                "Bearer",
                jwtService.extractExpiration(accessToken),
                user.isMustChangePassword()
        );
    }
}