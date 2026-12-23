package com.weido.create_bb.data.rotation;

import com.simibubi.create.content.trains.bogey.BogeyRenderer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.nbt.CompoundTag;

import com.mojang.blaze3d.vertex.PoseStack;

public abstract class BlocksBogiesBogieRenderer implements BogeyRenderer {
    public abstract void render(boolean forwards, float wheelAngle, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int light, int overlay, boolean inContraption);

    @Override
    public void render(CompoundTag bogieData, float wheelAngle, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int light, int overlay, boolean inContraption) {
        this.render(BogieDirection.isForwards(bogieData), wheelAngle, partialTick, poseStack, bufferSource, light, overlay, inContraption);
    }
}
