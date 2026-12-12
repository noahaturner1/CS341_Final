package turner;

import java.awt.Dimension;

/**
 * Concrete strategy: moves on its own and bounces off the edges.
 * (dx, dy) = (0, 1) bounces vertically, (1, 0) horizontally, (1, 1) diagonally.
 */
public class BouncingMovement implements MovementStrategy {

	private int dx;
	private int dy;

	public BouncingMovement(int dx, int dy) {
		this.dx = Integer.signum(dx);
		this.dy = Integer.signum(dy);
	}

	@Override
	public void move(GameObject object, Dimension bounds) {
		if (bounds.width <= 0 || bounds.height <= 0) {
			return; // window not laid out yet
		}
		int maxX = Math.max(0, bounds.width - object.getWidth());
		int maxY = Math.max(0, bounds.height - object.getHeight());

		int newX = object.getX() + dx * object.getSpeed();
		int newY = object.getY() + dy * object.getSpeed();

		if (newX <= 0) {
			newX = 0;
			dx = Math.abs(dx);
		} else if (newX >= maxX) {
			newX = maxX;
			dx = -Math.abs(dx);
		}
		if (newY <= 0) {
			newY = 0;
			dy = Math.abs(dy);
		} else if (newY >= maxY) {
			newY = maxY;
			dy = -Math.abs(dy);
		}

		object.setX(newX);
		object.setY(newY);
		object.setDirection(Direction.from(dx, dy));
	}
}
