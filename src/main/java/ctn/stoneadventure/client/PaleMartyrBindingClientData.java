package ctn.stoneadventure.client;

/** 客户端记住本地玩家是否被苍白殉道者绑定，由 PaleMartyrBindingPayload 写入、GuiMixin 读取。 */
public final class PaleMartyrBindingClientData {
	private static boolean bound;

	private PaleMartyrBindingClientData() {
	}

	public static boolean isBound() {
		return bound;
	}

	public static void setBound(boolean value) {
		bound = value;
	}
}
