package com.weido.create_bb.blocks;

import com.weido.create_bb.data.rotation.BogieDirection;
import com.simibubi.create.AllBogeyStyles;
import com.simibubi.create.api.contraption.transformable.TransformableBlockEntity;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.trains.bogey.AbstractBogeyBlock;
import com.simibubi.create.content.trains.bogey.AbstractBogeyBlockEntity;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import net.createmod.catnip.nbt.NBTHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class BBBogieBlockEntity extends AbstractBogeyBlockEntity implements TransformableBlockEntity {
    public BBBogieBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public BogeyStyle getDefaultStyle() {
        if (getBlockState().getBlock() instanceof BBBogieBlock bogieBlock)
            return bogieBlock.getDefaultStyle();
        return AllBogeyStyles.STANDARD;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        CompoundTag data = getBogeyData();
        ResourceLocation id = ResourceLocation.tryParse(data.getString(BOGEY_STYLE_KEY));
        if (id == null || !fitsBlock(AllBogeyStyles.BOGEY_STYLES.get(id)))
            NBTHelper.writeResourceLocation(data, BOGEY_STYLE_KEY, getDefaultStyle().id);
    }

    @Override
    public void transform(BlockEntity be, StructureTransform transform) {
        if (BogieDirection.isTurnedBy(transform, getBlockState().getValue(AbstractBogeyBlock.AXIS)))
            setBogeyData(BogieDirection.turned(getBogeyData()));
    }

    private boolean fitsBlock(BogeyStyle style) {
        return style == null || !(getBlockState().getBlock() instanceof AbstractBogeyBlock<?> bogey)
            || style.validSizes().contains(bogey.getSize());
    }

}
