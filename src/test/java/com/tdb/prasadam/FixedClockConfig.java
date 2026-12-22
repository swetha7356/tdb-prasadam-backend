package com.tdb.prasadam;

import com.tdb.prasadam.config.ClockConfig;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/** Fixes "now" at 22 Dec 2026 10:00 IST so date rules give the same result on every run. */
@TestConfiguration
public class FixedClockConfig {

    public static final LocalDate TODAY = LocalDate.of(2026, 12, 22);
    public static final Instant NOW = ZonedDateTime.of(2026, 12, 22, 10, 0, 0, 0, ClockConfig.IST).toInstant();

    @Bean
    @Primary
    public Clock fixedClock() {
        return Clock.fixed(NOW, ClockConfig.IST);
    }
}
