package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.Account;
import dev.wallksys.broker.domain.model.UserId;

import java.util.Optional;

public interface AccountReader {

    Optional<Account> find(UserId userId);
}
