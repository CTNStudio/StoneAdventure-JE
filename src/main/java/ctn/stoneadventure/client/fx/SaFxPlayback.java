package ctn.stoneadventure.client.fx;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import ctn.stoneadventure.client.fx.SaFxProgram.Group;
import ctn.stoneadventure.client.fx.SaFxProgram.Machine;
import ctn.stoneadventure.client.fx.SaFxProgram.Scene;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static ctn.stoneadventure.client.fx.SaFxProgram.Machine.sat;
import static java.lang.Math.*;

public final class SaFxPlayback implements AutoCloseable {
	public record Follow(double x, double y, double z, double yaw, boolean moving) {
	}

	@FunctionalInterface
	public interface History {
		Follow at(double seconds);
	}

	public static final class Placement {
		public final double ox, oy, oz, yaw, pitch;
		final double co, si, cp, sp;
		final Matrix4f rotation;

		public Placement(double ox, double oy, double oz, double yaw, double pitch) {
			this.ox = ox;
			this.oy = oy;
			this.oz = oz;
			this.yaw = yaw;
			this.pitch = pitch;
			co = cos(yaw);
			si = sin(yaw);
			cp = cos(pitch);
			sp = sin(pitch);
			rotation = new Matrix4f().rotationY((float) -yaw);
			if (pitch != 0.0) {
				rotation.rotateX((float) pitch);
			}
		}
	}

	private static final int SPRITE_STRIDE = 8;

	private static final class Frame {
		final float[] qv;
		final int[] qc;
		final float[] spr;

		Frame(int quads, int sprites) {
			qv = new float[quads * 12];
			qc = new int[quads];
			spr = new float[sprites * SPRITE_STRIDE];
		}

		void clear() {
			Arrays.fill(qc, 0);
			Arrays.fill(spr, 0f);
		}
	}

	private static final RenderType SOLID = RenderType.create(
		"stoneadventure_fx_solid",
		DefaultVertexFormat.POSITION_COLOR,
		VertexFormat.Mode.QUADS,
		1536,
		false,
		false,
		RenderType.CompositeState.builder()
			.setShaderState(RenderStateShard.POSITION_COLOR_SHADER)
			.setTransparencyState(RenderStateShard.NO_TRANSPARENCY)
			.setCullState(RenderStateShard.NO_CULL)
			.setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
			.setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
			.createCompositeState(false)
	);

	private static final ResourceLocation PARTICLE_ATLAS = ResourceLocation.withDefaultNamespace("textures/atlas/particles.png");
	private static final double EYE_PIVOT_X = 0.0, EYE_PIVOT_Y = 3.25, EYE_PIVOT_Z = 1.96;
	private static final Set<String> EYE_PARTS = Set.of(
		"shellEdges", "outerShell", "sculkLids", "pixelSclera", "pixelIris", "pixelGlints",
		"ambientPixels", "squareInflow", "pupilCore", "chargeBloom", "fadingSoul");

	private final double ox, oy, oz, co, si, yaw, pitch, cp, sp;
	private final ClientLevel level;
	public final Scene scene;
	private final History motion;
	private double eyeScale = 1.0;
	private double spotGain = 1.14, hazeGain = 0.689;
	public final int tier;
	private int epoch = 1;
	private volatile boolean stopped;
	private int tick;
	public volatile double[] signals = {.58, 7, 0, 22, 1, 1, 0, 0};
	private final double[] dropped = new double[10];

	{
		Arrays.fill(dropped, Double.NaN);
	}

	private volatile double[][] progress;
	private double cursor = Double.NaN;
	private final ThreadLocal<Point> thread = ThreadLocal.withInitial(Point::new);
	private final Grain[] grains;
	private final int[] layerSlot;
	private final boolean[] eyeQuads, eyeSprites;
	private final boolean[] eyeLayer;
	private final int[] quadStride;
	private final int totalQuads, totalSprites;
	private final boolean cacheable;
	private final Placement selfPlacement;
	private static final int FRAME_CACHE_SLOTS = 12;
	private final Frame[] frameCache;
	private final int[] frameCacheIdx;
	private final long[] frameCacheUsed;
	private long frameUseClock;
	private final float[] blendQv;
	private final int[] blendQc;
	private final float[] blendSpr;
	private final int[] blendSolidIdx, blendTransIdx, blendSprIdx;
	private int blendSolidCount, blendTransCount, blendSprCount;
	public int created, retired;

	public SaFxPlayback(Minecraft c, Scene sc, double ox, double oy, double oz, double yaw, int tier, History track) {
		this(c, sc, ox, oy, oz, yaw, 0.0, tier, track);
	}

