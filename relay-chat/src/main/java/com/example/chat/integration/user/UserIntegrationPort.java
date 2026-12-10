package com.example.chat.integration.user;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

/**
 * Integration boundary to the external User & Friendship module.
 * Implement this interface as a Spring @Component/@Service delegating to your
 * teammate's UserRepository and FriendshipService/FriendshipRepository.
 */
public interface UserIntegrationPort {

    boolean userExists(Long userId);

    Optional<ExternalUserSummary> findUserSummary(Long userId);

    Map<Long, ExternalUserSummary> findUserSummaries(Collection<Long> userIds);

    boolean areAcceptedFriends(Long userIdA, Long userIdB);
}
