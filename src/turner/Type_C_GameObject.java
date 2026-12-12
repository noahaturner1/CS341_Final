package turner;

/** Moves left and right on its own; user control is limited to left and right. */
public class Type_C_GameObject extends GameObject {

	public Type_C_GameObject(int x, int y) {
		super(x, y, 3, "Type_C", new BouncingMovement(1, 0), new UserControlledMovement(Direction.LEFT, Direction.RIGHT),
				Direction.LEFT, Direction.RIGHT);
	}
}
