package dev.wallksys.broker.infrastructure.adapter.out.persistence;

import dev.wallksys.broker.application.port.in.InternalToolsUseCase;
import dev.wallksys.broker.domain.model.CreatedUser;
import dev.wallksys.broker.domain.model.UserId;
import dev.wallksys.broker.support.IntegrationTest;
import dev.wallksys.broker.support.SeedData;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@IntegrationTest
@Tag("integration")
class JdbcAccountRepositoryCreateUserIT {

    @Autowired
    JdbcClient jdbc;

    @Autowired
    InternalToolsUseCase createUser;

    @Test
    @Tag("CU-I.08")
    @Transactional
    void createsUsersWithIncrementingAccountNumbers() {
        SeedData.reset(jdbc);

        assertThat(createUser.createUser("demo@test.com"))
                .isEqualTo(new CreatedUser(new UserId(5), "demo@test.com", "10005"));
        assertThat(createUser.createUser("second@test.com"))
                .isEqualTo(new CreatedUser(new UserId(6), "second@test.com", "10006"));
    }
}
