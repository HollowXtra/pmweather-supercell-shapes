package com.hollowxtra.supercellshapes;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class SupercellShapesConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue AUTO_SHAPE_NATURAL_SUPERCELLS = BUILDER
        .comment("If true, natural PMWeather supercells are assigned one of this addon's morphology presets after they initialize.")
        .define("autoShapeNaturalSupercells", true);

    public static final ModConfigSpec.IntValue NATURAL_SHAPE_SCAN_INTERVAL_TICKS = BUILDER
        .comment("How often the server checks for unshaped natural supercells.")
        .defineInRange("naturalShapeScanIntervalTicks", 100, 20, 1200);

    public static final ModConfigSpec.IntValue DEFAULT_SPAWN_DISTANCE = BUILDER
        .comment("Default distance used by /supercellshapes spawn when no distance is supplied.")
        .defineInRange("defaultSpawnDistance", 900, 128, 4096);

    public static final ModConfigSpec.IntValue DEFAULT_RESHAPE_RADIUS = BUILDER
        .comment("Default search radius used by /supercellshapes reshape when no radius is supplied.")
        .defineInRange("defaultReshapeRadius", 2048, 64, 8192);

    public static final ModConfigSpec SERVER_SPEC = BUILDER.build();

    private SupercellShapesConfig() {
    }
}
