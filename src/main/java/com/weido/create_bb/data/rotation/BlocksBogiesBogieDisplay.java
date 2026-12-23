package com.weido.create_bb.data.rotation;

import com.weido.create_bb.renderers.unified.BogeyDisplay;
import net.minecraft.nbt.CompoundTag;

public abstract class BlocksBogiesBogieDisplay implements BogeyDisplay {
    public abstract void update(boolean forwards, float wheelAngle);

    @Override
    public void update(CompoundTag bogeyData, float wheelAngle) {
        update(BogieDirection.isForwards(bogeyData), wheelAngle);
    }
}