	public SaFxPlayback(Minecraft c, Scene sc, double ox, double oy, double oz, double yaw, double pitch, int tier, History track) {
		level = Objects.requireNonNull(c.level);
		scene = sc;
		this.ox = ox;
		this.oy = oy;
		this.oz = oz;
		this.yaw = yaw;
		this.pitch = pitch;
		co = cos(yaw);
		si = sin(yaw);
		cp = cos(pitch);
		sp = sin(pitch);
		this.tier = max(1, min(3, tier));
		motion = track;
		if (sc.mobile() && track == null) {
			throw new IllegalArgumentException("Missing track");
		}
		int count = 0;
		for (Group g : sc.layers) {
			if (g.particle()) {
				count += (g.count + this.tier - 1) / this.tier;
			}
		}
		List<Grain> list = new ArrayList<>(count);
		if (count > 0) {
			TextureAtlas atlas = (TextureAtlas) c.getTextureManager().getTexture(PARTICLE_ATLAS);
			TextureAtlasSprite missing = atlas.getSprite(MissingTextureAtlasSprite.getLocation());
			TextureAtlasSprite spark = atlas.getSprite(ResourceLocation.withDefaultNamespace("generic_7"));
			if (spark == missing) {
				spark = atlas.getSprite(ResourceLocation.withDefaultNamespace("spark_0"));
				spotGain = 2.72;
			}
			TextureAtlasSprite glow = atlas.getSprite(ResourceLocation.withDefaultNamespace("flash"));
			if (spark == missing || glow == missing) {
				throw new IllegalStateException("Stock particle sprites unavailable");
			}
			for (Group g : sc.layers) {
				if (!g.particle()) {
					continue;
				}
				TextureAtlasSprite sprite = g.kind.equals("halo") ? glow : spark;
				for (int i = 0; i < g.count; i += this.tier) {
					list.add(new Grain(sprite, g, i));
					created++;
				}
			}
		}
		grains = list.toArray(new Grain[0]);
		layerSlot = new int[sc.layers.length];
		eyeLayer = new boolean[sc.layers.length];
		quadStride = new int[sc.layers.length];
		int quadSlots = 0, spriteSlots = 0;
		boolean localCache = !sc.mobile();
		for (int li = 0; li < sc.layers.length; li++) {
			Group g = sc.layers[li];
			eyeLayer[li] = EYE_PARTS.contains(g.id);
			if (g.ground) {
				localCache = false;
			}
			if (g.particle()) {
				layerSlot[li] = spriteSlots;
				spriteSlots += (g.count + this.tier - 1) / this.tier;
			} else if (g.kind.equals("quad")) {
				boolean fullDensity = eyeLayer[li] || g.id.equals("laserCylinder") || g.id.equals("beamCaps");
				int stride = fullDensity ? 1 : this.tier;
				quadStride[li] = stride;
				layerSlot[li] = quadSlots;
				quadSlots += (g.count + stride - 1) / stride;
			}
		}
		totalQuads = quadSlots;
		totalSprites = spriteSlots;
		eyeQuads = new boolean[quadSlots];
		eyeSprites = new boolean[spriteSlots];
		for (int li = 0; li < sc.layers.length; li++) {
			Group g = sc.layers[li];
			if (!eyeLayer[li]) {
				continue;
			}
			int start = layerSlot[li];
			if (g.particle()) {
				int n = (g.count + this.tier - 1) / this.tier;
				Arrays.fill(eyeSprites, start, start + n, true);
			} else if (g.kind.equals("quad")) {
				int n = (g.count + quadStride[li] - 1) / quadStride[li];
				Arrays.fill(eyeQuads, start, start + n, true);
			}
		}
		cacheable = localCache;
		selfPlacement = new Placement(ox, oy, oz, yaw, pitch);
		if (cacheable) {
			frameCache = new Frame[FRAME_CACHE_SLOTS];
			frameCacheIdx = new int[FRAME_CACHE_SLOTS];
			frameCacheUsed = new long[FRAME_CACHE_SLOTS];
			Arrays.fill(frameCacheIdx, Integer.MIN_VALUE);
			blendQv = new float[totalQuads * 12];
			blendQc = new int[totalQuads];
			blendSpr = new float[totalSprites * SPRITE_STRIDE];
			blendSolidIdx = new int[totalQuads];
			blendTransIdx = new int[totalQuads];
			blendSprIdx = new int[totalSprites];
		} else {
			frameCache = null;
			frameCacheIdx = null;
			frameCacheUsed = null;
			blendQv = null;
			blendQc = null;
			blendSpr = null;
			blendSolidIdx = null;
			blendTransIdx = null;
			blendSprIdx = null;
		}
	}

	public boolean active() {
		return !stopped;
	}

	public void eyeScale(double scale) {
		if (eyeScale != scale) {
			eyeScale = scale;
			invalidateFrames();
		}
	}

	public boolean shareable() {
		return cacheable && Double.isNaN(cursor);
	}

	public void advance() {
		tick++;
		epoch++;
		if (!scene.binding.loop && !scene.binding.hold && tick > ceil(scene.duration * 20)) {
			close();
		}
	}

	public void seek(double t) {
		if (!Double.isFinite(t)) {
			throw new IllegalArgumentException("time");
		}
		cursor = t;
		epoch++;
	}

	public double clock(float partial) {
		if (!Double.isNaN(cursor)) {
			return cursor;
		}
		double v = max(0, tick - 1 + sat(partial)) / 20.;
		if (scene.binding.loop) {
			return v % scene.duration;
		}
		return scene.binding.hold ? min(scene.duration - .0001, v) : v;
	}

