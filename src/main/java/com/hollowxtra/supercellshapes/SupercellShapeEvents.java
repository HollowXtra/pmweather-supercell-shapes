package com.hollowxtra.supercellshapes;

import dev.protomanly.pmweather.event.GameBusEvents;
import dev.protomanly.pmweather.weather.Storm;
import dev.protomanly.pmweather.weather.WeatherHandler;
import dev.protomanly.pmweather.weather.WeatherHandlerServer;
import dev.protomanly.pmweather.weather.storms.StormTypes;
import java.util.HashSet;
import java.util.Set;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = SupercellShapes.MODID)
public final class SupercellShapeEvents {
    private static final Set<Long> SHAPED_STORMS = new HashSet<>();
    private static int ticks;

    private SupercellShapeEvents() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Pre event) {
        if (!SupercellShapesConfig.AUTO_SHAPE_NATURAL_SUPERCELLS.get()) {
            return;
        }

        ticks += 1;
        if (ticks % SupercellShapesConfig.NATURAL_SHAPE_SCAN_INTERVAL_TICKS.get() != 0) {
            return;
        }

        for (WeatherHandler handler : GameBusEvents.MANAGERS.values()) {
            if (!(handler instanceof WeatherHandlerServer serverHandler)) {
                continue;
            }

            for (Storm storm : handler.getStorms()) {
                if (!canShape(storm) || !SHAPED_STORMS.add(storm.ID)) {
                    continue;
                }

                SupercellShapePreset preset = SupercellShapePreset.pickNatural(storm.ID, storm.position);
                preset.applyTo(storm, false);
                serverHandler.syncStormUpdate(storm);
                SupercellShapes.LOGGER.debug("Assigned {} morphology to natural supercell {}", preset.id(), storm.ID);
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        ticks = 0;
        SHAPED_STORMS.clear();
    }

    public static void markShaped(long stormId) {
        if (stormId > 0) {
            SHAPED_STORMS.add(stormId);
        }
    }

    private static boolean canShape(Storm storm) {
        return storm != null
            && !storm.dead
            && storm.ID > 0
            && storm.position != null
            && storm.is(StormTypes.SUPERCELL);
    }
}
