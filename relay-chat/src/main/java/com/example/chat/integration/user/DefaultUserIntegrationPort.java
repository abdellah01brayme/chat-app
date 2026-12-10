package com.example.chat.integration.user;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

/**
 * Default fallback adapter when no external UserIntegrationPort bean is registered yet.
 * Wire your teammate's User and Friendship services by registering a primary bean
 * implementing {@link UserIntegrationPort}.
 */
@Component
@ConditionalOnMissingBean(UserIntegrationPort.class)
public class DefaultUserIntegrationPort implements UserIntegrationPort {

    @Override
    public boolean userExists(Long userId) {
        return false;
    }

    @Override
    public Optional<ExternalUserSummary> findUserSummary(Long userId) {
        return Optional.empty();
    }

    @Override
    public Map<Long, ExternalUserSummary> findUserSummaries(Collection<Long> userIds) {
        return Collections.emptyMap();
    }

    @Override
    public boolean areAcceptedFriends(Long userIdA, Long userIdB) {
        return false;
    }
}