	@Override
	public void close() {
		stopped = true;
		thread.remove();
	}

	double worldX(double x, double y, double z) {
		return ox - x * co - (y * sp + z * cp) * si;
	}

	double worldY(double x, double y, double z) {
		return oy + y * cp - z * sp;
	}

	double worldZ(double x, double y, double z) {
		return oz - x * si + (y * sp + z * cp) * co;
	}

	public void input(double... data) {
		if (data.length != 8) {
			throw new IllegalArgumentException("Eight signal channels required");
		}
		for (double v : data) {
			if (!Double.isFinite(v) || abs(v) > 1e6) {
				throw new IllegalArgumentException("Invalid signal");
			}
		}
		if (scene.binding.at.equals("span")) {
			double[][] table = new double[10][];
			for (int j = 0; j < 10; j++) {
				double offset = data[2] - (j + .5) * data[1] / 10. - .78;
				if (offset > 0 && Double.isNaN(dropped[j])) {
					dropped[j] = data[7];
				}
				double lapse = Double.isNaN(cursor) ? (Double.isNaN(dropped[j]) ? 0 : max(0, data[7] - dropped[j])) : max(0, offset / 1.75);
				table[j] = data.clone();
				table[j][7] = lapse;
			}
			progress = table;
			signals = data.clone();
			invalidateFrames();
			return;
		}
		if (!Arrays.equals(signals, data)) {
			signals = data.clone();
			invalidateFrames();
		}
	}

	public double seconds() {
		return tick * .05;
	}

	public double[] samplePosition(Group g, int i, double t) {
		Point p = thread.get();
		return p.resolve(g, i, t, EYE_PARTS.contains(g.id)) ? new double[]{p.x, p.y, p.z, p.size} : null;
	}

	private static final class FloorCells {
		private static final int MASK = 1023;
		final int[] stamps = new int[MASK + 1];
		final long[] blocks = new long[MASK + 1];
		final VoxelShape[] shapes = new VoxelShape[MASK + 1];

		VoxelShape fetch(ClientLevel world, int x, int y, int z, int epoch) {
			long block = BlockPos.asLong(x, y, z);
			int slot = (x * 83 + y * 239 + z * 23) & MASK;
			if (stamps[slot] != epoch || blocks[slot] != block) {
				BlockPos pos = new BlockPos(x, y, z);
				VoxelShape collision = world.getBlockState(pos).getCollisionShape(world, pos);
				stamps[slot] = epoch;
				blocks[slot] = block;
				shapes[slot] = collision;
			}
			return shapes[slot];
		}
	}

	double floorOffset(double x, double z, double y) {
		double wx = worldX(x, y, z), wz = worldZ(x, y, z), feet = worldY(x, y, z);
		int ix = (int) floor(wx), iz = (int) floor(wz);
		if (level.getChunkSource().getChunkNow(ix >> 4, iz >> 4) == null) {
			return Double.NaN;
		}
		boolean project = scene.anchor.equals("land") || !scene.binding.filter.equals("any");
		double stop = feet + (project ? 2.08 : .62), limit = feet - (project ? 5.0 : 1.28);
		Point p = thread.get();
		if (p.ground == null) {
			p.ground = new FloorCells();
		}
		for (int k = (int) floor(stop); k >= (int) floor(limit); k--) {
			VoxelShape shape = p.ground.fetch(level, ix, k, iz, epoch);
			if (shape.isEmpty()) {
				continue;
			}
			double surface = k + shape.max(Direction.Axis.Y, wz - iz, wx - ix);
			if (!Double.isFinite(surface)) {
				continue;
			}
			if (surface > stop) {
				if (k + shape.min(Direction.Axis.Y, wz - iz, wx - ix) >= stop) {
					continue;
				}
				return Double.NaN;
			}
			if ("open_sky".equals(scene.binding.filter)) {
				if (surface > feet + 1.05 || surface < feet - 1.8) {
					return Double.NaN;
				}
				int roof = level.getHeight(Heightmap.Types.MOTION_BLOCKING, ix, iz);
				var block = level.getBlockState(new BlockPos(ix, k, iz));
				if (roof > k + 1 || !block.getFluidState().isEmpty() || block.is(BlockTags.LEAVES)) {
					return Double.NaN;
				}
			}
			if ("soil".equals(scene.binding.filter)) {
				var root = new BlockPos(ix, k, iz);
				var soil = level.getBlockState(root);
				var above = level.getBlockState(root.above());
				boolean bed = soil.is(BlockTags.DIRT) || soil.is(Blocks.GRASS_BLOCK) || soil.is(Blocks.PODZOL) || soil.is(Blocks.MYCELIUM);
				if (!bed || !soil.getFluidState().isEmpty() || !above.getFluidState().isEmpty()
					|| !above.getCollisionShape(level, root.above()).isEmpty()) {
					return Double.NaN;
				}
			}
			return surface + 1e-7 >= limit ? surface - oy : Double.NaN;
		}
		return Double.NaN;
	}

