package turner;

import java.awt.Dimension;
import java.util.HashSet;
import java.util.Set;

/**
 * Concrete strategy: moves only when the user steers the object, and only in the
 * directions this strategy was constructed with (the object's "original" axes).
 */
public class UserControlledMovement implements MovementStrategy {

	private final Set<Integer> allowedDirections = new HashSet<Integer>();

	public UserControlledMovement(int... allowed) {
		for (int direction : allowed) {
			allowedDirections.add(direction);
		}
	}

	@Override
	public void move(GameObject object, Dimension bounds) {
		int direction = object.getDirection();
		if (direction == Direction.NONE) {
			return;
		}
		if (!allowedDirections.contains(direction)) {
			object.setDirection(Direction.NONE); // restricted: ignore and keep current image
			return;
		}
		int maxX = Math.max(0, bounds.width - object.getWidth());
		int maxY = Math.max(0, bounds.height - object.getHeight());

		int newX = object.getX() + Direction.dx(direction) * object.getSpeed();
		int newY = object.getY() + Direction.dy(direction) * object.getSpeed();

		object.setX(Math.max(0, Math.min(newX, maxX)));
		object.setY(Math.max(0, Math.min(newY, maxY)));
	}
}
