package dev.wallksys.broker.application.service;

import dev.wallksys.broker.application.port.in.RestoreSeedDataUseCase;
import dev.wallksys.broker.application.port.out.SeedDataRestorer;
import org.springframework.transaction.annotation.Transactional;

public class RestoreSeedDataService implements RestoreSeedDataUseCase {

    private final SeedDataRestorer seedDataRestorer;

    public RestoreSeedDataService(SeedDataRestorer seedDataRestorer) {
        this.seedDataRestorer = seedDataRestorer;
    }

    @Override
    @Transactional
    public void restore() {
        seedDataRestorer.restore();
    }
}
