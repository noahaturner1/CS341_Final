package test;

import turner.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Dimension;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class UserControlledMovementTest {

	private static final Dimension BOUNDS = new Dimension(800, 800);

	@BeforeAll
	static void images() {
		TestSupport.installImages();
	}

	private GameObject object(int x, int y) {
		return TestSupport.newObject(x, y, 3, new StationaryMovement(), new StationaryMovement());
	}

	@Test
	void movesInEachAllowedDirection() {
		UserControlledMovement m = new UserControlledMovement(Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT);
		GameObject o = object(100, 100);

		o.setDirection(Direction.UP);
		m.move(o, BOUNDS);
		assertEquals(97, o.getY());

		o.setDirection(Direction.DOWN);
		m.move(o, BOUNDS);
		assertEquals(100, o.getY());

		o.setDirection(Direction.LEFT);
		m.move(o, BOUNDS);
		assertEquals(97, o.getX());

		o.setDirection(Direction.RIGHT);
		m.move(o, BOUNDS);
		assertEquals(100, o.getX());
	}

	@Test
	void doesNotMoveWithoutInput() {
		UserControlledMovement m = new UserControlledMovement(Direction.UP, Direction.DOWN);
		GameObject o = object(100, 100);
		m.move(o, BOUNDS);
		assertEquals(100, o.getX());
		assertEquals(100, o.getY());
	}

	@Test
	void ignoresDisallowedDirectionsAndClearsHeading() {
		UserControlledMovement verticalOnly = new UserControlledMovement(Direction.UP, Direction.DOWN);
		GameObject o = object(100, 100);

		o.setDirection(Direction.LEFT);
		verticalOnly.move(o, BOUNDS);
		assertEquals(100, o.getX());
		assertEquals(100, o.getY());
		assertEquals(Direction.NONE, o.getDirection());

		o.setDirection(Direction.RIGHT);
		verticalOnly.move(o, BOUNDS);
		assertEquals(100, o.getX());
	}

	@Test
	void horizontalOnlyRejectsVerticalInput() {
		UserControlledMovement horizontalOnly = new UserControlledMovement(Direction.LEFT, Direction.RIGHT);
		GameObject o = object(100, 100);
		o.setDirection(Direction.UP);
		horizontalOnly.move(o, BOUNDS);
		assertEquals(100, o.getY());
		o.setDirection(Direction.DOWN);
		horizontalOnly.move(o, BOUNDS);
		assertEquals(100, o.getY());
	}

	@Test
	void isClampedToAllFourEdges() {
		UserControlledMovement m = new UserControlledMovement(Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT);
		GameObject o = object(0, 0);

		o.setDirection(Direction.UP);
		m.move(o, BOUNDS);
		assertEquals(0, o.getY());

		o.setDirection(Direction.LEFT);
		m.move(o, BOUNDS);
		assertEquals(0, o.getX());

		o.setX(BOUNDS.width - o.getWidth());
		o.setDirection(Direction.RIGHT);
		m.move(o, BOUNDS);
		assertEquals(BOUNDS.width - o.getWidth(), o.getX());

		o.setY(BOUNDS.height - o.getHeight());
		o.setDirection(Direction.DOWN);
		m.move(o, BOUNDS);
		assertEquals(BOUNDS.height - o.getHeight(), o.getY());
	}
}
