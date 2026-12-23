package ctn.stoneadventure.client.hud;

/** 石心 HUD 显示模式：心形或血条。 */
public final class StoneHeartHudMode {
	private static boolean bar;

	private StoneHeartHudMode() {
	}

	public static boolean isBar() {
		return bar;
	}

	public static void toggle() {
		bar = !bar;
	}
}
