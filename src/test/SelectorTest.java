package test;

import turner.*;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedList;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SelectorTest {

	private List<GameObject> objects;
	private GameObject a, b, c, d;

	@BeforeAll
	static void images() {
		TestSupport.installImages();
	}

	@BeforeEach
	void setUp() {
		a = new Type_A_GameObject(0, 0);
		b = new Type_B_GameObject(0, 0);
		c = new Type_C_GameObject(0, 0);
		d = new Type_D_GameObject(0, 0);
		objects = new LinkedList<GameObject>();
		objects.add(a);
		objects.add(b);
		objects.add(c);
		objects.add(d);
	}

	@Test
	void firstObjectIsSelectedByDefault() {
		Selector s = new Selector(objects);
		assertSame(a, s.getSelected());
		assertTrue(a.isSelected());
		assertFalse(b.isSelected());
		assertFalse(c.isSelected());
		assertFalse(d.isSelected());
	}

	@Test
	void selectNextMovesThroughObjectsInOrder() {
		Selector s = new Selector(objects);
		s.selectNext();
		assertSame(b, s.getSelected());
		s.selectNext();
		assertSame(c, s.getSelected());
		s.selectNext();
		assertSame(d, s.getSelected());
	}

	@Test
	void selectNextWrapsAroundToTheFirstObject() {
		Selector s = new Selector(objects);
		for (int i = 0; i < objects.size(); i++) {
			s.selectNext();
		}
		assertSame(a, s.getSelected());
		assertTrue(a.isSelected());
	}

	@Test
	void exactlyOneObjectIsSelectedAtAnyTime() {
		Selector s = new Selector(objects);
		for (int step = 0; step < 10; step++) {
			int selectedCount = 0;
			for (GameObject o : objects) {
				if (o.isSelected()) {
					selectedCount++;
				}
			}
			assertEquals(1, selectedCount);
			s.selectNext();
		}
	}

	@Test
	void previouslySelectedObjectLosesItsHighlight() {
		Selector s = new Selector(objects);
		s.selectNext();
		assertFalse(a.isSelected());
		assertTrue(b.isSelected());
	}

	@Test
	void steerAndReleaseAffectOnlyTheSelectedObject() {
		Selector s = new Selector(objects);
		s.steerSelected(Direction.DOWN);
		assertEquals(Direction.DOWN, a.getDirection());
		assertEquals(Direction.NONE, b.getDirection());
		s.releaseSelected();
		assertEquals(Direction.NONE, a.getDirection());
	}

	@Test
	void switchingSelectionDoesNotLeaveTheOldObjectSteering() {
		Selector s = new Selector(objects);
		s.steerSelected(Direction.DOWN);
		s.selectNext();
		assertEquals(Direction.NONE, a.getDirection());
	}

	@Test
	void emptySelectorIsSafe() {
		Selector s = new Selector(new LinkedList<GameObject>());
		assertNull(s.getSelected());
		assertDoesNotThrow(s::selectNext);
		assertDoesNotThrow(() -> s.steerSelected(Direction.UP));
		assertDoesNotThrow(s::releaseSelected);
		assertNull(s.getSelected());
	}

	@Test
	void syncSelectionPicksFirstObjectAddedLater() {
		List<GameObject> live = new LinkedList<GameObject>();
		Selector s = new Selector(live);
		assertNull(s.getSelected());
		live.add(c);
		live.add(d);
		s.syncSelection();
		assertSame(c, s.getSelected());
		assertTrue(c.isSelected());
	}

	@Test
	void syncSelectionDoesNotStealSelectionOnceChosen() {
		Selector s = new Selector(objects);
		s.selectNext();
		s.syncSelection();
		assertSame(b, s.getSelected());
	}

	@Test
	void singleObjectStaysSelectedWhenTabbing() {
		List<GameObject> one = new LinkedList<GameObject>();
		one.add(a);
		Selector s = new Selector(one);
		s.selectNext();
		assertSame(a, s.getSelected());
		assertTrue(a.isSelected());
	}
}
