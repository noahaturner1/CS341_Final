package test;

import turner.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Dimension;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class StationaryMovementTest {

	@BeforeAll
	static void images() {
		TestSupport.installImages();
	}

	@Test
	void neverChangesPositionAndClearsDirection() {
		GameObject o = TestSupport.newObject(120, 240, 3, new StationaryMovement(), new StationaryMovement());
		o.setDirection(Direction.UP);
		new StationaryMovement().move(o, new Dimension(800, 800));
		assertEquals(120, o.getX());
		assertEquals(240, o.getY());
		assertEquals(Direction.NONE, o.getDirection());
	}
}
