package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.Account;
import dev.wallksys.broker.domain.model.CreatedUser;
import dev.wallksys.broker.domain.model.UserId;

import java.util.Optional;

/** The users table. */
public interface AccountRepository {

    /** Reads the user row with SELECT ... FOR UPDATE: the lock lasts until the transaction ends (TEC-16). */
    Optional<Account> lock(UserId userId);

    Optional<Account> find(UserId userId);

    CreatedUser create(String email);
}
