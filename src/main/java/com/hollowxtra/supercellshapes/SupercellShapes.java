package com.hollowxtra.supercellshapes;

import com.mojang.logging.LogUtils;
import dev.protomanly.pmweather.addons.AddonHelper;
import dev.protomanly.pmweather.addons.AddonInfo;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(SupercellShapes.MODID)
public class SupercellShapes {
    public static final String MODID = "supercellshapes";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SupercellShapes(IEventBus modEventBus, ModContainer modContainer) {
        AddonHelper.registerAddon(new AddonInfo(modContainer, List.of("0.16.4", "0.16.5")));
        modContainer.registerConfig(ModConfig.Type.SERVER, SupercellShapesConfig.SERVER_SPEC);
        LOGGER.info("Loaded PMWeather Supercell Shapes");
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
