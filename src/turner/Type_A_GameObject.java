package turner;

/** Moves up and down on its own; user control is limited to up and down. */
public class Type_A_GameObject extends GameObject {

	public Type_A_GameObject(int x, int y) {
		super(x, y, 3, "Type_A", new BouncingMovement(0, 1), new UserControlledMovement(Direction.UP, Direction.DOWN),
				Direction.UP, Direction.DOWN);
	}
}
