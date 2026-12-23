package com.weido.create_bb.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.weido.create_bb.data.rotation.BogieDirection;
import com.zurrtum.create.content.trains.entity.CarriageBogey;
import com.zurrtum.create.content.trains.entity.Train;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Train.class)
public class TrainMixin {
    @ModifyArg(
            method = "disassemble",
            at = @At(value = "INVOKE",
                    target = "Lcom/zurrtum/create/content/trains/bogey/AbstractBogeyBlockEntity;setBogeyData(Lnet/minecraft/nbt/CompoundTag;)V"
            ))
    private CompoundTag create_bb$keepBogieDirection(CompoundTag bogeyData, @Local(name = "bogey") CarriageBogey bogey) {
        return BogieDirection.convertBetweenBlockAndTrain(bogey, bogeyData);
    }
}
