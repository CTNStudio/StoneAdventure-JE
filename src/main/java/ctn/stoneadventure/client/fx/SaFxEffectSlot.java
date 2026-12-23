package ctn.stoneadventure.client.fx;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import ctn.stoneadventure.client.fx.SaFxPlayback.Follow;
import ctn.stoneadventure.client.fx.SaFxProgram.Binding;
import ctn.stoneadventure.client.fx.SaFxProgram.Scene;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.block.ChestBlock;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import static java.lang.Math.*;

/**
 * 可复用的客户端特效槽位：挂载一次，不要每次施法都新建。
 * fire() 需在客户端线程调用；每个槽位同一时间只持有一个播放实例。
 */
public final class SaFxEffectSlot {
	private final Scene scene;
	private boolean armed;
	private Object world, owner;
	private boolean mounted;
	private double x, y, z, yaw, distance, speed, walk, ceiling;
	private Track track;
	private SaFxPlayback player;
	private boolean swinging;
	private float priorSwing;
	private BlockPos pending;
	private Object chestLevel, chestOwner;
	private int left, frame, previous = -10000;
	public int launches;
	public String reason = "";

	public SaFxEffectSlot(String assetKey) {
		scene = SaFxProgram.load(assetKey);
	}

	public void arm(boolean enabled) {
		armed = enabled;
		if (!enabled) {
			clearPending();
			swinging = false;
			previous = -10000;
		}
	}

	public boolean fire(BlockPos target) {
		return fire(target, .74);
	}

	public boolean fire(BlockPos target, double rate) {
		Minecraft c = Minecraft.getInstance();
		if (!mounted) {
			throw new IllegalStateException("Mount the slot once from your client entrypoint before fire()");
		}
		if (!c.isSameThread()) {
			throw new IllegalStateException("Use the client thread");
		}
		if (!Double.isFinite(rate) || c.player == null || c.level == null || c.player.isSpectator() || !c.player.isAlive()) {
			return false;
		}
		activate(c, "manual", target, max(0, min(1, rate)));
		return running();
	}

	public boolean running() {
		return player != null && player.active();
	}

	public SaFxPlayback active() {
		return player;
	}

	public Scene selected() {
		return scene;
	}

	public void stop() {
		if (player != null) {
			player.close();
		}
		world = null;
		owner = null;
		player = null;
		track = null;
		clearPending();
	}

	private void clearPending() {
		pending = null;
		left = 0;
		chestLevel = null;
		chestOwner = null;
	}

	private void note(Minecraft c, String s) {
		c.gui.setOverlayMessage(Component.literal(s), false);
	}

	private BlockPos standing(Minecraft c) {
		LocalPlayer p = c.player;
		return BlockPos.containing(p.getX(), p.getY() - .015, p.getZ());
	}

	private void attach(BlockPos b, boolean above) {
		x = b.getX() + .5;
		y = b.getY() + (above ? 1 : 0);
		z = b.getZ() + .5;
	}

	private final class Track implements SaFxPlayback.History {
		final Follow[] samples = new Follow[128];
		int size;

		boolean add(double x, double y, double z, double yaw) {
			boolean moving = false;
			if (size > 0) {
				Follow b = samples[(size - 1) & 127];
				double dist = hypot(x - b.x(), z - b.z());
				if (dist > 4. || abs(y - b.y()) > 4.) {
					return false;
				}
				moving = dist > .015;
				yaw = b.yaw() + atan2(sin(yaw - b.yaw()), cos(yaw - b.yaw()));
			}
			samples[size++ & 127] = new Follow(x, y, z, yaw, moving);
			return true;
		}

		@Override
		public Follow at(double time) {
			if (time < -.0001 || size == 0) {
				return null;
			}
			double f = min(size - 1, max(0., time * 20.));
			int k = (int) floor(f);
			if (k < size - 128) {
				return null;
			}
			Follow a = samples[k & 127];
			if (k == size - 1) {
				return a;
			}
			Follow b = samples[(k + 1) & 127];
			f -= k;
			return new Follow(a.x() + f * (b.x() - a.x()), a.y() + f * (b.y() - a.y()), a.z() + f * (b.z() - a.z()),
				a.yaw() + f * (b.yaw() - a.yaw()), b.moving());
		}
	}

