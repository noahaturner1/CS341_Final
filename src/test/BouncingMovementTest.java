package test;

import turner.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Dimension;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class BouncingMovementTest {

	private static final Dimension BOUNDS = new Dimension(800, 800);

	@BeforeAll
	static void images() {
		TestSupport.installImages();
	}

	private GameObject object(int x, int y, MovementStrategy strategy) {
		return TestSupport.newObject(x, y, 3, strategy, new StationaryMovement());
	}

	@Test
	void verticalBounceMovesDownFirstAndKeepsX() {
		GameObject o = object(100, 100, null);
		new BouncingMovement(0, 1).move(o, BOUNDS);
		assertEquals(100, o.getX());
		assertEquals(103, o.getY());
		assertEquals(Direction.DOWN, o.getDirection());
	}

	@Test
	void horizontalBounceMovesRightFirstAndKeepsY() {
		GameObject o = object(100, 100, null);
		new BouncingMovement(1, 0).move(o, BOUNDS);
		assertEquals(103, o.getX());
		assertEquals(100, o.getY());
		assertEquals(Direction.RIGHT, o.getDirection());
	}

	@Test
	void diagonalBounceMovesOnBothAxes() {
		GameObject o = object(100, 100, null);
		new BouncingMovement(1, 1).move(o, BOUNDS);
		assertEquals(103, o.getX());
		assertEquals(103, o.getY());
	}

	@Test
	void bouncesOffBottomEdgeAndReverses() {
		BouncingMovement m = new BouncingMovement(0, 1);
		GameObject o = object(100, 0, null);
		int maxY = BOUNDS.height - o.getHeight();
		o.setY(maxY - 1);
		m.move(o, BOUNDS);
		assertEquals(maxY, o.getY(), "clamped to the bottom edge");
		m.move(o, BOUNDS);
		assertEquals(maxY - 3, o.getY(), "now moving up");
		assertEquals(Direction.UP, o.getDirection());
	}

	@Test
	void bouncesOffTopEdgeAndReverses() {
		BouncingMovement m = new BouncingMovement(0, -1);
		GameObject o = object(100, 1, null);
		m.move(o, BOUNDS);
		assertEquals(0, o.getY(), "clamped to the top edge");
		assertEquals(Direction.DOWN, o.getDirection());
		m.move(o, BOUNDS);
		assertEquals(3, o.getY());
	}

	@Test
	void bouncesOffLeftAndRightEdges() {
		BouncingMovement m = new BouncingMovement(-1, 0);
		GameObject o = object(1, 100, null);
		m.move(o, BOUNDS);
		assertEquals(0, o.getX());
		assertEquals(Direction.RIGHT, o.getDirection());

		int maxX = BOUNDS.width - o.getWidth();
		o.setX(maxX - 1);
		m.move(o, BOUNDS);
		assertEquals(maxX, o.getX());
		assertEquals(Direction.LEFT, o.getDirection());
	}

	@Test
	void staysInsideBoundsOverManyTicks() {
		GameObject o = object(10, 10, null);
		BouncingMovement m = new BouncingMovement(1, 1);
		for (int i = 0; i < 5000; i++) {
			m.move(o, BOUNDS);
			assertTrue(o.getX() >= 0 && o.getX() <= BOUNDS.width - o.getWidth());
			assertTrue(o.getY() >= 0 && o.getY() <= BOUNDS.height - o.getHeight());
		}
	}

	@Test
	void doesNothingBeforeTheWindowHasASize() {
		GameObject o = object(100, 100, null);
		new BouncingMovement(1, 1).move(o, new Dimension(0, 0));
		assertEquals(100, o.getX());
		assertEquals(100, o.getY());
	}

	@Test
	void nonUnitStepsAreNormalizedToUnitSteps() {
		GameObject o = object(100, 100, null);
		new BouncingMovement(0, 50).move(o, BOUNDS);
		assertEquals(103, o.getY(), "speed comes from the object, not from the argument");
	}
}
