package com.awal.demo.userPart.users.dto.response;

import com.awal.demo.userPart.enums.RelationShipStatus;

public record VisitedUserProfileDTO(
    Long userId,
    String name,
    String username,
    String bio,
    String profilePicture,
    Long friendshipId,
    RelationShipStatus status
) {}