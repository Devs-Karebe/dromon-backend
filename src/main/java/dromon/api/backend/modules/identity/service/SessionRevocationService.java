package dromon.api.backend.modules.identity.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SessionRevocationService {

    private final HttpServletRequest request;

    private final Map<String, Instant> revokedTokens =
            new ConcurrentHashMap<>();

    private final Map<UUID, Instant> revokedUsers =
            new ConcurrentHashMap<>();

    public SessionRevocationService(
            HttpServletRequest request
    ) {
        this.request = request;
    }

    public void revokeCurrentSession() {

        String tokenId =
                (String) request.getAttribute("jwt.id");

        Instant expiration =
                (Instant) request.getAttribute("jwt.expiration");

        if (tokenId == null || expiration == null) {
            throw new IllegalStateException(
                    "Token não identificado."
            );
        }

        revokedTokens.put(tokenId, expiration);

        SecurityContextHolder.clearContext();

        removeExpiredTokens();
    }

    public void revokeAll(UUID userId) {

        revokedUsers.merge(
                userId,
                Instant.now(),
                (previous, current) ->
                        previous.isAfter(current)
                                ? previous
                                : current
        );
    }

    public void revokeAllAfterCommit(UUID userId) {

        if (!TransactionSynchronizationManager
                .isSynchronizationActive()) {

            revokeAll(userId);
            return;
        }

        TransactionSynchronizationManager
                .registerSynchronization(
                        new TransactionSynchronization() {

                            @Override
                            public void afterCommit() {
                                revokeAll(userId);
                            }
                        }
                );
    }

    public boolean isRevoked(
            String tokenId,
            UUID userId,
            Instant issuedAt
    ) {

        removeExpiredTokens();

        Instant revokedAt = revokedUsers.get(userId);

        return revokedTokens.containsKey(tokenId)
                || (revokedAt != null
                && !issuedAt.isAfter(revokedAt));
    }

    private void removeExpiredTokens() {

        Instant now = Instant.now();

        revokedTokens.entrySet().removeIf(
                entry -> !entry.getValue().isAfter(now)
        );
    }
}