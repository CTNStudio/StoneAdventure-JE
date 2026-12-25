package ctn.stoneadventure.client.fx;

import com.google.gson.Gson;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import static java.lang.Math.abs;
import static java.lang.Math.floor;
import static java.lang.Math.max;
import static java.lang.Math.min;

public final class SaFxProgram {
	private static final String RESOURCE_ROOT = "/assets/stoneadventure/fx/effects/";
	private static final String EXPORT_TARGET = "java-26.4-fabric";
	private static final String ENVELOPE_FORMAT = "automods-field-asset-1";
	private static final String ENVELOPE_RUNTIME = "field-r4.3.1";
	private static final String SCENE_FORMAT = "prism-field-1";

	public static final class Binding {
		public String event, at, filter, fixture;
		public boolean loop, hold, axis;
		public double offset, reach, range, scale;
	}

	public static final class Scene {
		public Binding binding;
		public String id, title, anchor, target, format, source;
		public int seed;
		public double duration;
		public String[] tech;
		public Group[] layers;

		public boolean mobile() {
			return anchor.equals("body") || anchor.equals("north");
		}

		public void validate() {
			if (!EXPORT_TARGET.equals(target) || !SCENE_FORMAT.equals(format) || duration < .4 || duration > 24 || !Double.isFinite(duration)
				|| layers.length < 1 || layers.length > 40 || !Set.of("body", "north", "land", "stage", "rear").contains(anchor)) {
				bad();
			}
			if (binding == null || binding.range < 1 || binding.range > 512 || binding.reach < 1 || binding.reach > 16
				|| !"any".equals(binding.filter) && !"soil".equals(binding.filter) && !"open_sky".equals(binding.filter)) {
				bad();
			}
			if (!Double.isFinite(binding.reach) || !Double.isFinite(binding.range) || !Double.isFinite(binding.offset)
				|| abs(binding.offset) > 4 || binding.loop && binding.hold
				|| !Set.of("surface", "source_block", "hand", "span", "target", "standing_block", "fixed", "mirror").contains(binding.at)
				|| !Set.of("manual", "sneak_surface", "chest_open", "sword_swing").contains(binding.event)) {
				bad();
			}
			HashSet<String> names = new HashSet<>();
			int total = 0, operations = 0, emitters = 0, planes = 0, patches = 0, tiles = 0, quads = 0, surface = 0;
			for (Group g : layers) {
				if (!names.add(g.id)) {
					bad();
				}
				g.validate();
				total += g.count;
				operations += g.count * g.code.length / 4;
				if (g.particle()) {
					emitters += g.count;
				}
				if (g.kind.equals("field")) {
					planes += g.count;
					if (g.ground) {
						patches += g.count;
					}
				}
				if (g.kind.equals("quad")) {
					quads += g.count;
				}
				if (g.kind.equals("ink")) {
					tiles += g.count;
				}
				if (g.ground) {
					surface += g.count;
				}
			}
			if (total > 5000 || operations > 540000 || emitters > 2304 || planes > 14 + Math.min(patches, 64)
				|| tiles > 190 || quads > 2304 || surface > 1200) {
				bad();
			}
		}
	}

	static void bad() {
		throw new IllegalArgumentException("Unsupported Prism effect program");
	}

	private static final class Envelope {
		String format, key, target, runtime;
		Scene compiled;
	}

	public static Scene load(String key) {
		if (key == null || !key.matches("[a-z][a-z0-9_]{0,47}")) {
			bad();
		}
		String path = RESOURCE_ROOT + key + ".vfx.json";
		try (InputStream in = SaFxProgram.class.getResourceAsStream(path)) {
			if (in == null) {
				throw new IllegalStateException("Unknown packaged effect " + key);
			}
			byte[] raw = in.readNBytes(3000001);
			if (raw.length > 3000000) {
				bad();
			}
			SaFxInstalled.require(key, raw);
			Envelope e = new Gson().fromJson(new String(raw, StandardCharsets.UTF_8), Envelope.class);
			if (e == null || !ENVELOPE_FORMAT.equals(e.format) || !ENVELOPE_RUNTIME.equals(e.runtime)
				|| !EXPORT_TARGET.equals(e.target) || !key.equals(e.key) || e.compiled == null
				|| !key.equals(e.compiled.id.toLowerCase(Locale.ROOT))) {
				bad();
			}
			e.compiled.validate();
			return e.compiled;
		} catch (IOException ex) {
			throw new UncheckedIOException(ex);
		}
	}

	public static final class Group {
		public String id, kind;
		public int count, salt, mode, step;
		public boolean ground, moving;
		public double[] code;
		public int[] out, colors;
		double cr0, cg0, cb0, crd, cgd, cbd;

