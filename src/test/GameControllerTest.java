package test;

import turner.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.event.KeyEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Drives the controller with synthetic key events and ticks (no real window needed). */
class GameControllerTest {

	private GameWorld world;
	private Canvas canvas;
	private GameController controller;
	private GameObject a, b;

	@BeforeAll
	static void images() {
		TestSupport.installImages();
	}

	@BeforeEach
	void setUp() {
		world = new GameWorld();
		a = new Type_A_GameObject(500, 300);
		b = new Type_B_GameObject(100, 200);
		world.addGameObject(a);
		world.addGameObject(b);
		canvas = new Canvas(world);
		canvas.setSize(800, 800);
		controller = new GameController(world, canvas);
	}

	private KeyEvent key(int id, int code) {
		return new KeyEvent(canvas, id, 0L, 0, code, KeyEvent.CHAR_UNDEFINED);
	}

	private void press(int code) {
		controller.keyPressed(key(KeyEvent.KEY_PRESSED, code));
	}

	private void release(int code) {
		controller.keyReleased(key(KeyEvent.KEY_RELEASED, code));
	}

	@Test
	void canvasCanReceiveTabKeyEvents() {
		assertTrue(canvas.isFocusable());
		assertFalse(canvas.getFocusTraversalKeysEnabled());
	}

	@Test
	void tabSwitchesSelectionWhenReleased() {
		press(KeyEvent.VK_TAB);
		assertTrue(a.isSelected(), "pressing alone must not switch (avoids auto-repeat skipping objects)");
		release(KeyEvent.VK_TAB);
		assertTrue(b.isSelected());
		assertFalse(a.isSelected());
	}

	@Test
	void arrowKeyMovesTheSelectedObjectOnTheNextTick() {
		press(KeyEvent.VK_UP);
		controller.actionPerformed(null);
		assertEquals(300 - a.getSpeed(), a.getY());
	}

	@Test
	void eachArrowKeyMapsToTheMatchingDirection() {
		world.selectNext(); // B can move in all four directions
		int x = b.getX();
		int y = b.getY();

		press(KeyEvent.VK_RIGHT);
		assertEquals(Direction.RIGHT, b.getDirection());
		release(KeyEvent.VK_RIGHT);
		press(KeyEvent.VK_LEFT);
		assertEquals(Direction.LEFT, b.getDirection());
		release(KeyEvent.VK_LEFT);
		press(KeyEvent.VK_UP);
		assertEquals(Direction.UP, b.getDirection());
		release(KeyEvent.VK_UP);
		press(KeyEvent.VK_DOWN);
		assertEquals(Direction.DOWN, b.getDirection());
		assertEquals(x, b.getX());
		assertEquals(y, b.getY());
	}

	@Test
	void releasingAnArrowKeyStopsTheObject() {
		press(KeyEvent.VK_UP);
		controller.actionPerformed(null);
		int y = a.getY();
		release(KeyEvent.VK_UP);
		controller.actionPerformed(null);
		assertEquals(Direction.NONE, a.getDirection());
		assertEquals(y, a.getY());
	}

	@Test
	void unrelatedKeysAreIgnored() {
		press(KeyEvent.VK_A);
		release(KeyEvent.VK_A);
		controller.keyTyped(new KeyEvent(canvas, KeyEvent.KEY_TYPED, 0L, 0, KeyEvent.VK_UNDEFINED, 'x'));
		assertTrue(a.isSelected());
		assertEquals(Direction.NONE, a.getDirection());
	}

	@Test
	void restrictedAxisIsStillEnforcedThroughTheController() {
		press(KeyEvent.VK_LEFT); // A is vertical-only
		controller.actionPerformed(null);
		assertEquals(500, a.getX());
		assertEquals(300, a.getY());
	}

	@Test
	void deselectedObjectResumesAutonomousMovementAfterTab() {
		release(KeyEvent.VK_TAB); // select B, A goes back to bouncing
		int y = a.getY();
		controller.actionPerformed(null);
		assertEquals(y + a.getSpeed(), a.getY());
	}

	@Test
	void tickAdvancesAutonomousObjects() {
		int bx = b.getX();
		controller.actionPerformed(null);
		assertEquals(bx + b.getSpeed(), b.getX());
	}
}
