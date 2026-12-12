package test;

import turner.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DirectionTest {

	@Test
	void constantsAreDistinct() {
		int[] all = { Direction.NONE, Direction.UP, Direction.LEFT, Direction.DOWN, Direction.RIGHT };
		for (int i = 0; i < all.length; i++) {
			for (int j = i + 1; j < all.length; j++) {
				org.junit.jupiter.api.Assertions.assertNotEquals(all[i], all[j]);
			}
		}
	}

	@Test
	void dxIsHorizontalOnly() {
		assertEquals(-1, Direction.dx(Direction.LEFT));
		assertEquals(1, Direction.dx(Direction.RIGHT));
		assertEquals(0, Direction.dx(Direction.UP));
		assertEquals(0, Direction.dx(Direction.DOWN));
		assertEquals(0, Direction.dx(Direction.NONE));
	}

	@Test
	void dyIsVerticalOnlyAndScreenYGrowsDownward() {
		assertEquals(-1, Direction.dy(Direction.UP));
		assertEquals(1, Direction.dy(Direction.DOWN));
		assertEquals(0, Direction.dy(Direction.LEFT));
		assertEquals(0, Direction.dy(Direction.RIGHT));
		assertEquals(0, Direction.dy(Direction.NONE));
	}

	@Test
	void fromConvertsStepsToDirections() {
		assertEquals(Direction.LEFT, Direction.from(-1, 0));
		assertEquals(Direction.RIGHT, Direction.from(1, 0));
		assertEquals(Direction.UP, Direction.from(0, -1));
		assertEquals(Direction.DOWN, Direction.from(0, 1));
		assertEquals(Direction.NONE, Direction.from(0, 0));
	}

	@Test
	void fromPrefersHorizontalWhenDiagonal() {
		assertEquals(Direction.RIGHT, Direction.from(1, 1));
		assertEquals(Direction.LEFT, Direction.from(-1, -1));
	}

	@Test
	void labelsMatchImageFileNames() {
		assertEquals("Up", Direction.label(Direction.UP));
		assertEquals("Down", Direction.label(Direction.DOWN));
		assertEquals("Left", Direction.label(Direction.LEFT));
		assertEquals("Right", Direction.label(Direction.RIGHT));
	}
}