	private final class Point {
		FloorCells ground;
		final Machine m = new Machine();
		final double[] a = m.a;
		double x, y, z, size, turn;
		int color;

		boolean resolve(Group g, int i, double t, boolean eyePart) {
			if (stopped || t < 0 || t >= scene.duration) {
				return false;
			}
			double[][] seq = progress;
			m.run(g, t, scene.duration, i, seq == null ? signals : seq[10 * i / g.count]);
			x = a[0];
			y = a[1];
			z = a[2];
			size = min(8., abs(a[5]));
			turn = a[9];
			if (a[3] < .004 || abs(x) > 18 || abs(y) > 512 || abs(z) > 18) {
				return false;
			}
			if (eyeScale != 1.0 && eyePart) {
				x = EYE_PIVOT_X + (x - EYE_PIVOT_X) * eyeScale;
				y = EYE_PIVOT_Y + (y - EYE_PIVOT_Y) * eyeScale;
				z = EYE_PIVOT_Z + (z - EYE_PIVOT_Z) * eyeScale;
				size *= eyeScale;
			}
			double up = 0;
			if (scene.mobile()) {
				Follow p = motion.at(t - max(0., min(4., a[11])));
				if (p == null || g.moving && !p.moving()) {
					return false;
				}
				double angle = scene.anchor.equals("north") ? 0 : p.yaw(), c = cos(angle), s = sin(angle), px = x * c + z * s;
				z = p.z() + z * c - x * s;
				x = p.x() + px;
				up = p.y();
				turn -= angle;
			}
			if (g.ground) {
				double floorY = floorOffset(x, z, up);
				if (!Double.isFinite(floorY)) {
					return false;
				}
				y += floorY;
			} else {
				y += up;
			}
			color = m.color(g);
			return (color >>> 24) > 0;
		}

		Item vertices(Group g) {
			float[] pts = new float[12];
			if (g.kind.equals("quad")) {
				double k = eyeScale != 1.0 && EYE_PARTS.contains(g.id) ? eyeScale : 1.0;
				for (int j = 0; j < 12; j += 3) {
					if (abs(a[13 + j]) > 16 || abs(a[14 + j]) > 16 || abs(a[15 + j]) > 16) {
						return null;
					}
					pts[j] = (float) -(x + a[13 + j] * k);
					pts[j + 1] = (float) (y + a[14 + j] * k);
					pts[j + 2] = (float) (z + a[15 + j] * k);
				}
			} else {
				double cr = cos(a[7]), sr = sin(a[7]), ct = cos(a[8]), st = sin(a[8]), cy = cos(turn), sy = sin(turn);
				double height = min(512, size * min(1500, abs(a[6])));
				for (int j = 0; j < 4; j++) {
					double l = j == 0 || j == 3 ? -size : size, h = j < 2 ? -height : height;
					double dx = l * cr - h * sr, dy = l * sr + h * cr;
					pts[3 * j] = (float) -(x + cy * dx - sy * dy * st);
					pts[3 * j + 1] = (float) (y + ct * dy);
					pts[3 * j + 2] = (float) (z + sy * dx + cy * dy * st);
				}
			}
			return new Item(pts, color, g.kind.equals("ink") ? min(63, max(0, g.mode + (int) floor(a[12]))) : g.mode,
				(float) min(128, max(-128, a[10])));
		}
	}

	private final class Grain {
		final Group group;
		final int slot;
		final TextureAtlasSprite sprite;
		final boolean eyePart;
		double frameX, frameY, frameZ;
		float r, g, b, alpha, quadSize;

		Grain(TextureAtlasSprite sprite, Group group, int slot) {
			this.sprite = sprite;
			this.group = group;
			this.slot = slot;
			this.eyePart = EYE_PARTS.contains(group.id);
		}

		void place(double t, Vec3 eye) {
			alpha = 0;
			Point q = thread.get();
			if (!q.resolve(group, slot, t, eyePart) || q.size <= .0001) {
				return;
			}
			frameX = worldX(q.x, q.y, q.z);
			frameY = worldY(q.x, q.y, q.z);
			frameZ = worldZ(q.x, q.y, q.z);
			double dx = frameX - eye.x, dy = frameY - eye.y, dz = frameZ - eye.z;
			double dist = sqrt(dx * dx + dy * dy + dz * dz);
			int col = q.color;
			r = (col >>> 16 & 255) / 255f;
			g = (col >>> 8 & 255) / 255f;
			b = (col & 255) / 255f;
			boolean fog = group.kind.equals("halo");
			alpha = (col >>> 24) / 255f * (float) sat((dist - .21) / .72) * (fog ? 0.87f : 1f);
			quadSize = (float) (min(.85, q.size) * (fog ? hazeGain : spotGain));
		}
	}

	private void invalidateFrames() {
		if (frameCacheIdx != null) {
			Arrays.fill(frameCacheIdx, Integer.MIN_VALUE);
		}
	}