	private void tickInputs(Minecraft c) {
		LocalPlayer p = c.player;
		Binding a = selected().binding;
		if (track != null) {
			double u = x - p.getX(), v = p.getZ() - z;
			if (!track.add(u * cos(yaw) - v * sin(yaw), p.getY() - y, u * sin(yaw) + v * cos(yaw), toRadians(p.getYRot()) - yaw)) {
				stop();
				return;
			}
		}
		if (a.at.equals("span")) {
			double q = -(p.getX() - x) * sin(yaw) + (p.getZ() - z) * cos(yaw);
			double side = (p.getX() - x) * cos(yaw) + (p.getZ() - z) * sin(yaw);
			if (abs(side) < 1.85 && p.getY() >= y - .52 && p.getY() < y + 2.6) {
				walk = max(walk, q);
			}
			if (walk > distance + 1.7) {
				stop();
				return;
			}
		}
		double near = max(0, min(1, (36 - hypot(p.getX() - x, p.getZ() - z)) / 14));
		double hand = p.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
		if (a.at.equals("mirror")) {
			double lateral = -(p.getX() - x) * cos(yaw) - (p.getZ() - z) * sin(yaw);
			double forward = -((p.getZ() - z) * cos(yaw) - (p.getX() - x) * sin(yaw)) - distance;
			if (abs(lateral) > 10 || abs(forward) > 10 || abs(p.getY() - y) > 8) {
				stop();
				return;
			}
			var gait = p.walkAnimation;
			InteractionHand arm = p.swingingArm == null ? InteractionHand.MAIN_HAND : p.swingingArm;
			double swing = p.swinging ? sin(PI * p.getAttackAnim(1.0F)) * hand : 0;
			if (p.swinging && arm != InteractionHand.MAIN_HAND) {
				swing = -swing;
			}
			player.input(max(-1, min(1, cos(gait.position() * .6662) * gait.speed() * 1.3)), swing, p.isCrouching() ? 1 : 0, p.getY() - y,
				lateral, forward, yaw - toRadians(p.getYRot()), toRadians(p.getXRot()));
		} else {
			player.input(speed, distance, walk, ceiling, near, hand, toRadians(p.getYRot()) - yaw, player.seconds());
		}
	}

	private boolean hasGap(Minecraft c, double x, double z, double y, BlockPos b, double distance) {
		for (double f = .75; f < distance - .5; f += .5) {
			BlockPos q = BlockPos.containing(x + (b.getX() + .5 - x) * f / distance, y - .1, z + (b.getZ() + .5 - z) * f / distance);
			if (c.level.getBlockState(q).getCollisionShape(c.level, q).isEmpty()) {
				return true;
			}
		}
		return false;
	}

