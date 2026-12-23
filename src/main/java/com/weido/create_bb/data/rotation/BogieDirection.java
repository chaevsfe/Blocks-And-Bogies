package com.weido.create_bb.data.rotation;

import com.weido.create_bb.blocks.BBBogieBlock;
import com.weido.create_bb.mixin.CarriageBogeyAccessor;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.trains.entity.CarriageBogey;
import net.createmod.catnip.nbt.NBTHelper;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;

import static com.weido.create_bb.data.Constants.BOGIE_ASSEMBLY_DIRECTION_KEY;
import static com.weido.create_bb.data.Constants.BOGIE_DIRECTION_KEY;

public final class BogieDirection {
    private BogieDirection() {}

    public static boolean isForwards(CompoundTag bogeyData) {
        boolean isForwards = bogeyData.getBoolean(BOGIE_DIRECTION_KEY);

        Direction direction = bogeyData.contains(BOGIE_ASSEMBLY_DIRECTION_KEY)
            ? NBTHelper.readEnum(bogeyData, BOGIE_ASSEMBLY_DIRECTION_KEY, Direction.class)
            : Direction.NORTH;

        return isDirectionPositive(direction) != isForwards;
    }

    public static boolean isDirectionPositive(Direction direction) {
        return switch (direction) {
            case NORTH, WEST, UP -> true;
            case SOUTH, DOWN, EAST -> false;
        };
    }

    public static CompoundTag turned(CompoundTag bogeyData) {
        CompoundTag turned = bogeyData.copy();
        turned.putBoolean(BOGIE_DIRECTION_KEY, !isForwards(bogeyData));
        NBTHelper.writeEnum(turned, BOGIE_ASSEMBLY_DIRECTION_KEY, Direction.SOUTH);
        return turned;
    }

    public static CompoundTag facing(CompoundTag bogeyData, Direction front) {
        return isForwards(bogeyData) == isDirectionPositive(front) ? bogeyData : turned(bogeyData);
    }

    public static CompoundTag convertBetweenBlockAndTrain(CarriageBogey bogey, CompoundTag bogeyData) {
        if (!(((CarriageBogeyAccessor) bogey).create_bb$getType() instanceof BBBogieBlock))
            return bogeyData;
        Vec3 leading = bogey.leading().getPosition(bogey.carriage.train.graph);
        Vec3 trailing = bogey.trailing().getPosition(bogey.carriage.train.graph);
        Direction front = Direction.getNearest(leading.x - trailing.x, 0, leading.z - trailing.z);
        return isDirectionPositive(front) ? bogeyData : turned(bogeyData);
    }

    public static boolean isTurnedBy(StructureTransform transform, Direction.Axis placedAxis) {
        Rotation rotation = transform.rotationAxis == Direction.Axis.Y ? transform.rotation : Rotation.NONE;
        Direction.Axis sourceAxis = rotation.rotate(Direction.get(Direction.AxisDirection.NEGATIVE, placedAxis)).getAxis();
        Direction nose = Direction.get(Direction.AxisDirection.NEGATIVE, sourceAxis);
        if (transform.mirror != null)
            nose = transform.mirror.mirror(nose);
        return !isDirectionPositive(rotation.rotate(nose));
    }
}
