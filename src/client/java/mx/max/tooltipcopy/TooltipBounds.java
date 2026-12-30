package mx.max.tooltipcopy;

public record TooltipBounds(int x, int y, int width, int height, long time) {
	private static TooltipBounds last;

	public static void record(int x, int y, int width, int height) {
		last = new TooltipBounds(x, y, width, height, System.nanoTime());
	}

	/** Devuelve el ultimo tooltip solo si se dibujo hace menos de medio segundo. */
	public static TooltipBounds recent() {
		return last != null && System.nanoTime() - last.time < 500_000_000L ? last : null;
	}
}