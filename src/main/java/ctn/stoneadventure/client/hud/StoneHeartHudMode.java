package ctn.stoneadventure.client.hud;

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
