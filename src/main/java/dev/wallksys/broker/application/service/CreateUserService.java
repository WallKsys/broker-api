package dev.wallksys.broker.application.service;

import dev.wallksys.broker.application.port.in.CreateUserUseCase;
import dev.wallksys.broker.application.port.out.UserWriter;
import dev.wallksys.broker.domain.model.CreatedUser;
import org.springframework.transaction.annotation.Transactional;

public class CreateUserService implements CreateUserUseCase {

    private final UserWriter userWriter;

    public CreateUserService(UserWriter userWriter) {
        this.userWriter = userWriter;
    }

    @Override
    @Transactional
    public CreatedUser create(String email) {
        return userWriter.create(email);
    }
}