	private void activate(Minecraft c, String origin, BlockPos target, double rate) {
		LocalPlayer p = c.player;
		Scene scene = selected();
		Binding b = scene.binding;
		stop();
		x = p.getX();
		y = p.getY();
		z = p.getZ();
		yaw = b.axis ? 0 : toRadians(p.getYRot());
		speed = rate;
		walk = 0;
		distance = b.reach;
		ceiling = 28;
		switch (b.at) {
			case "surface", "source_block", "target" -> {
				boolean above = !b.at.equals("source_block");
				if (target == null && b.at.equals("target")) {
					var pointed = p.pick(128., 1f, false);
					if (pointed instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
						target = hit.getBlockPos();
					}
				}
				if (target == null && b.at.equals("source_block")) {
					var pointed = p.pick(5., 1f, false);
					if (pointed instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
						&& c.level.getBlockState(hit.getBlockPos()).getBlock() instanceof ChestBlock) {
						target = hit.getBlockPos();
					}
				}
				if (target != null) {
					attach(target, above);
				} else if (b.at.equals("surface")) {
					attach(standing(c), true);
				} else if (b.at.equals("source_block")) {
					x -= sin(yaw) * 4;
					z += cos(yaw) * 4;
				} else {
					attach(standing(c), true);
				}
				if (b.at.equals("source_block")) {
					yaw = atan2(p.getX() - x, z - p.getZ());
				}
				if (b.at.equals("target")) {
					// 1.21.1 没有按维度读取云高的接口，这里沿用原版默认高度的保守值。
					ceiling = 96;
				}
			}
			case "standing_block" -> attach(standing(c), false);
			case "span" -> {
				note(c, "视觉预览 · 没有碰撞，不能踩踏 · 默认八格");
				var pointed = p.pick(16., 1f, false);
				if (pointed instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
					var w = hit.getBlockPos();
					double r = hypot(w.getX() + .5 - x, w.getZ() + .5 - z);
					if (r > 2. && r <= 16 && abs(w.getY() + 1 - y) < .10 && hasGap(c, x, z, y, w, r)) {
						yaw = atan2(x - w.getX() - .5, w.getZ() + .5 - z);
						distance = r;
						note(c, "仅视觉 · 对岸约 " + Math.round(r) + " 格，不能踩踏");
					}
				}
			}
			case "mirror", "fixed" -> {
				x -= sin(yaw) * b.reach;
				z += cos(yaw) * b.reach;
			}
			case "hand" -> {
			}
			default -> throw new IllegalArgumentException("Unsupported anchor");
		}
		y += b.offset;
		int tier = switch (c.options.particles().get()) {
			case ALL -> 1;
			case DECREASED -> 2;
			default -> 3;
		};
		if (scene.mobile()) {
			track = new Track();
		}
		player = new SaFxPlayback(c, scene, x, y, z, yaw, tier, track);
		world = c.level;
		owner = p;
		tickInputs(c);
		reason = origin;
		launches++;
	}

	private void tick(Minecraft c) {
		if (player != null && !player.active()) {
			stop();
		}
		if (!armed && player == null && pending == null) {
			return;
		}
		frame++;
		LocalPlayer p = c.player;
		if (p == null || c.level == null || p.isSpectator() || !p.isAlive() || world != null && (world != c.level || owner != p)) {
			stop();
			swinging = false;
			return;
		}
		if (running()) {
			Binding b = selected().binding;
			// 先用旧锚点判距离，脚下方块锚点才能在同维度传送后重新绑定。
			if (p.distanceToSqr(x, y, z) > b.range * b.range) {
				stop();
				return;
			}
			if (b.at.equals("standing_block") && !standing(c).equals(BlockPos.containing(x, y + .15, z))) {
				if (p.onGround()) {
					activate(c, "step", null, speed);
				}
			}
			if (running()) {
				// 背包界面遮住整个开启动画时，滚动时钟仍要保留。
				if (!(b.event.equals("chest_open") && c.screen instanceof AbstractContainerScreen<?>)) {
					player.advance();
				}
				tickInputs(c);
				if (!running() || p.distanceToSqr(x, y, z) > b.range * b.range) {
					stop();
				}
			}
		}
		if (pending != null) {
			if (--left <= 0 || chestLevel != c.level || chestOwner != p
				|| p.distanceToSqr(pending.getX() + .5, pending.getY() + .5, pending.getZ() + .5) > 36
				|| !(c.level.getBlockState(pending).getBlock() instanceof ChestBlock)) {
				clearPending();
			} else if (c.screen instanceof AbstractContainerScreen<?> && selected().binding.event.equals("chest_open")) {
				activate(c, "chest_open", pending, .5);
			}
		}
		InteractionHand arm = p.swingingArm == null ? InteractionHand.MAIN_HAND : p.swingingArm;
		boolean swing = p.swinging;
		float phase = p.getAttackAnim(1.0F);
		if (armed && c.screen == null) {
			if (swing && (!swinging || phase + .12f < priorSwing) && selected().binding.event.equals("sword_swing")
				&& p.getMainHandItem().is(ItemTags.SWORDS)) {
				if (arm == InteractionHand.MAIN_HAND) {
					double sec = max(.08, (p.swingTime + 1) / 20.);
					if (frame - previous > 0 && frame - previous < 9) {
						sec = min(sec, (frame - previous) * .05);
					}
					previous = frame;
					activate(c, "sword_swing", null, min(1, max(0, (.54 - sec) / .382)));
				}
			}
		}
		swinging = swing;
		priorSwing = phase;
	}

