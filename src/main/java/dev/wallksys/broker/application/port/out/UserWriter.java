package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.CreatedUser;

public interface UserWriter {

    CreatedUser create(String email);
}
