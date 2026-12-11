package org.betonquest.betonquest.schedule.impl.gametime;

import org.betonquest.betonquest.api.service.schedule.GameTimeService;
import org.bukkit.World;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GameTimeScheduleConfigTest {

    @Test
    void applies_configured_epoch_to_source_time() {
        final World world = mock(World.class);
        final LocalDateTime sourceTime = LocalDateTime.of(0, 1, 2, 6, 0);
        final GameTimeService gameTimeService = mock(GameTimeService.class);
        when(gameTimeService.getTime("minecraft", world)).thenReturn(sourceTime);
        final GameTimeScheduleConfig config = new GameTimeScheduleConfig(world, "minecraft", LocalDate.of(2000, 2, 28), Set.of());

        assertEquals(LocalDateTime.of(2000, 2, 29, 6, 0), config.currentTime(gameTimeService),
                "The configured epoch should apply the leap-day calendar projection");
    }
}
