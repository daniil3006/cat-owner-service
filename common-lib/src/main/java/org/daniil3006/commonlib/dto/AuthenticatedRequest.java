package org.daniil3006.commonlib.dto;

public record AuthenticatedRequest<T>(
        T payload,
        Long userId,
        String role
) {
}
