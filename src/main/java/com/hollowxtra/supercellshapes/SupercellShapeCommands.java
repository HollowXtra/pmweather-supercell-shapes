package com.hollowxtra.supercellshapes;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import dev.protomanly.pmweather.event.GameBusEvents;
import dev.protomanly.pmweather.weather.Storm;
import dev.protomanly.pmweather.weather.WeatherHandler;
import dev.protomanly.pmweather.weather.WeatherHandlerServer;
import dev.protomanly.pmweather.weather.storms.StormTypes;
import java.util.stream.Collectors;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.nullved.pmweatherapi.storm.StormBuilder;

@EventBusSubscriber(modid = SupercellShapes.MODID)
public final class SupercellShapeCommands {
    private static final SuggestionProvider<CommandSourceStack> PRESET_SUGGESTIONS =
        (context, builder) -> SharedSuggestionProvider.suggest(SupercellShapePreset.ids(), builder);

    private static final DynamicCommandExceptionType UNKNOWN_PRESET =
        new DynamicCommandExceptionType(name -> Component.literal("Unknown supercell shape preset: " + name));

    private static final SimpleCommandExceptionType NO_WEATHER_HANDLER =
        new SimpleCommandExceptionType(Component.literal("PMWeather does not have a weather handler for this dimension."));

    private static final SimpleCommandExceptionType NO_SUPERCELL_NEARBY =
        new SimpleCommandExceptionType(Component.literal("No PMWeather supercell was found in range."));

    private SupercellShapeCommands() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(commandRoot("supercellshapes"));
        dispatcher.register(commandRoot("scshape"));
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> commandRoot(String name) {
        return literal(name)
            .requires(source -> source.hasPermission(2))
            .then(literal("list")
                .executes(context -> list(context.getSource())))
            .then(literal("spawn")
                .then(argument("preset", StringArgumentType.word())
                    .suggests(PRESET_SUGGESTIONS)
                    .executes(context -> spawn(
                        context.getSource(),
                        preset(context.getArgument("preset", String.class)),
                        SupercellShapesConfig.DEFAULT_SPAWN_DISTANCE.get(),
                        true,
                        false
                    ))
                    .then(argument("distance", DoubleArgumentType.doubleArg(128.0D, 4096.0D))
                        .executes(context -> spawn(
                            context.getSource(),
                            preset(context.getArgument("preset", String.class)),
                            DoubleArgumentType.getDouble(context, "distance"),
                            true,
                            false
                        ))
                        .then(argument("aimAtPlayer", BoolArgumentType.bool())
                            .executes(context -> spawn(
                                context.getSource(),
                                preset(context.getArgument("preset", String.class)),
                                DoubleArgumentType.getDouble(context, "distance"),
                                BoolArgumentType.getBool(context, "aimAtPlayer"),
                                false
                            ))
                            .then(argument("visualOnly", BoolArgumentType.bool())
                                .executes(context -> spawn(
                                    context.getSource(),
                                    preset(context.getArgument("preset", String.class)),
                                    DoubleArgumentType.getDouble(context, "distance"),
                                    BoolArgumentType.getBool(context, "aimAtPlayer"),
                                    BoolArgumentType.getBool(context, "visualOnly")
                                )))))))
            .then(literal("reshape")
                .then(argument("preset", StringArgumentType.word())
                    .suggests(PRESET_SUGGESTIONS)
                    .executes(context -> reshape(
                        context.getSource(),
                        preset(context.getArgument("preset", String.class)),
                        SupercellShapesConfig.DEFAULT_RESHAPE_RADIUS.get()
                    ))
                    .then(argument("radius", DoubleArgumentType.doubleArg(64.0D, 8192.0D))
                        .executes(context -> reshape(
                            context.getSource(),
                            preset(context.getArgument("preset", String.class)),
                            DoubleArgumentType.getDouble(context, "radius")
                        )))));
    }

