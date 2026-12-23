package com.weido.create_bb.data.rotation;

import com.simibubi.create.content.trains.bogey.BogeyVisual;

import net.minecraft.nbt.CompoundTag;
import com.mojang.blaze3d.vertex.PoseStack;

public abstract class BlocksBogiesBogieVisual implements BogeyVisual {
    public abstract void update(boolean forwards, float wheelAngle, PoseStack poseStack);

    @Override
    public void update(CompoundTag bogieData, float wheelAngle, PoseStack poseStack) {
        this.update(BogieDirection.isForwards(bogieData), wheelAngle, poseStack);
    }
}
