package com.weido.create_bb.data.packets;

import com.simibubi.create.AllBogeyStyles;
import com.simibubi.create.content.trains.bogey.AbstractBogeyBlock;
import com.simibubi.create.content.trains.bogey.AbstractBogeyBlockEntity;
import com.simibubi.create.content.trains.bogey.BogeySizes;
import com.simibubi.create.content.trains.bogey.BogeySizes.BogeySize;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import com.simibubi.create.foundation.networking.SimplePacketBase;
import com.weido.create_bb.data.compat.steamnrails.MixinOverlapFix;
import net.createmod.catnip.data.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.fabricmc.loader.api.FabricLoader;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import com.weido.create_bb.data.menu.Entry.StyleMenuHandler;

import java.util.List;

public class BogieStylePacket extends SimplePacketBase {
    private static final int MAX_DISTANCE = 20;

    @Nullable
    private final BogeyStyle style;
    @Nullable
    private final BogeySize size;
    @Nullable
    private final BlockPos pos;

    public BogieStylePacket(@NotNull BogeyStyle style, @Nullable BogeySize size, @Nullable BlockPos pos) {
        this.style = style;
        this.size = size;
        this.pos = pos;
    }

    public BogieStylePacket(FriendlyByteBuf buf) {
        ResourceLocation styleLoc = buf.readResourceLocation();
        this.style = AllBogeyStyles.BOGEY_STYLES.get(styleLoc);
        if (buf.readBoolean()) {
            ResourceLocation sizeLoc = buf.readResourceLocation();
            this.size = BogeySizes.all().get(sizeLoc);
        } else {
            this.size = null;
        }
        if (buf.readBoolean()) {
            this.pos = buf.readBlockPos();
        } else {
            this.pos = null;
        }
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeResourceLocation((style == null ? AllBogeyStyles.STANDARD : style).id);
        buf.writeBoolean(size != null);
        if (size != null) {
            buf.writeResourceLocation(size.id());
        }
        buf.writeBoolean(pos != null);
        if (pos != null) {
            buf.writeBlockPos(pos);
        }
    }

    @Override
    public boolean handle(Context context) {
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || style == null) return;
            ServerLevel level = player.serverLevel();
            if (size != null && style.validSizes().contains(size) && mayEdit(player, level, pos)
                    && level.getBlockEntity(pos) instanceof AbstractBogeyBlockEntity oldBe) {
                AbstractBogeyBlock<?> newBlock = style.getBlockForSize(size);
                BlockState oldState = level.getBlockState(pos);
                if (newBlock != null && (!isUpsideDown(oldState) || newBlock.canBeUpsideDown())) {
                    CompoundTag oldData = oldBe.getBogeyData().copy();
                    BlockState newState = newBlock.defaultBlockState();
                    for (Property<?> property : propertiesToCopy(oldState))
                        newState = copyProperty(oldState, newState, property);
                    newState = newBlock.getVersion(newState, isUpsideDown(oldState));
                    level.setBlock(pos, newState, 3);
                    if (level.getBlockEntity(pos) instanceof AbstractBogeyBlockEntity newBe) {
                        if (!oldData.isEmpty())
                            newBe.setBogeyData(oldData);
                        newBe.setBogeyStyle(style);
                    }
                }
            }
            if (size != null) {
                if (FabricLoader.getInstance().isModLoaded("railways")) {
                    MixinOverlapFix.addStyle(player.getUUID(), Pair.of(style, size));
                }
                else {
                    StyleMenuHandler.addStyle(player.getUUID(), Pair.of(style, size));
                }
            }
        });
        return true;
    }

    private static boolean isUpsideDown(BlockState state) {
        return state.getBlock() instanceof AbstractBogeyBlock<?> bogey && bogey.isUpsideDown(state);
    }

    private static List<Property<?>> propertiesToCopy(BlockState state) {
        if (state.getBlock() instanceof AbstractBogeyBlock<?> bogey)
            return bogey.propertiesToCopy();
        return List.of(BlockStateProperties.HORIZONTAL_AXIS, BlockStateProperties.WATERLOGGED);
    }

    private static <T extends Comparable<T>> BlockState copyProperty(BlockState from, BlockState to, Property<T> property) {
        if (!from.hasProperty(property) || !to.hasProperty(property))
            return to;
        return to.setValue(property, from.getValue(property));
    }

    private static boolean mayEdit(ServerPlayer player, ServerLevel level, @Nullable BlockPos pos) {
        return pos != null && !player.isSpectator() && player.mayBuild() && level.isLoaded(pos)
                && pos.closerThan(player.blockPosition(), MAX_DISTANCE) && level.mayInteract(player, pos);
    }
}