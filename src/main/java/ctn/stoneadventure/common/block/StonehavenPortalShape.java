package ctn.stoneadventure.common.block;

import ctn.stoneadventure.init.SaPoiTypes;
import ctn.stonecraft.init.ScItems;
import net.minecraft.BlockUtil.FoundRectangle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour.StatePredicate;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.Optional;
import java.util.function.Predicate;
import javax.annotation.Nullable;

public class StonehavenPortalShape {
	//region 字段与构造
	private static final int MIN_WIDTH = 2;
	public static final int MAX_WIDTH = 21;
	private static final int MIN_HEIGHT = 3;
	public static final int MAX_HEIGHT = 21;
	private static final StatePredicate FRAME = (state, level, pos) -> {
		Item item = (Item)((DeferredItem)ScItems.COMPRESSED_COBBLESTONE.get(2)).get();
		return item instanceof BlockItem blockItem && state.is(blockItem.getBlock());
	};
	private final LevelAccessor level;
	private final Axis axis;
	private final Direction rightDir;
	private int numPortalBlocks;
	@Nullable
	private BlockPos bottomLeft;
	private int height;
	private final int width;

	public static Optional<StonehavenPortalShape> findEmptyPortalShape(LevelAccessor level, BlockPos bottomLeft, Axis axis) {
		return findPortalShape(level, bottomLeft, shape -> shape.isValid() && shape.numPortalBlocks == 0, axis);
	}

	public static Optional<StonehavenPortalShape> findPortalShape(
		LevelAccessor level, BlockPos bottomLeft, Predicate<StonehavenPortalShape> predicate, Axis axis
	) {
		Optional<StonehavenPortalShape> optional = Optional.of(new StonehavenPortalShape(level, bottomLeft, axis)).filter(predicate);
		if (optional.isPresent()) {
			return optional;
		}

		Axis other = axis == Axis.X ? Axis.Z : Axis.X;
		return Optional.of(new StonehavenPortalShape(level, bottomLeft, other)).filter(predicate);
	}

	public StonehavenPortalShape(LevelAccessor level, BlockPos bottomLeft, Axis axis) {
		this.level = level;
		this.axis = axis;
		this.rightDir = axis == Axis.X ? Direction.WEST : Direction.SOUTH;
		this.bottomLeft = calculateBottomLeft(bottomLeft);
		if (this.bottomLeft == null) {
			this.bottomLeft = bottomLeft;
			this.width = 1;
			this.height = 1;
		} else {
			this.width = calculateWidth();
			if (this.width > 0) {
				this.height = calculateHeight();
			}
		}
	}

	//endregion

	//region 尺寸计算
	@Nullable
	private BlockPos calculateBottomLeft(BlockPos pos) {
		int i = Math.max(this.level.getMinBuildHeight(), pos.getY() - 21);

		while (pos.getY() > i && isEmpty(this.level.getBlockState(pos.below()))) {
			pos = pos.below();
		}

		Direction direction = this.rightDir.getOpposite();
		int j = getDistanceUntilEdgeAboveFrame(pos, direction) - 1;
		return j < 0 ? null : pos.relative(direction, j);
	}

	private int calculateWidth() {
		int i = getDistanceUntilEdgeAboveFrame(this.bottomLeft, this.rightDir);
		return i >= 2 && i <= 21 ? i : 0;
	}

	private int getDistanceUntilEdgeAboveFrame(BlockPos pos, Direction direction) {
		MutableBlockPos mutable = new MutableBlockPos();

		for (int i = 0; i <= 21; i++) {
			mutable.set(pos).move(direction, i);
			BlockState state = this.level.getBlockState(mutable);
			if (!isEmpty(state)) {
				if (FRAME.test(state, this.level, mutable)) {
					return i;
				}
				break;
			}

			BlockState below = this.level.getBlockState(mutable.move(Direction.DOWN));
			if (!FRAME.test(below, this.level, mutable)) {
				break;
			}
		}

		return 0;
	}

	private int calculateHeight() {
		MutableBlockPos mutable = new MutableBlockPos();
		int i = getDistanceUntilTop(mutable);
		return i >= 3 && i <= 21 && hasTopFrame(mutable, i) ? i : 0;
	}

	private boolean hasTopFrame(MutableBlockPos pos, int distanceToTop) {
		for (int i = 0; i < this.width; i++) {
			MutableBlockPos mutable = pos.set(this.bottomLeft).move(Direction.UP, distanceToTop).move(this.rightDir, i);
			if (!FRAME.test(this.level.getBlockState(mutable), this.level, mutable)) {
				return false;
			}
		}

		return true;
	}

