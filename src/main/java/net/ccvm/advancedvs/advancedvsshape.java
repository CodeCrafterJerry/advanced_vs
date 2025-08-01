package net.ccvm.advancedvs;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.BiFunction;

import static net.minecraft.core.Direction.*;

public class advancedvsshape {
    public static final VoxelShaper
            PROPELLER_BEARING = shape(0, 5, 4, 2, 11, 16)  // rotation angle is applied in add method
            .add(5, 14, 4, 11, 16, 16)
            .add(14, 5, 4, 16, 11, 16)
            .add(5, 0, 4, 11, 2, 16)
            .add(3, 3, 4, 13, 13, 9)
            .add(5, 2, 13, 11, 14, 15)
            .add(2, 5, 13, 5, 11, 15)
            .add(11, 5, 13, 14, 11, 15)
            .add(2, 13, 4, 14, 14, 10)
            .add(2, 2, 4, 14, 3, 10)
            .add(2, 3, 4, 3, 13, 10)
            .add(13, 3, 4, 14, 13, 10)
            .forDirectional(NORTH),
            wing = shape(0.0, 0.0, 4.0, 16.0, 16.0, 12.0)
                    .forDirectional(NORTH);
    private static advancedvsshape.Builder shape(VoxelShape shape) {
        return new advancedvsshape.Builder(shape);
    }

    private static advancedvsshape.Builder shape(double x1, double y1, double z1, double x2, double y2, double z2) {
        return shape(cuboid(x1, y1, z1, x2, y2, z2));
    }

    private static VoxelShape cuboid(double x1, double y1, double z1, double x2, double y2, double z2) {
        return Block.box(x1, y1, z1, x2, y2, z2);
    }

    public static class Builder {

        private VoxelShape shape;

        public Builder(VoxelShape shape) {
            this.shape = shape;
        }

        public advancedvsshape.Builder add(VoxelShape shape) {
            this.shape = Shapes.or(this.shape, shape);
            return this;
        }

        public advancedvsshape.Builder add(double x1, double y1, double z1, double x2, double y2, double z2) {
            return add(cuboid(x1, y1, z1, x2, y2, z2));
        }

        public advancedvsshape.Builder erase(double x1, double y1, double z1, double x2, double y2, double z2) {
            this.shape = Shapes.join(shape, cuboid(x1, y1, z1, x2, y2, z2), BooleanOp.ONLY_FIRST);
            return this;
        }

        public VoxelShape build() {
            return shape;
        }

        public VoxelShaper build(BiFunction<VoxelShape, Direction, VoxelShaper> factory, Direction direction) {
            return factory.apply(shape, direction);
        }

        public VoxelShaper build(BiFunction<VoxelShape, Direction.Axis, VoxelShaper> factory, Direction.Axis axis) {
            return factory.apply(shape, axis);
        }

        public VoxelShaper forDirectional(Direction direction) {
            return build(VoxelShaper::forDirectional, direction);
        }

        public VoxelShaper forAxis() {
            return build(VoxelShaper::forAxis, Direction.Axis.Y);
        }

        public VoxelShaper forHorizontalAxis() {
            return build(VoxelShaper::forHorizontalAxis, Direction.Axis.Z);
        }

        public VoxelShaper forHorizontal(Direction direction) {
            return build(VoxelShaper::forHorizontal, direction);
        }

        public VoxelShaper forDirectional() {
            return forDirectional(UP);
        }

    }
}
