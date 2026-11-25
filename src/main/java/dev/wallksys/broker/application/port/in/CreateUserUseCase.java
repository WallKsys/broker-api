package dev.wallksys.broker.application.port.in;

import dev.wallksys.broker.domain.model.CreatedUser;

public interface CreateUserUseCase {

    CreatedUser create(String email);
}