	private int getDistanceUntilTop(MutableBlockPos pos) {
		for (int i = 0; i < 21; i++) {
			pos.set(this.bottomLeft).move(Direction.UP, i).move(this.rightDir, -1);
			if (!FRAME.test(this.level.getBlockState(pos), this.level, pos)) {
				return i;
			}

			pos.set(this.bottomLeft).move(Direction.UP, i).move(this.rightDir, this.width);
			if (!FRAME.test(this.level.getBlockState(pos), this.level, pos)) {
				return i;
			}

			for (int j = 0; j < this.width; j++) {
				pos.set(this.bottomLeft).move(Direction.UP, i).move(this.rightDir, j);
				BlockState state = this.level.getBlockState(pos);
				if (!isEmpty(state)) {
					return i;
				}

				if (state.is(StonehavenPortalBlock.PORTAL_BLOCK_HOLDER.get())) {
					this.numPortalBlocks++;
				}
			}
		}

		return 21;
	}

	private static boolean isEmpty(BlockState state) {
		return state.isAir() || state.is(BlockTags.FIRE) || state.is(StonehavenPortalBlock.PORTAL_BLOCK_HOLDER.get());
	}

	/** 结构是否构成 2×3 到 21×21 的合法传送门框架。 */
	public boolean isValid() {
		return this.bottomLeft != null && this.width >= 2 && this.width <= 21 && this.height >= 3 && this.height <= 21;
	}

	//endregion

	//region 传送门方块与落点
	/** 把框架内的所有空位填成传送门方块，并登记 POI。 */
	public void createPortalBlocks() {
		BlockState blockstate = (BlockState)StonehavenPortalBlock.PORTAL_BLOCK_HOLDER.get().defaultBlockState().setValue(StonehavenPortalBlock.AXIS, this.axis);
		BlockPos.betweenClosed(this.bottomLeft, this.bottomLeft.relative(Direction.UP, this.height - 1).relative(this.rightDir, this.width - 1)).forEach(p -> {
			this.level.setBlock(p, blockstate, 18);
			if (this.level instanceof ServerLevel serverLevel) {
				serverLevel.getPoiManager().add(p.immutable(), SaPoiTypes.STONEHAVEN_PORTAL_POI);
			}
		});
	}

	/** 传送门方块是否已经填满整个框架。 */
	public boolean isComplete() {
		return isValid() && this.numPortalBlocks == this.width * this.height;
	}

	/** 计算实体相对传送门矩形的偏移比例，用来决定传送后落在门的哪一侧。 */
	public static Vec3 getRelativePosition(FoundRectangle rect, Axis axis, Vec3 pos, EntityDimensions dims) {
		double d0 = (double)rect.axis1Size - dims.width();
		double d1 = (double)rect.axis2Size - dims.height();
		BlockPos min = rect.minCorner;
		double d2;
		if (d0 > 0.0) {
			double d3 = min.get(axis) + dims.width() / 2.0;
			d2 = Mth.clamp(Mth.inverseLerp(pos.get(axis) - d3, 0.0, d0), 0.0, 1.0);
		} else {
			d2 = 0.5;
		}

		double d5;
		if (d1 > 0.0) {
			Axis yAxis = Axis.Y;
			d5 = Mth.clamp(Mth.inverseLerp(pos.get(yAxis) - min.get(yAxis), 0.0, d1), 0.0, 1.0);
		} else {
			d5 = 0.0;
		}

		Axis other = axis == Axis.X ? Axis.Z : Axis.X;
		double d4 = pos.get(other) - (min.get(other) + 0.5);
		return new Vec3(d2, d5, d4);
	}

	/** 在落点附近找一个不会卡进方块的安全位置；体型过大时直接返回原落点。 */
	public static Vec3 findCollisionFreePosition(Vec3 pos, ServerLevel level, Entity entity, EntityDimensions dims) {
		if (!(dims.width() > 4.0F) && !(dims.height() > 4.0F)) {
			double d0 = dims.height() / 2.0;
			Vec3 vec3 = pos.add(0.0, d0, 0.0);
			VoxelShape shape = Shapes.create(AABB.ofSize(vec3, dims.width(), 0.0, dims.width()).expandTowards(0.0, 1.0, 0.0).inflate(1.0E-6));
			Optional<Vec3> optional = level.findFreePosition(entity, shape, vec3, dims.width(), dims.height(), dims.width());
			return optional.<Vec3>map(v -> v.subtract(0.0, d0, 0.0)).orElse(pos);
		}

		return pos;
	}
	//endregion
}
