package test;

import turner.*;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Test helper. The game objects load "images/Type_X_Dir.png" from the working directory.
 * So tests can run anywhere (CI, a student's machine), this creates tiny placeholder PNGs
 * for any image that is missing and deletes only those files when the JVM exits.
 * Real images, if present, are never touched; tests therefore never assume a sprite size.
 */
final class TestSupport {

	private static boolean installed = false;

	private TestSupport() {
	}

	static synchronized void installImages() {
		if (installed) {
			return;
		}
		installed = true;
		final List<File> created = new ArrayList<File>();
		File dir = new File("images");
		if (!dir.exists() && dir.mkdirs()) {
			created.add(dir);
		}
		String[][] sets = {
				{ "A", "Up", "Down" },
				{ "B", "Up", "Down", "Left", "Right" },
				{ "C", "Left", "Right" },
				{ "D", "Up", "Down", "Left", "Right" } };
		for (String[] set : sets) {
			for (int i = 1; i < set.length; i++) {
				File f = new File(dir, "Type_" + set[0] + "_" + set[i] + ".png");
				if (!f.exists()) {
					try {
						ImageIO.write(new BufferedImage(40, 40, BufferedImage.TYPE_INT_ARGB), "png", f);
						created.add(f);
					} catch (IOException e) {
						throw new IllegalStateException("Could not create test image " + f, e);
					}
				}
			}
		}
		Runtime.getRuntime().addShutdownHook(new Thread() {
			@Override
			public void run() {
				for (int i = created.size() - 1; i >= 0; i--) {
					created.get(i).delete();
				}
			}
		});
	}

	/** A four-direction object with injected strategies (uses the Type_B image set). */
	static GameObject newObject(int x, int y, int speed, MovementStrategy autonomous, MovementStrategy controlled) {
		installImages();
		return new GameObject(x, y, speed, "Type_B", autonomous, controlled,
				Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT) {
		};
	}

	/** Strategy test double that records how often it was asked to move. */
	static class RecordingStrategy implements MovementStrategy {
		int calls = 0;

		@Override
		public void move(GameObject object, java.awt.Dimension bounds) {
			calls++;
		}
	}
}