    private static SupercellShapePreset preset(String id) throws CommandSyntaxException {
        return SupercellShapePreset.byId(id).orElseThrow(() -> UNKNOWN_PRESET.create(id));
    }

    private static int list(CommandSourceStack source) {
        String names = SupercellShapePreset.sortedValues().stream()
            .map(SupercellShapePreset::id)
            .collect(Collectors.joining(", "));
        source.sendSuccess(() -> Component.literal("Supercell shape presets: " + names), false);
        return SupercellShapePreset.values().length;
    }

    private static int spawn(
        CommandSourceStack source,
        SupercellShapePreset preset,
        double distance,
        boolean aimAtPlayer,
        boolean visualOnly
    ) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        WeatherHandlerServer handler = weatherHandler(player.serverLevel());
        Vec3 heading = horizontalLook(player);
        Vec3 spawnPos = player.position().add(heading.scale(distance));

        Storm storm = preset.configure(new StormBuilder(handler, StormTypes.SUPERCELL, spawnPos).visualOnly(visualOnly)).build();
        preset.applyTo(storm, true);
        storm.visualOnly = visualOnly;
        storm.velocity = velocityFor(preset, heading, spawnPos, player.position(), aimAtPlayer);

        handler.addStorm(storm);
        handler.syncStormNew(storm);
        SupercellShapeEvents.markShaped(storm.ID);

        source.sendSuccess(
            () -> Component.literal("Spawned " + preset.displayName() + " supercell at " + Math.round(distance) + " blocks."),
            true
        );
        return 1;
    }

    private static int reshape(CommandSourceStack source, SupercellShapePreset preset, double radius) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        WeatherHandlerServer handler = weatherHandler(player.serverLevel());
        Storm storm = nearestSupercell(handler, player.position(), radius);

        preset.applyTo(storm, true);
        handler.syncStormUpdate(storm);
        SupercellShapeEvents.markShaped(storm.ID);

        source.sendSuccess(
            () -> Component.literal("Reshaped nearest supercell into " + preset.displayName() + "."),
            true
        );
        return 1;
    }

    private static WeatherHandlerServer weatherHandler(ServerLevel level) throws CommandSyntaxException {
        WeatherHandler handler = GameBusEvents.MANAGERS.get(level.dimension());
        if (handler instanceof WeatherHandlerServer serverHandler) {
            return serverHandler;
        }
        throw NO_WEATHER_HANDLER.create();
    }

    private static Storm nearestSupercell(WeatherHandler handler, Vec3 center, double radius) throws CommandSyntaxException {
        double radiusSqr = radius * radius;
        Storm nearest = null;
        double bestDistance = Double.MAX_VALUE;

        for (Storm storm : handler.getStorms()) {
            if (storm == null || storm.dead || storm.position == null || !storm.is(StormTypes.SUPERCELL)) {
                continue;
            }

            double distance = storm.position.distanceToSqr(center);
            if (distance <= radiusSqr && distance < bestDistance) {
                nearest = storm;
                bestDistance = distance;
            }
        }

        if (nearest == null) {
            throw NO_SUPERCELL_NEARBY.create();
        }
        return nearest;
    }

    private static Vec3 velocityFor(
        SupercellShapePreset preset,
        Vec3 heading,
        Vec3 spawnPos,
        Vec3 targetPos,
        boolean aimAtPlayer
    ) {
        if (aimAtPlayer) {
            Vec3 toPlayer = new Vec3(targetPos.x - spawnPos.x, 0.0D, targetPos.z - spawnPos.z);
            if (toPlayer.lengthSqr() > 0.001D) {
                return toPlayer.normalize().scale(preset.travelSpeed());
            }
        }
        return heading.scale(preset.travelSpeed());
    }

    private static Vec3 horizontalLook(ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        Vec3 horizontal = new Vec3(look.x, 0.0D, look.z);
        if (horizontal.lengthSqr() < 0.001D) {
            return new Vec3(0.0D, 0.0D, 1.0D);
        }
        return horizontal.normalize();
    }
}
