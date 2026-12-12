package turner;

import java.awt.Dimension;

/** Concrete strategy (Null Object style): the object stays where it is. */
public class StationaryMovement implements MovementStrategy {

	@Override
	public void move(GameObject object, Dimension bounds) {
		object.setDirection(Direction.NONE);
	}
}
