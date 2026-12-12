package turner;

/** Has no behavior of its own: it only moves while selected and steered by the user. */
public class Type_D_GameObject extends GameObject {

	public Type_D_GameObject(int x, int y) {
		super(x, y, 3, "Type_D", new StationaryMovement(), new UserControlledMovement(Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT),
				Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT);
	}
}
