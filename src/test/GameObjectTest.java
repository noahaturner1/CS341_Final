package test;

import turner.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Dimension;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class GameObjectTest {

	private static final Dimension BOUNDS = new Dimension(800, 800);

	@BeforeAll
	static void images() {
		TestSupport.installImages();
	}

	@Test
	void storesPositionSpeedAndStartsIdleAndUnselected() {
		GameObject o = TestSupport.newObject(7, 9, 4, new StationaryMovement(), new StationaryMovement());
		assertEquals(7, o.getX());
		assertEquals(9, o.getY());
		assertEquals(4, o.getSpeed());
		assertEquals(Direction.NONE, o.getDirection());
		assertFalse(o.isSelected());
	}

	@Test
	void settersUpdateState() {
		GameObject o = TestSupport.newObject(0, 0, 1, new StationaryMovement(), new StationaryMovement());
		o.setX(11);
		o.setY(22);
		o.setDirection(Direction.LEFT);
		assertEquals(11, o.getX());
		assertEquals(22, o.getY());
		assertEquals(Direction.LEFT, o.getDirection());
	}

	@Test
	void unselectedObjectUsesItsAutonomousStrategy() {
		TestSupport.RecordingStrategy auto = new TestSupport.RecordingStrategy();
		TestSupport.RecordingStrategy controlled = new TestSupport.RecordingStrategy();
		GameObject o = TestSupport.newObject(0, 0, 1, auto, controlled);
		o.move(BOUNDS);
		assertEquals(1, auto.calls);
		assertEquals(0, controlled.calls);
	}

	@Test
	void selectedObjectUsesTheUserControlledStrategy() {
		TestSupport.RecordingStrategy auto = new TestSupport.RecordingStrategy();
		TestSupport.RecordingStrategy controlled = new TestSupport.RecordingStrategy();
		GameObject o = TestSupport.newObject(0, 0, 1, auto, controlled);
		o.setSelected(true);
		o.move(BOUNDS);
		assertEquals(0, auto.calls);
		assertEquals(1, controlled.calls);
	}

	@Test
	void deselectingReturnsToAutonomousBehavior() {
		TestSupport.RecordingStrategy auto = new TestSupport.RecordingStrategy();
		TestSupport.RecordingStrategy controlled = new TestSupport.RecordingStrategy();
		GameObject o = TestSupport.newObject(0, 0, 1, auto, controlled);
		o.setSelected(true);
		o.setSelected(false);
		o.move(BOUNDS);
		assertEquals(1, auto.calls);
		assertEquals(0, controlled.calls);
	}

	@Test
	void changingSelectionClearsAnyStaleDirection() {
		GameObject o = TestSupport.newObject(0, 0, 1, new StationaryMovement(), new StationaryMovement());
		o.setDirection(Direction.UP);
		o.setSelected(true);
		assertEquals(Direction.NONE, o.getDirection());
		o.setDirection(Direction.DOWN);
		o.setSelected(false);
		assertEquals(Direction.NONE, o.getDirection());
	}

	@Test
	void setImageFollowsTheDirectionWhenAnImageExists() {
		GameObject o = TestSupport.newObject(0, 0, 1, new StationaryMovement(), new StationaryMovement());
		o.setDirection(Direction.UP);
		o.setImage();
		javax.swing.Icon up = o.getCurrentImage();
		o.setDirection(Direction.DOWN);
		o.setImage();
		assertNotSame(up, o.getCurrentImage());
	}

	@Test
	void setImageKeepsLastFacingWhenIdle() {
		GameObject o = TestSupport.newObject(0, 0, 1, new StationaryMovement(), new StationaryMovement());
		o.setDirection(Direction.LEFT);
		o.setImage();
		javax.swing.Icon left = o.getCurrentImage();
		o.setDirection(Direction.NONE);
		o.setImage();
		assertSame(left, o.getCurrentImage());
	}

	@Test
	void typeAOnlyHasUpAndDownImages() {
		GameObject a = new Type_A_GameObject(0, 0);
		a.setDirection(Direction.DOWN);
		a.setImage();
		javax.swing.Icon down = a.getCurrentImage();
		a.setDirection(Direction.LEFT);
		a.setImage();
		assertSame(down, a.getCurrentImage(), "A has no left image so it must keep facing down");
	}

	@Test
	void typeCOnlyHasLeftAndRightImages() {
		GameObject c = new Type_C_GameObject(0, 0);
		c.setDirection(Direction.LEFT);
		c.setImage();
		javax.swing.Icon left = c.getCurrentImage();
		c.setDirection(Direction.UP);
		c.setImage();
		assertSame(left, c.getCurrentImage(), "C has no up image so it must keep facing left");
	}

	@Test
	void sizeComesFromTheCurrentImage() {
		GameObject o = TestSupport.newObject(0, 0, 1, new StationaryMovement(), new StationaryMovement());
		assertNotNull(o.getCurrentImage());
		assertEquals(o.getCurrentImage().getIconWidth(), o.getWidth());
		assertEquals(o.getCurrentImage().getIconHeight(), o.getHeight());
		assertTrue(o.getWidth() > 0 && o.getHeight() > 0);
	}

	@Test
	void missingImageFailsLoudlyInsteadOfCreatingAnInvisibleObject() {
		TestSupport.installImages();
		IllegalStateException e = assertThrows(IllegalStateException.class,
				() -> new GameObject(0, 0, 1, "Type_DoesNotExist",
						new StationaryMovement(), new StationaryMovement(), Direction.UP) {
				});
		assertTrue(e.getMessage().contains("Type_DoesNotExist_Up.png"));
	}
}
