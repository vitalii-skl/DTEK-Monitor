package dev.vitalii.dtekmonitor;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;

@SpringBootTest
public abstract class BaseIntegrationTest {

    @ServiceConnection
    protected static final PostgreSQLContainer<?> postgres;


    static {
        postgres = new PostgreSQLContainer<>("postgres:18.6-alpine");
        postgres.start();
    }
}
