package com.weido.create_bb.blocks;

import com.weido.create_bb.data.rotation.BogieDirection;
import com.zurrtum.create.AllBogeyStyles;
import com.zurrtum.create.api.contraption.transformable.TransformableBlockEntity;
import com.zurrtum.create.content.contraptions.StructureTransform;
import com.zurrtum.create.content.trains.bogey.AbstractBogeyBlock;
import com.zurrtum.create.content.trains.bogey.AbstractBogeyBlockEntity;
import com.zurrtum.create.content.trains.bogey.BogeyStyle;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;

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
    protected void loadAdditional(ValueInput view) {
        super.loadAdditional(view);
        CompoundTag data = getBogeyData();
        Identifier id = data.getString(BOGEY_STYLE_KEY).map(Identifier::tryParse).orElse(null);
        if (id == null || !fitsBlock(AllBogeyStyles.BOGEY_STYLES.get(id)))
            data.store(BOGEY_STYLE_KEY, Identifier.CODEC, getDefaultStyle().id);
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
