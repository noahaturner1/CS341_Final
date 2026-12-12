package test;

import turner.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Dimension;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Verifies the four concrete characters behave as the handout describes. */
class TypeObjectsTest {

	private static final Dimension BOUNDS = new Dimension(800, 800);

	@BeforeAll
	static void images() {
		TestSupport.installImages();
	}

	private static void tick(GameObject o, int times) {
		for (int i = 0; i < times; i++) {
			o.move(BOUNDS);
			o.setImage();
		}
	}

	// ---- autonomous behavior (unselected) ----

	@Test
	void typeAMovesOnlyUpAndDownOnItsOwn() {
		GameObject a = new Type_A_GameObject(300, 300);
		tick(a, 50);
		assertEquals(300, a.getX());
		assertNotEquals(300, a.getY());
	}

	@Test
	void typeCMovesOnlyLeftAndRightOnItsOwn() {
		GameObject c = new Type_C_GameObject(300, 300);
		tick(c, 50);
		assertEquals(300, c.getY());
		assertNotEquals(300, c.getX());
	}

	@Test
	void typeBMovesOnBothAxesOnItsOwn() {
		GameObject b = new Type_B_GameObject(300, 300);
		tick(b, 50);
		assertNotEquals(300, b.getX());
		assertNotEquals(300, b.getY());
	}

	@Test
	void typeDStaysPutWhenNotSelected() {
		GameObject d = new Type_D_GameObject(300, 300);
		tick(d, 50);
		assertEquals(300, d.getX());
		assertEquals(300, d.getY());
	}

	@Test
	void autonomousObjectsNeverLeaveTheCanvas() {
		GameObject[] objects = { new Type_A_GameObject(5, 5), new Type_B_GameObject(5, 5), new Type_C_GameObject(5, 5) };
		for (GameObject o : objects) {
			for (int i = 0; i < 3000; i++) {
				tick(o, 1);
				assertTrue(o.getX() >= 0 && o.getX() <= BOUNDS.width - o.getWidth());
				assertTrue(o.getY() >= 0 && o.getY() <= BOUNDS.height - o.getHeight());
			}
		}
	}

	// ---- user-controlled behavior (selected) ----

	private static final int[] ALL_DIRECTIONS = { Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT };

	@Test
	void selectedTypeAIgnoresHorizontalInput() {
		for (int direction : new int[] { Direction.LEFT, Direction.RIGHT }) {
			GameObject a = new Type_A_GameObject(300, 300);
			a.setSelected(true);
			a.setDirection(direction);
			tick(a, 10);
			assertEquals(300, a.getX(), "direction " + direction);
			assertEquals(300, a.getY(), "direction " + direction);
		}
	}

	@Test
	void selectedTypeAMovesVertically() {
		for (int direction : new int[] { Direction.UP, Direction.DOWN }) {
			GameObject a = new Type_A_GameObject(300, 300);
			a.setSelected(true);
			a.setDirection(direction);
			tick(a, 1);
			assertEquals(300 + Direction.dy(direction) * a.getSpeed(), a.getY(), "direction " + direction);
			assertEquals(300, a.getX(), "direction " + direction);
		}
	}

	@Test
	void selectedTypeCIgnoresVerticalInput() {
		for (int direction : new int[] { Direction.UP, Direction.DOWN }) {
			GameObject c = new Type_C_GameObject(300, 300);
			c.setSelected(true);
			c.setDirection(direction);
			tick(c, 10);
			assertEquals(300, c.getX(), "direction " + direction);
			assertEquals(300, c.getY(), "direction " + direction);
		}
	}

	@Test
	void selectedTypeCMovesHorizontally() {
		for (int direction : new int[] { Direction.LEFT, Direction.RIGHT }) {
			GameObject c = new Type_C_GameObject(300, 300);
			c.setSelected(true);
			c.setDirection(direction);
			tick(c, 1);
			assertEquals(300 + Direction.dx(direction) * c.getSpeed(), c.getX(), "direction " + direction);
			assertEquals(300, c.getY(), "direction " + direction);
		}
	}

	@Test
	void selectedTypeBAndDMoveInAllFourDirections() {
		for (int direction : ALL_DIRECTIONS) {
			GameObject[] objects = { new Type_B_GameObject(300, 300), new Type_D_GameObject(300, 300) };
			for (GameObject o : objects) {
				o.setSelected(true);
				o.setDirection(direction);
				tick(o, 1);
				assertEquals(300 + Direction.dx(direction) * o.getSpeed(), o.getX(), "direction " + direction);
				assertEquals(300 + Direction.dy(direction) * o.getSpeed(), o.getY(), "direction " + direction);
			}
		}
	}

	@Test
	void selectedObjectsStopWhenInputIsReleased() {
		GameObject b = new Type_B_GameObject(300, 300);
		b.setSelected(true);
		b.setDirection(Direction.NONE);
		tick(b, 20);
		assertEquals(300, b.getX());
		assertEquals(300, b.getY());
	}
}