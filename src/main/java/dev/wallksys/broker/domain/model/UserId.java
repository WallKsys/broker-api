package dev.wallksys.broker.domain.model;

import dev.wallksys.broker.domain.exception.InvalidRequestException;

public record UserId(long value) {

    public UserId {
        if (value < 1 || value > Integer.MAX_VALUE) {
            throw new InvalidRequestException("User id must be between 1 and 2147483647.");
        }
    }
}
