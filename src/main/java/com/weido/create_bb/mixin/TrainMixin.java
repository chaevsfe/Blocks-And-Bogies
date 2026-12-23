package com.weido.create_bb.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.weido.create_bb.blocks.BBBogieBlock;
import com.weido.create_bb.data.rotation.BogieDirection;
import com.simibubi.create.content.trains.entity.CarriageBogey;
import com.simibubi.create.content.trains.entity.Train;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = Train.class, remap = false)
public class TrainMixin {
    @ModifyArg(
            method = "disassemble",
            at = @At(value = "INVOKE",
                    target = "Lcom/simibubi/create/content/trains/bogey/AbstractBogeyBlockEntity;setBogeyData"
            ))
    private CompoundTag create_bb$keepBogieDirection(CompoundTag bogeyData, @Local CarriageBogey bogey, @Local(argsOnly = true) Direction assemblyDirection) {
        return ((CarriageBogeyAccessor) bogey).create_bb$getType() instanceof BBBogieBlock
            ? BogieDirection.convertBetweenBlockAndTrain(bogey, bogeyData)
            : BogieDirection.facing(bogeyData, assemblyDirection.getOpposite());
    }
}
