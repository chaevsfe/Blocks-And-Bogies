package com.weido.create_bb.data.packets;

import com.simibubi.create.foundation.networking.SimplePacketBase;
import com.weido.create_bb.data.menu.BogieStyleSelectionScreen;
import net.createmod.catnip.gui.ScreenOpener;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class BogieMenuPacket extends SimplePacketBase {
    private final BlockPos pos;

    public BogieMenuPacket(BlockPos pos) {
        this.pos = pos;
    }

    public BogieMenuPacket(FriendlyByteBuf buf) {
        this.pos = buf.readBlockPos();
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
    }

    @Override
    public boolean handle(Context context) {
        context.enqueueWork(() -> handleClient(pos));
        return true;
    }

    @Environment(EnvType.CLIENT)
    private static void handleClient(BlockPos pos) {
        ScreenOpener.open(new BogieStyleSelectionScreen(pos));
    }
}