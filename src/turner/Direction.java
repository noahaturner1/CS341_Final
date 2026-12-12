package turner;

/**
 * Shared direction constants plus small stateless helpers.
 * (Static members are allowed here: constants and pure utility functions only.)
 */
public final class Direction {

	public static final int NONE = 0;
	public static final int UP = 1;
	public static final int LEFT = 2;
	public static final int DOWN = 3;
	public static final int RIGHT = 4;

	private Direction() {
	}

	/** Horizontal unit step for a direction (-1, 0, or 1). */
	public static int dx(int direction) {
		if (direction == LEFT) return -1;
		if (direction == RIGHT) return 1;
		return 0;
	}

	/** Vertical unit step for a direction (-1, 0, or 1). Screen y grows downward. */
	public static int dy(int direction) {
		if (direction == UP) return -1;
		if (direction == DOWN) return 1;
		return 0;
	}

	/** Name used in image file names: "Up", "Down", "Left", "Right". */
	public static String label(int direction) {
		switch (direction) {
			case UP: return "Up";
			case DOWN: return "Down";
			case LEFT: return "Left";
			case RIGHT: return "Right";
			default: return "None";
		}
	}

	/** Converts a (dx, dy) step into the direction the object is facing. */
	public static int from(int dx, int dy) {
		if (dx < 0) return LEFT;
		if (dx > 0) return RIGHT;
		if (dy < 0) return UP;
		if (dy > 0) return DOWN;
		return NONE;
	}
}