		public boolean particle() {
			return kind.equals("point") || kind.equals("halo");
		}

		void validate() {
			int c0 = colors[0], c1 = colors[1];
			cr0 = c0 >> 16 & 255;
			cg0 = c0 >> 8 & 255;
			cb0 = c0 & 255;
			crd = (c1 >> 16 & 255) - cr0;
			cgd = (c1 >> 8 & 255) - cg0;
			cbd = (c1 & 255) - cb0;
			if (!Set.of("point", "halo", "quad", "ink", "field").contains(kind) || count < 1 || count > 2048 || colors.length != 2
				|| out.length != (kind.equals("quad") ? 25 : 13) || code.length % 4 != 0 || code.length > 3128
				|| mode < 0 || mode > (kind.equals("field") ? 16 : 63)) {
				bad();
			}
			for (int k = 0; k < code.length; k += 4) {
				if (!reg(code[k], 23)) {
					bad();
				}
				if (code[k] != 0) {
					for (int j = 1; j < 4; j++) {
						if (!reg(code[k + j], 18 + k / 4)) {
							bad();
						}
					}
				} else if (!Double.isFinite(code[k + 1]) || abs(code[k + 1]) > 1e6) {
					bad();
				}
			}
			for (int ix : out) {
				if (!reg(ix, 18 + code.length / 4)) {
					bad();
				}
			}
		}

		static boolean reg(double x, int end) {
			return x >= 0 && x < end && x == floor(x);
		}
	}

	public static final class Machine {
		public final double[] w = new double[800];
		public final double[] a = new double[25];

		static double random(int z) {
			z = (z ^ (z >>> 16)) * 0x7feb352d;
			z = (z ^ (z >>> 15)) * 0x846ca68b;
			return Integer.toUnsignedLong(z ^ (z >>> 16)) / 4294967296.;
		}

		public static double sat(double x) {
			return min(1, max(0, x));
		}

		public void run(Group layer, double t, double duration, int i, double[] signals) {
			System.arraycopy(signals, 0, w, 10, 8);
			double[] ops = layer.code;
			w[0] = t;
			w[1] = i;
			w[2] = layer.count;
			w[3] = (i + .5) / w[2];
			int key = layer.salt + i * 4;
			w[4] = random(key);
			w[5] = random(key + 1);
			w[6] = random(key + 2);
			w[7] = random(key + 3);
			w[8] = t / duration;
			w[9] = duration;
			for (int p = 0, j = 18; p < ops.length; p += 4, j++) {
				int op = (int) ops[p];
				if (op == 0) {
					w[j] = ops[p + 1];
					continue;
				}
				double x = w[(int) ops[p + 1]], y = w[(int) ops[p + 2]], z = w[(int) ops[p + 3]];
				double v = switch (op) {
					case 1 -> x + y;
					case 2 -> x - y;
					case 3 -> x * y;
					case 4 -> abs(y) < 1e-8 ? 0 : x / y;
					case 5 -> -x;
					case 6 -> Math.sin(x);
					case 7 -> Math.cos(x);
					case 8 -> abs(x);
					case 9 -> Math.sqrt(max(0, x));
					case 10 -> floor(x);
					case 11 -> x - floor(x);
					case 12 -> min(x, y);
					case 13 -> max(x, y);
					case 14 -> sat(x);
					case 15 -> {
						double s = abs(y - x) < 1e-8 ? (z >= y ? 1. : 0.) : sat((z - x) / (y - x));
						yield s * s * (3 - 2 * s);
					}
					case 16 -> x + (y - x) * z;
					case 17 -> Math.atan2(x, y);
					case 18 -> Math.exp(min(12, max(-60, x)));
					case 19 -> Math.pow(max(0, x), min(32, max(0, y)));
					case 20 -> x < y ? 1 : 0;
					case 21 -> x > 0 ? y : z;
					case 22 -> Math.signum(x);
					default -> throw new IllegalArgumentException("instruction");
				};
				w[j] = max(-1e6, min(1.e6, v));
			}
			for (int j = 0; j < layer.out.length; j++) {
				a[j] = w[layer.out[j]];
			}
		}

		public int color(Group g) {
			double m = sat(a[4]);
			int alpha = min(255, max(0, (int) (sat(a[3]) * 255 + 0.5)));
			int r = min(255, max(0, (int) (g.cr0 + g.crd * m + 0.5)));
			int gr = min(255, max(0, (int) (g.cg0 + g.cgd * m + 0.5)));
			int b = min(255, max(0, (int) (g.cb0 + g.cbd * m + 0.5)));
			return (alpha << 24) | (r << 16) | (gr << 8) | b;
		}
	}

	private SaFxProgram() {
	}
}