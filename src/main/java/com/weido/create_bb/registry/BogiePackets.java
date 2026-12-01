package com.weido.create_bb.registry;

import static com.simibubi.create.foundation.networking.SimplePacketBase.NetworkDirection.PLAY_TO_CLIENT;
import static com.simibubi.create.foundation.networking.SimplePacketBase.NetworkDirection.PLAY_TO_SERVER;

import com.simibubi.create.foundation.networking.SimplePacketBase;
import com.simibubi.create.foundation.networking.SimplePacketBase.NetworkDirection;
import com.weido.create_bb.data.packets.BogieStylePacket;
import com.weido.create_bb.data.packets.BogieMenuPacket;
import me.pepperbell.simplenetworking.SimpleChannel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

public enum BogiePackets {

    S_BOGIE_MENU(BogieMenuPacket.class, BogieMenuPacket::new, PLAY_TO_CLIENT),
    C_BOGIE_STYLE(BogieStylePacket.class, BogieStylePacket::new, PLAY_TO_SERVER);

    public static final ResourceLocation CHANNEL_NAME = new ResourceLocation("create_bb", "bogie");
    private static SimpleChannel channel;

    private PacketType<?> packetType;

    <T extends SimplePacketBase> BogiePackets(Class<T> type, Function<FriendlyByteBuf, T> factory, NetworkDirection direction) {
        packetType = new PacketType<>(type, factory, direction);
    }

    public static void registerPackets() {
        channel = new SimpleChannel(CHANNEL_NAME);
        for (BogiePackets packet : values())
            packet.packetType.register();
    }

    public static SimpleChannel getChannel() {
        return channel;
    }

    private static class PacketType<T extends SimplePacketBase> {
        private static int index = 0;

        private Function<FriendlyByteBuf, T> decoder;
        private Class<T> type;
        private NetworkDirection direction;

        private PacketType(Class<T> type, Function<FriendlyByteBuf, T> factory, NetworkDirection direction) {
            decoder = factory;
            this.type = type;
            this.direction = direction;
        }

        private void register() {
            switch (direction) {
                case PLAY_TO_CLIENT -> getChannel().registerS2CPacket(type, index++, decoder);
                case PLAY_TO_SERVER -> getChannel().registerC2SPacket(type, index++, decoder);
            }
        }
    }
}
