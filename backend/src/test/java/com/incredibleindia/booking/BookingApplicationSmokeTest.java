package com.incredibleindia.booking;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class BookingApplicationSmokeTest {
    @Test
    void applicationContextStartsAgainstMigratedPostgresSchema() {
        // Context startup validates Flyway migrations, Hibernate mappings and security wiring.
    }
}
