package ctn.stoneadventure.client;

/** 检测 Iris/Oculus 是否正在使用光影包，用于选择兼容的渲染路径。 */
public final class SaShaderCompat {
	private static boolean cached;
	private static long lastCheck;

	private SaShaderCompat() {
	}

	public static boolean isShaderPackActive() {
		long now = System.currentTimeMillis();
		if (now - lastCheck < 1000L) {
			return cached;
		}
		lastCheck = now;
		boolean active = false;
		try {
			Class<?> apiClass = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
			Object api = apiClass.getMethod("getInstance").invoke(null);
			Object result = apiClass.getMethod("isShaderPackInUse").invoke(api);
			active = result instanceof Boolean value && value;
		} catch (Throwable ignored) {
			active = false;
		}
		cached = active;
		return active;
	}
}