	private Frame frameAt(int frameIndex) {
		int victim = 0;
		long oldest = Long.MAX_VALUE;
		for (int s = 0; s < FRAME_CACHE_SLOTS; s++) {
			if (frameCacheIdx[s] == frameIndex) {
				frameCacheUsed[s] = ++frameUseClock;
				return frameCache[s];
			}
			if (frameCacheIdx[s] == Integer.MIN_VALUE) {
				victim = s;
				oldest = Long.MIN_VALUE;
				break;
			}
			if (frameCacheUsed[s] < oldest) {
				oldest = frameCacheUsed[s];
				victim = s;
			}
		}
		Frame target = frameCache[victim];
		if (target == null) {
			target = new Frame(totalQuads, totalSprites);
			frameCache[victim] = target;
		}
		frameCacheIdx[victim] = frameIndex;
		frameCacheUsed[victim] = ++frameUseClock;
		fillFrame(target, frameIndex);
		return target;
	}

	private void fillFrame(Frame f, int frameIndex) {
		f.clear();
		if (stopped) {
			return;
		}
		double raw = frameIndex / 20.0;
		double t;
		if (scene.binding.loop) {
			t = ((raw % scene.duration) + scene.duration) % scene.duration;
		} else if (scene.binding.hold) {
			t = min(scene.duration - .0001, max(0, raw));
		} else {
			t = raw;
		}
		if (t < 0 || t >= scene.duration) {
			return;
		}
		Point p = thread.get();
		for (int li = 0; li < scene.layers.length; li++) {
			Group g = scene.layers[li];
			if (g.particle()) {
				int slot = layerSlot[li];
				boolean halo = g.kind.equals("halo");
				float fog = halo ? 0.87f : 1f;
				double gain = halo ? hazeGain : spotGain;
				for (int i = 0; i < g.count; i += tier, slot++) {
					if (!p.resolve(g, i, t, eyeLayer[li]) || p.size <= .0001) {
						continue;
					}
					int off = slot * SPRITE_STRIDE;
					int col = p.color;
					f.spr[off] = -(float) p.x;
					f.spr[off + 1] = (float) p.y;
					f.spr[off + 2] = (float) p.z;
					f.spr[off + 3] = (float) (min(.85, p.size) * gain);
					f.spr[off + 4] = (col >>> 16 & 255) / 255f;
					f.spr[off + 5] = (col >>> 8 & 255) / 255f;
					f.spr[off + 6] = (col & 255) / 255f;
					f.spr[off + 7] = (col >>> 24) / 255f * fog;
				}
			} else if (g.kind.equals("quad")) {
				int slot = layerSlot[li];
				int stride = quadStride[li];
				boolean eye = eyeLayer[li];
				double k = eyeScale != 1.0 && eye ? eyeScale : 1.0;
				for (int i = 0; i < g.count; i += stride, slot++) {
					if (!p.resolve(g, i, t, eye)) {
						continue;
					}
					int off = slot * 12;
					boolean valid = true;
					for (int j = 0; j < 12; j += 3) {
						double ax = p.a[13 + j], ay = p.a[14 + j], az = p.a[15 + j];
						if (abs(ax) > 16 || abs(ay) > 16 || abs(az) > 16) {
							valid = false;
							break;
						}
						f.qv[off + j] = (float) -(p.x + ax * k);
						f.qv[off + j + 1] = (float) (p.y + ay * k);
						f.qv[off + j + 2] = (float) (p.z + az * k);
					}
					if (valid) {
						f.qc[slot] = p.color;
					}
				}
			}
		}
	}

	private static int mixColor(int c0, int c1, float f) {
		int a0 = c0 >>> 24, r0 = c0 >> 16 & 255, g0 = c0 >> 8 & 255, b0 = c0 & 255;
		int a1 = c1 >>> 24, r1 = c1 >> 16 & 255, g1 = c1 >> 8 & 255, b1 = c1 & 255;
		int a = (int) (a0 + (a1 - a0) * f + .5f);
		int r = (int) (r0 + (r1 - r0) * f + .5f);
		int g = (int) (g0 + (g1 - g0) * f + .5f);
		int b = (int) (b0 + (b1 - b0) * f + .5f);
		return (a << 24) | (r << 16) | (g << 8) | b;
	}

