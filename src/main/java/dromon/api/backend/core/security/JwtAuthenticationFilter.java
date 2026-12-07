package dromon.api.backend.core.security;

import com.auth0.jwt.interfaces.DecodedJWT;

import dromon.api.backend.core.exceptions.InvalidTokenException;
import dromon.api.backend.core.jwt.JwtService;
import dromon.api.backend.modules.identity.repository.UserRepository;

import dromon.api.backend.modules.identity.service.SessionRevocationService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final SessionRevocationService sessionRevocationService;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserRepository userRepository,
            SessionRevocationService sessionRevocationService
    ) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.sessionRevocationService = sessionRevocationService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return "POST".equals(request.getMethod())
                && "/auth/login".equals(request.getServletPath());
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader(AUTHORIZATION_HEADER);

        if (authHeader == null
                || !authHeader.startsWith(BEARER_PREFIX)) {

            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = authHeader.substring(BEARER_PREFIX.length());

            DecodedJWT jwt = jwtService.validateToken(token);

            String login = jwt.getSubject();
            String tokenId = jwt.getId();

            if (login == null
                    || tokenId == null
                    || jwt.getIssuedAt() == null
                    || jwt.getExpiresAt() == null) {

                reject(response);
                return;
            }

            Instant issuedAt = jwt.getIssuedAt().toInstant();
            Instant expiration = jwt.getExpiresAt().toInstant();

            var user = userRepository.findByLogin(login)
                    .orElse(null);

            if (user == null || !user.isActive()) {
                reject(response);
                return;
            }

            if (sessionRevocationService.isRevoked(
                    tokenId,
                    user.getId(),
                    issuedAt
            )) {
                reject(response);
                return;
            }

            String path = request.getServletPath();

            boolean passwordChangeAllowed =
                    ("POST".equals(request.getMethod())
                            && "/auth/change-password".equals(path))
                            || ("POST".equals(request.getMethod())
                            && "/auth/logout".equals(path))
                            || ("GET".equals(request.getMethod())
                            && "/auth/me".equals(path));

            if (user.isMustChangePassword()
                    && !passwordChangeAllowed) {

                SecurityContextHolder.clearContext();

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Password change required"
                );

                return;
            }

            var authorities = List.of(
                    new SimpleGrantedAuthority(
                            "ROLE_" + user.getRole().name()
                    )
            );

            var authentication =
                    new UsernamePasswordAuthenticationToken(
                            user.getLogin(),
                            null,
                            authorities
                    );

            authentication.setDetails(
                    new WebAuthenticationDetailsSource()
                            .buildDetails(request)
            );

            request.setAttribute("jwt.id", tokenId);
            request.setAttribute("jwt.expiration", expiration);

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

        } catch (InvalidTokenException exception) {
            reject(response);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void reject(HttpServletResponse response)
            throws IOException {

        SecurityContextHolder.clearContext();

        response.sendError(
                HttpServletResponse.SC_UNAUTHORIZED,
                "Invalid or expired token"
        );
    }
}