package turner;

/** Moves in all four directions on its own (diagonal bounce); user may steer all four. */
public class Type_B_GameObject extends GameObject {

	public Type_B_GameObject(int x, int y) {
		super(x, y, 3, "Type_B", new BouncingMovement(1, 1), new UserControlledMovement(Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT),
				Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT);
	}
}