	private void blendFrames(Frame a, Frame b, float f) {
		blendSolidCount = 0;
		blendTransCount = 0;
		blendSprCount = 0;
		for (int i = 0; i < totalQuads; i++) {
			int c0 = a.qc[i], c1 = b.qc[i];
			boolean on0 = (c0 >>> 24) != 0, on1 = (c1 >>> 24) != 0;
			if (!on0 && !on1) {
				blendQc[i] = 0;
				continue;
			}
			int off = i * 12;
			if (!on1) {
				for (int j = 0; j < 12; j++) {
					blendQv[off + j] = a.qv[off + j];
				}
				blendQc[i] = c0;
			} else if (!on0) {
				for (int j = 0; j < 12; j++) {
					blendQv[off + j] = b.qv[off + j];
				}
				blendQc[i] = c1;
			} else {
				for (int j = 0; j < 12; j++) {
					float v0 = a.qv[off + j], v1 = b.qv[off + j];
					blendQv[off + j] = v0 + (v1 - v0) * f;
				}
				blendQc[i] = mixColor(c0, c1, f);
			}
			int alpha = blendQc[i] >>> 24;
			if (alpha == 255) {
				blendSolidIdx[blendSolidCount++] = i;
			} else if (alpha != 0) {
				blendTransIdx[blendTransCount++] = i;
			}
		}
		for (int i = 0; i < totalSprites; i++) {
			int off = i * SPRITE_STRIDE;
			float a0 = a.spr[off + 7], a1 = b.spr[off + 7];
			if (a0 <= 0f && a1 <= 0f) {
				blendSpr[off + 7] = 0f;
				continue;
			}
			if (a1 <= 0f) {
				for (int j = 0; j < SPRITE_STRIDE; j++) {
					blendSpr[off + j] = a.spr[off + j];
				}
			} else if (a0 <= 0f) {
				for (int j = 0; j < SPRITE_STRIDE; j++) {
					blendSpr[off + j] = b.spr[off + j];
				}
			} else {
				for (int j = 0; j < SPRITE_STRIDE; j++) {
					float v0 = a.spr[off + j], v1 = b.spr[off + j];
					blendSpr[off + j] = v0 + (v1 - v0) * f;
				}
			}
			if (blendSpr[off + 7] > 0f) {
				blendSprIdx[blendSprCount++] = i;
			}
		}
	}

	public void drawInstances(RenderLevelStageEvent event, Placement[] placements) {
		drawInstancesAt(event, placements, -1.0);
	}

	public void drawInstancesAt(RenderLevelStageEvent event, Placement[] placements, double localTimeTicks) {
		if (stopped || placements == null || placements.length == 0) {
			return;
		}
		if (!cacheable || !Double.isNaN(cursor)) {
			return;
		}
		float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
		double timeTicks = localTimeTicks < 0.0 ? max(0, tick - 1 + sat(partial)) : max(0, localTimeTicks);
		drawCached(event, placements, timeTicks);
	}

	private boolean eyeVisible(RenderLevelStageEvent event, Placement pl) {
		var frustum = event.getFrustum();
		if (frustum == null) {
			return true;
		}
		double rz = EYE_PIVOT_Y * pl.sp + EYE_PIVOT_Z * pl.cp;
		double cx = pl.ox - rz * pl.si;
		double cy = pl.oy + EYE_PIVOT_Y * pl.cp - EYE_PIVOT_Z * pl.sp;
		double cz = pl.oz + rz * pl.co;
		double r = max(0.5, 8.0 * eyeScale);
		return frustum.isVisible(new AABB(cx - r, cy - r, cz - r, cx + r, cy + r, cz + r));
	}

	private void drawCached(RenderLevelStageEvent event, Placement[] placements, double timeTicks) {
		Camera cam = event.getCamera();
		if (!scene.binding.loop && !scene.binding.hold && timeTicks >= scene.duration * 20.0) {
			return;
		}
		int base = (int) floor(timeTicks);
		float frac = (float) (timeTicks - base);
		if (frac < 0f) {
			frac = 0f;
		} else if (frac > 1f) {
			frac = 1f;
		}
		Frame a = frameAt(base);
		Frame b = frameAt(base + 1);
		blendFrames(a, b, frac);

		Vec3 eye = cam.getPosition();
		PoseStack stack = event.getPoseStack();
		MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
		RenderType meshType = RenderType.debugQuads();
		drawCachedQuads(event, eye, placements, stack, buffers, SOLID, true);
		drawCachedQuads(event, eye, placements, stack, buffers, meshType, false);
		drawCachedSprites(event, cam, eye, placements);
	}

	private void drawCachedQuads(RenderLevelStageEvent event, Vec3 eye, Placement[] placements,
								 PoseStack stack, MultiBufferSource.BufferSource buffers,
								 RenderType renderType, boolean opaquePass) {
		int[] activeIdx = opaquePass ? blendSolidIdx : blendTransIdx;
		int activeCount = opaquePass ? blendSolidCount : blendTransCount;
		if (activeCount == 0) {
			return;
		}
		VertexConsumer out = null;
		double range = scene.binding.range;
		int count = placements == null ? 1 : placements.length;
		for (int pi = 0; pi < count; pi++) {
			Placement pl = placements == null ? selfPlacement : placements[pi];
			if (max(abs(eye.x - pl.ox), max(abs(eye.y - pl.oy), abs(eye.z - pl.oz))) > range) {
				continue;
			}
			boolean showEye = eyeVisible(event, pl);
			stack.pushPose();
			try {
				stack.translate(pl.ox - eye.x, pl.oy - eye.y, pl.oz - eye.z);
				stack.mulPose(pl.rotation);
				Matrix4f pose = stack.last().pose();
				float m00 = pose.m00(), m01 = pose.m01(), m02 = pose.m02();
				float m10 = pose.m10(), m11 = pose.m11(), m12 = pose.m12();
				float m20 = pose.m20(), m21 = pose.m21(), m22 = pose.m22();
				float m30 = pose.m30(), m31 = pose.m31(), m32 = pose.m32();
				for (int k = 0; k < activeCount; k++) {
					int i = activeIdx[k];
					if (!showEye && eyeQuads[i]) {
						continue;
					}
					int rgba = blendQc[i];
					if (out == null) {
						out = buffers.getBuffer(renderType);
					}
					int off = i * 12;
					for (int j = 0; j < 12; j += 3) {
						float lx = blendQv[off + j], ly = blendQv[off + j + 1], lz = blendQv[off + j + 2];
						float x = m00 * lx + m10 * ly + m20 * lz + m30;
						float y = m01 * lx + m11 * ly + m21 * lz + m31;
						float z = m02 * lx + m12 * ly + m22 * lz + m32;
						out.addVertex(x, y, z).setColor(rgba);
					}
				}
			} finally {
				stack.popPose();
			}
		}
		if (out != null) {
			buffers.endBatch(renderType);
		}
	}

