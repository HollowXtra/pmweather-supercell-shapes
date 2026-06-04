package com.hollowxtra.supercellshapes;

import dev.protomanly.pmweather.weather.Storm;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.world.phys.Vec3;
import net.nullved.pmweatherapi.storm.StormBuilder;

public enum SupercellShapePreset {
    CLASSIC(
        "classic", "Classic", 0.72F,
        2, 3, 100, 85, 0, 300,
        70, 150, 85, 35.0F, 95, 4.5F, 1.0F, 8.5F,
        2.25D, 24
    ),
    LOW_PRECIP(
        "low_precip", "Low-Precipitation", 0.64F,
        2, 3, 95, 80, 0, 260,
        80, 175, 90, 24.0F, 130, 5.8F, 0.55F, 13.5F,
        2.8D, 16
    ),
    HIGH_PRECIP(
        "high_precip", "High-Precipitation", 0.86F,
        2, 3, 100, 95, 0, 340,
        70, 145, 95, 48.0F, 220, 3.9F, 1.35F, 7.0F,
        1.75D, 18
    ),
    MOTHERSHIP(
        "mothership", "Mothership", 0.8F,
        2, 3, 100, 90, 0, 320,
        65, 160, 95, 58.0F, 300, 5.2F, 0.95F, 11.0F,
        1.4D, 10
    ),
    SCULPTED(
        "sculpted", "Sculpted", 0.78F,
        2, 3, 100, 88, 0, 300,
        75, 165, 90, 32.0F, 155, 6.4F, 0.82F, 14.0F,
        2.05D, 14
    ),
    RAIN_WRAPPED(
        "rain_wrapped", "Rain-Wrapped", 0.92F,
        3, 3, 100, 100, 0, 360,
        90, 175, 110, 64.0F, 260, 3.4F, 1.55F, 6.5F,
        1.55D, 10
    ),
    MINI_SUPERCELL(
        "mini_supercell", "Mini Supercell", 0.55F,
        1, 2, 90, 55, 20, 220,
        45, 105, 70, 18.0F, 70, 5.0F, 0.7F, 12.0F,
        3.1D, 18
    ),
    WEDGE_MACHINE(
        "wedge_machine", "Wedge Machine", 0.96F,
        3, 3, 100, 100, 0, 380,
        115, 220, 135, 70.0F, 380, 3.1F, 1.15F, 4.75F,
        1.35D, 8
    );

    private static final Map<String, SupercellShapePreset> BY_ID = Arrays.stream(values())
        .collect(Collectors.toUnmodifiableMap(SupercellShapePreset::id, Function.identity()));

    private final String id;
    private final String displayName;
    private final float risk;
    private final int stage;
    private final int maxStage;
    private final int maxProgress;
    private final int energy;
    private final int coldEnergy;
    private final int maxColdEnergy;
    private final int windspeed;
    private final int maxWindspeed;
    private final int touchdownSpeed;
    private final float width;
    private final int maxWidth;
    private final float rankineFactor;
    private final float rainIntensity;
    private final float tornadoShape;
    private final double travelSpeed;
    private final int naturalWeight;

    SupercellShapePreset(
        String id,
        String displayName,
        float risk,
        int stage,
        int maxStage,
        int maxProgress,
        int energy,
        int coldEnergy,
        int maxColdEnergy,
        int windspeed,
        int maxWindspeed,
        int touchdownSpeed,
        float width,
        int maxWidth,
        float rankineFactor,
        float rainIntensity,
        float tornadoShape,
        double travelSpeed,
        int naturalWeight
    ) {
        this.id = id;
        this.displayName = displayName;
        this.risk = risk;
        this.stage = stage;
        this.maxStage = maxStage;
        this.maxProgress = maxProgress;
        this.energy = energy;
        this.coldEnergy = coldEnergy;
        this.maxColdEnergy = maxColdEnergy;
        this.windspeed = windspeed;
        this.maxWindspeed = maxWindspeed;
        this.touchdownSpeed = touchdownSpeed;
        this.width = width;
        this.maxWidth = maxWidth;
        this.rankineFactor = rankineFactor;
        this.rainIntensity = rainIntensity;
        this.tornadoShape = tornadoShape;
        this.travelSpeed = travelSpeed;
        this.naturalWeight = naturalWeight;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public double travelSpeed() {
        return travelSpeed;
    }

    public StormBuilder configure(StormBuilder builder) {
        return builder
            .risk(risk)
            .stage(stage)
            .maxStage(maxStage)
            .energy(energy)
            .coldEnergy(coldEnergy)
            .maxColdEnergy(maxColdEnergy)
            .windspeed(windspeed)
            .smoothWindspeed(windspeed)
            .maxWindspeed(maxWindspeed)
            .width(width)
            .smoothWidth(width)
            .maxWidth(maxWidth)
            .rankineFactor(rankineFactor);
    }

    public void applyTo(Storm storm, boolean forceMaturity) {
        storm.maxStage = maxStage;
        storm.maxProgress = maxProgress;
        storm.maxColdEnergy = maxColdEnergy;
        storm.maxWidth = maxWidth;
        storm.maxWindspeed = maxWindspeed;
        storm.touchdownSpeed = touchdownSpeed;
        storm.rankineFactor = rankineFactor;
        storm.rainIntensity = rainIntensity;
        storm.tornadoShape = tornadoShape;

        if (forceMaturity) {
            storm.stage = stage;
            storm.energy = energy;
            storm.coldEnergy = coldEnergy;
            storm.windspeed = windspeed;
            storm.smoothWindspeed = windspeed;
            storm.width = width;
            storm.smoothWidth = width;
            return;
        }

        storm.energy = Math.max(storm.energy, Math.min(energy, 50));
        storm.coldEnergy = Math.max(storm.coldEnergy, Math.min(coldEnergy, 20));
        storm.width = Math.max(storm.width, Math.min(width, 48.0F));
        storm.smoothWidth = storm.width;
    }

    public static Optional<SupercellShapePreset> byId(String id) {
        return Optional.ofNullable(BY_ID.get(normalize(id)));
    }

    public static Collection<String> ids() {
        return BY_ID.keySet().stream()
            .sorted()
            .toList();
    }

    public static Collection<SupercellShapePreset> sortedValues() {
        return Arrays.stream(values())
            .sorted(Comparator.comparing(SupercellShapePreset::id))
            .toList();
    }

    public static SupercellShapePreset pickNatural(long stormId, Vec3 position) {
        int totalWeight = Arrays.stream(values()).mapToInt(preset -> preset.naturalWeight).sum();
        long seed = stormId;
        if (position != null) {
            seed ^= Double.doubleToLongBits(position.x);
            seed = Long.rotateLeft(seed, 21) ^ Double.doubleToLongBits(position.z);
        }

        int pick = (int) Math.floorMod(mix(seed), (long) totalWeight);
        for (SupercellShapePreset preset : values()) {
            pick -= preset.naturalWeight;
            if (pick < 0) {
                return preset;
            }
        }
        return CLASSIC;
    }

    private static String normalize(String id) {
        return id.toLowerCase(Locale.ROOT).replace('-', '_');
    }

    private static long mix(long value) {
        value ^= value >>> 33;
        value *= 0xff51afd7ed558ccdL;
        value ^= value >>> 33;
        value *= 0xc4ceb9fe1a85ec53L;
        value ^= value >>> 33;
        return value;
    }
}
