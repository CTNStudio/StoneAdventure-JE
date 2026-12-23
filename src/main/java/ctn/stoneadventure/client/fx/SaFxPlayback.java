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

/**
 * 一次有限的场特效播放实例：原点与朝向独立于相机和关卡时间。
 * 本地 X 轴朝面向 +Z 的观察者右侧；pitch 是绕本地 X 轴的俯仰角，
 * 负值让本地 -Z（光束方向）向下倾斜，用来把整套特效从高处对准目标点。
 */
public final class SaFxPlayback implements AutoCloseable {
	public record Follow(double x, double y, double z, double yaw, boolean moving) {
	}

	@FunctionalInterface
	public interface History {
		Follow at(double seconds);
	}

	/**
	 * 不透明四边形（alpha == 255）用的渲染类型：不混合、写深度，
	 * 这样后画的水等半透明地形不会把它盖掉，后面的粒子也能被它正确遮挡。
	 */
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

	/** 原版粒子图集位置（与 ParticleEngine 注册的图集同一个路径）。 */
	private static final ResourceLocation PARTICLE_ATLAS = ResourceLocation.withDefaultNamespace("textures/atlas/particles.png");
	/** 眼球缩放枢轴（本地坐标，V2 眼球前脸中心 z≈1.96）：缩放后激光起点（z≈1.96）仍在眼内。 */
	private static final double EYE_PIVOT_X = 0.0, EYE_PIVOT_Y = 3.25, EYE_PIVOT_Z = 1.96;
	/** 属于“眼球”的程序层（V2 像素风）：随 eyeScale 一起绕枢轴缩小；光束、声波环、冲击与碎屑保持原样。 */
	private static final Set<String> EYE_PARTS = Set.of(
		"shellEdges", "outerShell", "sculkLids", "pixelSclera", "pixelIris", "pixelGlints",
		"ambientPixels", "squareInflow", "pupilCore", "chargeBloom", "fadingSoul");

	private final double ox, oy, oz, co, si, yaw, pitch, cp, sp;
	private final ClientLevel level;
	public final Scene scene;
	private final History motion;
	private double eyeScale = 1.0;
	// 标量尺寸描述的是“可见光点”，原版粒子图集里各 sprite 占画布的比例不同，所以乘上补偿系数。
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
	}

	public boolean active() {
		return !stopped;
	}

	/** 把眼球相关层绕眼白前脸中心缩放（1 为原尺寸，越小巨眼越小）；光束、冲击环与落点特效不受影响。 */
	public void eyeScale(double scale) {
		this.eyeScale = scale;
	}

	public void advance() {
		tick++;
		epoch++;
		if (!scene.binding.loop && !scene.binding.hold && tick > ceil(scene.duration * 20)) {
			close();
		}
	}

	/** 固定时钟，供调试/截图用；正常播放不会调用。 */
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

	/** 本地逻辑坐标 (x, y, z) → 世界坐标：先绕 X 轴俯仰，再绕 Y 轴偏航（顶点 x 取反），最后平移到原点。 */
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
				// 走过一段就视为一次事件，停下来之后各小段还会继续下落。
				if (offset > 0 && Double.isNaN(dropped[j])) {
					dropped[j] = data[7];
				}
				double lapse = Double.isNaN(cursor) ? (Double.isNaN(dropped[j]) ? 0 : max(0, data[7] - dropped[j])) : max(0, offset / 1.75);
				table[j] = data.clone();
				table[j][7] = lapse;
			}
			progress = table;
		}
		signals = data.clone();
	}

	public double seconds() {
		return tick * .05;
	}

	public double[] samplePosition(Group g, int i, double t) {
		Point p = thread.get();
		return p.resolve(g, i, t) ? new double[]{p.x, p.y, p.z, p.size} : null;
	}

	/** 贴地图层用的碰撞面缓存：只缓存方块碰撞盒，不缓存整列高度。 */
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
		// 向下投影可能爬升两格；脚底接触不该抓到头顶的桥，也不该落到远处的下层地面。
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
			// Y 轴查询时的后两个参数按 Z、X 的循环顺序传入。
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
				// 只在露天的可行走表面上沉积，不把探出的屋顶当地面。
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

		boolean resolve(Group g, int i, double t) {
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
			if (eyeScale != 1.0 && EYE_PARTS.contains(g.id)) {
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
				// 位置已在 resolve 里缩放；顶点偏移同样按 eyeScale 缩，绕枢轴的点变换才完整。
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
		double frameX, frameY, frameZ;
		float r, g, b, alpha, quadSize;

		Grain(TextureAtlasSprite sprite, Group group, int slot) {
			this.sprite = sprite;
			this.group = group;
			this.slot = slot;
		}

		void place(double t, Vec3 eye) {
			alpha = 0;
			Point q = thread.get();
			if (!q.resolve(group, slot, t) || q.size <= .0001) {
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

	record Item(float[] v, int rgba, int index, float phase) {
	}

	/**
	 * 在 RenderLevelStageEvent.Stage.AFTER_PARTICLES 调用：
	 * 先画不透明四边形，再画半透明四边形，最后画 point / halo 光点精灵。
	 */
	public void draw(RenderLevelStageEvent event) {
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
			// 本特效只包含 quad / point / halo 三种层；ink 与 field 依赖 26.4 专属渲染管线，跳过。
			if (!g.kind.equals("quad")) {
				continue;
			}
			Point p = thread.get();
			for (int i = 0; i < g.count; i++) {
				if (!p.resolve(g, i, t)) {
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

	/** 用原版粒子图集 sprite 手绘朝向相机的公告板四边形，满亮度，按层与槽位顺序输出。 */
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