	private void onTick(ClientTickEvent.Post event) {
		tick(Minecraft.getInstance());
	}

	private void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		Minecraft c = Minecraft.getInstance();
		LocalPlayer p = c.player;
		if (!armed || p == null || c.level == null || event.getLevel() != c.level || event.getEntity() != p || p.isSpectator() || !p.isAlive()
			|| event.getHand() != InteractionHand.MAIN_HAND) {
			return;
		}
		clearPending();
		BlockPos target = event.getPos();
		String eventName = selected().binding.event;
		if (eventName.equals("sneak_surface") && p.isShiftKeyDown() && event.getFace() == Direction.UP
			&& p.distanceToSqr(target.getX() + .5, target.getY() + 1, target.getZ() + .5) < 9.) {
			activate(c, "sneak_surface", target, .5);
		}
		if (eventName.equals("chest_open") && event.getLevel().getBlockState(target).getBlock() instanceof ChestBlock) {
			pending = target.immutable();
			chestLevel = event.getLevel();
			chestOwner = p;
			left = 30;
		}
	}

	private void onRenderLevelStage(RenderLevelStageEvent event) {
		if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
			return;
		}
		Minecraft c = Minecraft.getInstance();
		if (running() && world == c.level) {
			player.draw(event);
		}
	}

	private void onRegisterClientCommands(RegisterClientCommandsEvent event) {
		CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
		dispatcher.register(Commands.literal("sa_fx")
			.executes(ctx -> fireAt(ctx, null))
			.then(Commands.literal("stop").executes(ctx -> {
				stop();
				ctx.getSource().sendSuccess(() -> Component.literal("已停止特效"), false);
				return 1;
			}))
			.then(Commands.literal("gaze").executes(ctx -> {
				LocalPlayer p = Minecraft.getInstance().player;
				if (p == null) {
					return 0;
				}
				SaFxSkyGaze.play(p.getX(), p.getY() + 1.0, p.getZ());
				ctx.getSource().sendSuccess(() -> Component.literal("已释放「千目悬空」"), false);
				return 1;
			}))
			.then(Commands.argument("pos", BlockPosArgument.blockPos())
				.executes(ctx -> fireAt(ctx, BlockPosArgument.getLoadedBlockPos(ctx, "pos")))));
	}

	private int fireAt(CommandContext<CommandSourceStack> ctx, BlockPos pos) {
		Minecraft c = Minecraft.getInstance();
		if (c.player == null) {
			return 0;
		}
		if (pos == null) {
			pos = standing(c);
		}
		boolean ok = fire(pos, .74);
		ctx.getSource().sendSuccess(() -> Component.literal(ok ? "已释放特效：" + scene.title : "释放失败：当前无法播放"), false);
		return ok ? 1 : 0;
	}

	/** 挂到 NeoForge 事件总线并注册调试命令；只调用一次。 */
	public void mount() {
		if (mounted) {
			return;
		}
		mounted = true;
		NeoForge.EVENT_BUS.addListener(this::onTick);
		NeoForge.EVENT_BUS.addListener(this::onRightClickBlock);
		NeoForge.EVENT_BUS.addListener(this::onRenderLevelStage);
		NeoForge.EVENT_BUS.addListener(this::onRegisterClientCommands);
	}
}