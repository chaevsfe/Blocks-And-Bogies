package com.weido.create_bb;

import com.weido.create_bb.registry.*;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraft.resources.ResourceLocation;
import com.simibubi.create.foundation.data.CreateRegistrate;

public class BlocksBogies implements ModInitializer {
    public static final String MOD_ID = "create_bb";
    public static final String MOD_NAME = "Create: Blocks & Bogies";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MOD_ID);

    @Override
    public void onInitialize() {
        BogieStyles.register();
        BogieBlocks.register();
        BogiePackets.registerPackets();
        BogieBlockEntities.register();

        REGISTRATE.register();
        BogiePackets.getChannel().initServerListener();

        LOGGER.info("{} initializing...", MOD_NAME);
    }

    public static ResourceLocation asResource(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    public static CreateRegistrate registrate() {
        return REGISTRATE;
    }
}
