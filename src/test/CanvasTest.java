package test;

import turner.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Renders the view off-screen and inspects pixels to confirm the highlight rule. */
class CanvasTest {

	@BeforeAll
	static void images() {
		TestSupport.installImages();
	}

	private BufferedImage render(GameWorld world) {
		Canvas canvas = new Canvas(world);
		canvas.setSize(800, 800);
		BufferedImage image = new BufferedImage(800, 800, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		canvas.paint(g);
		g.dispose();
		return image;
	}

	private Color pixel(BufferedImage image, int x, int y) {
		return new Color(image.getRGB(x, y), true);
	}

	@Test
	void selectedObjectHasARedBoxAroundItsPeriphery() {
		GameWorld world = new GameWorld();
		GameObject a = new Type_A_GameObject(200, 200);
		world.addGameObject(a);
		BufferedImage image = render(world);

		// top-left corner of the highlight rectangle (padding is 4px)
		assertEquals(Color.RED, pixel(image, a.getX() - 4, a.getY() - 4));
		// bottom-right corner
		assertEquals(Color.RED, pixel(image, a.getX() + a.getWidth() + 4, a.getY() + a.getHeight() + 4));
	}

	@Test
	void unselectedObjectHasNoHighlight() {
		GameWorld world = new GameWorld();
		world.addGameObject(new Type_A_GameObject(200, 200));
		GameObject b = new Type_B_GameObject(400, 400);
		world.addGameObject(b);
		BufferedImage image = render(world);

		assertNotEquals(Color.RED, pixel(image, b.getX() - 4, b.getY() - 4));
	}

	@Test
	void highlightMovesToTheNewlySelectedObject() {
		GameWorld world = new GameWorld();
		GameObject a = new Type_A_GameObject(200, 200);
		GameObject b = new Type_B_GameObject(400, 400);
		world.addGameObject(a);
		world.addGameObject(b);
		world.selectNext();
		BufferedImage image = render(world);

		assertNotEquals(Color.RED, pixel(image, a.getX() - 4, a.getY() - 4));
		assertEquals(Color.RED, pixel(image, b.getX() - 4, b.getY() - 4));
	}

	@Test
	void paintingDoesNotChangeTheModel() {
		GameWorld world = new GameWorld();
		GameObject a = new Type_A_GameObject(200, 200);
		world.addGameObject(a);
		render(world);
		render(world);
		assertEquals(200, a.getX());
		assertEquals(200, a.getY());
		assertEquals(true, a.isSelected());
	}

	@Test
	void emptyWorldPaintsWithoutError() {
		render(new GameWorld());
	}
}
