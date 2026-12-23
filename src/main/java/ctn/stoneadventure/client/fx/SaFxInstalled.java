package ctn.stoneadventure.client.fx;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** 已安装特效资源的完整性校验：摘要沿用 AutoMods 导出时的 SHA-256。 */
final class SaFxInstalled {
	private SaFxInstalled() {
	}

	static void require(String key, byte[] raw) {
		if ("fxf042151d8242e170e15a".equals(key)) {
			check(key, raw, "82e5cf83ac0e1ee7de361ab216ecbfec87777bc8d3caf31e6e28bb533107519c");
			return;
		}
		throw new IllegalArgumentException("Not selected in this installation: " + key);
	}

	private static void check(String name, byte[] data, String hash) {
		try {
			String actual = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
			if (!actual.equals(hash)) {
				throw new IllegalStateException("Mismatched AutoMods file " + name);
			}
		} catch (NoSuchAlgorithmException impossible) {
			throw new AssertionError(impossible);
		}
	}
}