	private void drawCachedSprites(RenderLevelStageEvent event, Camera cam, Vec3 eye, Placement[] placements) {
		if (blendSprCount == 0 || grains.length == 0) {
			return;
		}
		Quaternionf rot = cam.rotation();
		Vector3f right = new Vector3f(1.0F, 0.0F, 0.0F).rotate(rot);
		Vector3f up = new Vector3f(0.0F, 1.0F, 0.0F).rotate(rot);
		BufferBuilder buffer = null;
		double range = scene.binding.range;
		int count = placements == null ? 1 : placements.length;
		for (int pi = 0; pi < count; pi++) {
			Placement pl = placements == null ? selfPlacement : placements[pi];
			if (max(abs(eye.x - pl.ox), max(abs(eye.y - pl.oy), abs(eye.z - pl.oz))) > range) {
				continue;
			}
			double tx = pl.ox - eye.x, ty = pl.oy - eye.y, tz = pl.oz - eye.z;
			double co = pl.co, si = pl.si, cp = pl.cp, sp = pl.sp;
			boolean showEye = eyeVisible(event, pl);
			for (int k = 0; k < blendSprCount; k++) {
				int i = blendSprIdx[k];
				if (!showEye && eyeSprites[i]) {
					continue;
				}
				int off = i * SPRITE_STRIDE;
				float baseAlpha = blendSpr[off + 7];
				if (baseAlpha <= .00391f) {
					continue;
				}
				float lx = blendSpr[off], ly = blendSpr[off + 1], lz = blendSpr[off + 2];
				double rz = ly * sp + lz * cp;
				double wx = tx + lx * co - rz * si;
				double wy = ty + ly * cp - lz * sp;
				double wz = tz + lx * si + rz * co;
				double dist = sqrt(wx * wx + wy * wy + wz * wz);
				float alpha = baseAlpha * (float) sat((dist - .21) / .72);
				if (alpha <= .00391f) {
					continue;
				}
				if (buffer == null) {
					RenderSystem.enableDepthTest();
					RenderSystem.depthMask(true);
					RenderSystem.setShader(GameRenderer::getParticleShader);
					RenderSystem.setShaderTexture(0, PARTICLE_ATLAS);
					RenderSystem.enableBlend();
					RenderSystem.defaultBlendFunc();
					buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
				}
				float s = blendSpr[off + 3];
				float r = blendSpr[off + 4], g = blendSpr[off + 5], b = blendSpr[off + 6];
				TextureAtlasSprite sprite = grains[i].sprite;
				float u0 = sprite.getU0(), u1 = sprite.getU1(), v0 = sprite.getV0(), v1 = sprite.getV1();
				float rx = right.x() * s, ry = right.y() * s, rzf = right.z() * s;
				float ux = up.x() * s, uy = up.y() * s, uz = up.z() * s;
				float px = (float) wx, py = (float) wy, pz = (float) wz;
				buffer.addVertex(px + rx - ux, py + ry - uy, pz + rzf - uz)
					.setUv(u1, v1).setColor(r, g, b, alpha).setLight(0xf000f0);
				buffer.addVertex(px + rx + ux, py + ry + uy, pz + rzf + uz)
					.setUv(u1, v0).setColor(r, g, b, alpha).setLight(0xf000f0);
				buffer.addVertex(px - rx + ux, py - ry + uy, pz - rzf + uz)
					.setUv(u0, v0).setColor(r, g, b, alpha).setLight(0xf000f0);
				buffer.addVertex(px - rx - ux, py - ry - uy, pz - rzf - uz)
					.setUv(u0, v1).setColor(r, g, b, alpha).setLight(0xf000f0);
			}
		}
		if (buffer != null) {
			MeshData mesh = buffer.build();
			if (mesh != null) {
				BufferUploader.drawWithShader(mesh);
			}
			RenderSystem.depthMask(true);
			RenderSystem.disableBlend();
		}
	}

	record Item(float[] v, int rgba, int index, float phase) {
	}

