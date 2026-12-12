package test;

import turner.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Dimension;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Integration tests for the model: selection + movement strategies working together. */
class GameWorldTest {

	private static final Dimension BOUNDS = new Dimension(800, 800);

	private GameWorld world;
	private GameObject a, b, c, d;

	@BeforeAll
	static void images() {
		TestSupport.installImages();
	}

	@BeforeEach
	void setUp() {
		world = new GameWorld();
		a = new Type_A_GameObject(500, 300);
		b = new Type_B_GameObject(100, 200);
		c = new Type_C_GameObject(150, 350);
		d = new Type_D_GameObject(300, 500);
		world.addGameObject(a);
		world.addGameObject(b);
		world.addGameObject(c);
		world.addGameObject(d);
	}

	@Test
	void firstObjectAddedIsSelectedByDefault() {
		assertTrue(a.isSelected());
		assertFalse(b.isSelected());
		assertFalse(c.isSelected());
		assertFalse(d.isSelected());
	}

	@Test
	void objectsKeepInsertionOrder() {
		assertEquals(4, world.getGameObjects().size());
		assertSame(a, world.getGameObjects().get(0));
		assertSame(d, world.getGameObjects().get(3));
	}

	@Test
	void exposedListIsReadOnly() {
		assertThrows(UnsupportedOperationException.class, () -> world.getGameObjects().add(a));
		assertThrows(UnsupportedOperationException.class, () -> world.getGameObjects().remove(0));
	}

	@Test
	void tabMovesSelectionToTheNextObject() {
		world.selectNext();
		assertFalse(a.isSelected());
		assertTrue(b.isSelected());
	}

	@Test
	void tabCyclesAllFourAndWraps() {
		world.selectNext();
		world.selectNext();
		world.selectNext();
		assertTrue(d.isSelected());
		world.selectNext();
		assertTrue(a.isSelected());
	}

	@Test
	void selectedObjectFollowsUserInputWithinItsAllowedAxis() {
		int y = a.getY();
		world.steerSelected(Direction.UP);
		world.update(BOUNDS);
		assertEquals(y - a.getSpeed(), a.getY());
	}

	@Test
	void selectedObjectCannotLeaveItsAllowedAxis() {
		int x = a.getX();
		world.steerSelected(Direction.LEFT);
		world.update(BOUNDS);
		assertEquals(x, a.getX(), "Type A may only move up and down");
	}

	@Test
	void releasingInputStopsTheSelectedObject() {
		world.steerSelected(Direction.UP);
		world.update(BOUNDS);
		int y = a.getY();
		world.releaseSelected();
		world.update(BOUNDS);
		assertEquals(y, a.getY());
	}

	@Test
	void deselectedObjectResumesItsOriginalBehavior() {
		world.steerSelected(Direction.UP);
		world.update(BOUNDS);
		world.releaseSelected();
		int y = a.getY();
		world.selectNext(); // A is no longer selected
		world.update(BOUNDS);
		assertNotEquals(y, a.getY(), "A should be bouncing on its own again");
		assertEquals(500, a.getX());
	}

	@Test
	void unselectedObjectsKeepBehavingAutonomouslyWhileAnotherIsControlled() {
		int bx = b.getX();
		int by = b.getY();
		int cx = c.getX();
		world.steerSelected(Direction.UP); // controls A
		world.update(BOUNDS);
		assertNotEquals(bx, b.getX());
		assertNotEquals(by, b.getY());
		assertNotEquals(cx, c.getX());
		assertEquals(350, c.getY());
	}

	@Test
	void typeDOnlyMovesWhileSelected() {
		world.update(BOUNDS);
		assertEquals(300, d.getX());
		assertEquals(500, d.getY());

		world.selectNext();
		world.selectNext();
		world.selectNext(); // D selected
		world.steerSelected(Direction.RIGHT);
		world.update(BOUNDS);
		assertEquals(300 + d.getSpeed(), d.getX());

		world.releaseSelected();
		world.selectNext(); // back to A, D deselected
		int x = d.getX();
		world.update(BOUNDS);
		assertEquals(x, d.getX());
	}

	@Test
	void everyObjectStaysOnTheCanvasDuringLongRunsWithInput() {
		for (int tick = 0; tick < 3000; tick++) {
			if (tick % 100 == 0) {
				world.selectNext();
			}
			world.steerSelected(new int[] { Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT }[tick % 4]);
			world.update(BOUNDS);
			for (GameObject o : world.getGameObjects()) {
				assertTrue(o.getX() >= 0 && o.getX() <= BOUNDS.width - o.getWidth());
				assertTrue(o.getY() >= 0 && o.getY() <= BOUNDS.height - o.getHeight());
			}
		}
	}

	@Test
	void emptyWorldIsSafe() {
		GameWorld empty = new GameWorld();
		empty.update(BOUNDS);
		empty.selectNext();
		empty.steerSelected(Direction.UP);
		empty.releaseSelected();
		assertTrue(empty.getGameObjects().isEmpty());
	}
}
