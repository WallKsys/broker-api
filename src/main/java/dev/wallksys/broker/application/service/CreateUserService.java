package dev.wallksys.broker.application.service;

import dev.wallksys.broker.application.port.in.CreateUserUseCase;
import dev.wallksys.broker.application.port.out.AccountRepository;
import dev.wallksys.broker.domain.model.CreatedUser;
import org.springframework.transaction.annotation.Transactional;

public class CreateUserService implements CreateUserUseCase {

    private final AccountRepository userWriter;

    public CreateUserService(AccountRepository userWriter) {
        this.userWriter = userWriter;
    }

    @Override
    @Transactional
    public CreatedUser create(String email) {
        return userWriter.create(email);
    }
}