	public void draw(RenderLevelStageEvent event) {
		if (stopped) {
			return;
		}
		if (cacheable && Double.isNaN(cursor)) {
			float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
			drawCached(event, null, max(0, tick - 1 + sat(partial)));
			return;
		}
		drawLegacy(event);
	}

	private void drawLegacy(RenderLevelStageEvent event) {
		Camera cam = event.getCamera();
		float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
		double t = clock(partial);
		if (stopped || t < 0 || t >= scene.duration) {
			return;
		}
		Vec3 pos = cam.getPosition();
		double dx = pos.x - ox, dy = pos.y - oy, dz = pos.z - oz;
		if (max(abs(dx), max(abs(dy), abs(dz))) > scene.binding.range) {
			return;
		}
		List<Item> solid = new ArrayList<>();
		List<Item> mesh = new ArrayList<>();
		for (Group g : scene.layers) {
			if (g.particle()) {
				continue;
			}
			if (!g.kind.equals("quad")) {
				continue;
			}
			Point p = thread.get();
			for (int i = 0; i < g.count; i++) {
				if (!p.resolve(g, i, t, EYE_PARTS.contains(g.id))) {
					continue;
				}
				Item part = p.vertices(g);
				if (part == null) {
					continue;
				}
				if ((part.rgba >>> 24) == 255) {
					solid.add(part);
				} else {
					mesh.add(part);
				}
			}
		}
		if (!solid.isEmpty() || !mesh.isEmpty()) {
			MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
			PoseStack stack = event.getPoseStack();
			stack.pushPose();
			try {
				stack.translate(-dx, -dy, -dz);
				stack.mulPose(new Matrix4f().rotationY((float) -yaw));
				if (pitch != 0.0) {
					stack.mulPose(new Matrix4f().rotationX((float) pitch));
				}
				Matrix4f pose = stack.last().pose();
				if (!solid.isEmpty()) {
					VertexConsumer out = buffers.getBuffer(SOLID);
					for (Item part : solid) {
						for (int j = 0; j < 12; j += 3) {
							out.addVertex(pose, part.v[j], part.v[j + 1], part.v[j + 2]).setColor(part.rgba);
						}
					}
					buffers.endBatch(SOLID);
				}
				if (!mesh.isEmpty()) {
					RenderType type = RenderType.debugQuads();
					VertexConsumer out = buffers.getBuffer(type);
					for (Item part : mesh) {
						for (int j = 0; j < 12; j += 3) {
							out.addVertex(pose, part.v[j], part.v[j + 1], part.v[j + 2]).setColor(part.rgba);
						}
					}
					buffers.endBatch(type);
				}
			} finally {
				stack.popPose();
			}
		}
		drawSprites(cam, pos, t);
	}

	private void drawSprites(Camera cam, Vec3 eye, double t) {
		if (grains.length == 0) {
			return;
		}
		Quaternionf rot = cam.rotation();
		BufferBuilder buffer = null;
		for (Grain grain : grains) {
			if (stopped) {
				return;
			}
			grain.place(t, eye);
			if (grain.alpha <= .00391f) {
				continue;
			}
			if (buffer == null) {
				RenderSystem.enableDepthTest();
				RenderSystem.depthMask(true);
				RenderSystem.setShader(GameRenderer::getParticleShader);
				RenderSystem.setShaderTexture(0, PARTICLE_ATLAS);
				RenderSystem.enableBlend();
				RenderSystem.defaultBlendFunc();
				buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
			}
			float px = (float) (grain.frameX - eye.x);
			float py = (float) (grain.frameY - eye.y);
			float pz = (float) (grain.frameZ - eye.z);
			float s = grain.quadSize;
			TextureAtlasSprite sprite = grain.sprite;
			float u0 = sprite.getU0(), u1 = sprite.getU1(), v0 = sprite.getV0(), v1 = sprite.getV1();
			spriteVertex(buffer, rot, px, py, pz, 1.0F, -1.0F, s, u1, v1, grain);
			spriteVertex(buffer, rot, px, py, pz, 1.0F, 1.0F, s, u1, v0, grain);
			spriteVertex(buffer, rot, px, py, pz, -1.0F, 1.0F, s, u0, v0, grain);
			spriteVertex(buffer, rot, px, py, pz, -1.0F, -1.0F, s, u0, v1, grain);
		}
		if (buffer != null) {
			MeshData mesh = buffer.build();
			if (mesh != null) {
				BufferUploader.drawWithShader(mesh);
			}
			RenderSystem.depthMask(true);
			RenderSystem.disableBlend();
		}
	}

	private static void spriteVertex(BufferBuilder buffer, Quaternionf rot, float x, float y, float z,
									 float ox, float oy, float size, float u, float v, Grain grain) {
		Vector3f p = new Vector3f(ox, oy, 0.0F).rotate(rot).mul(size).add(x, y, z);
		buffer.addVertex(p.x, p.y, p.z)
			.setUv(u, v)
			.setColor(grain.r, grain.g, grain.b, grain.alpha)
			.setLight(0xf000f0);
	}
}