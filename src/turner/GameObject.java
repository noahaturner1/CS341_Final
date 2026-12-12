package turner;

import java.awt.Dimension;
import java.awt.MediaTracker;
import java.io.File;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.swing.Icon;
import javax.swing.ImageIcon;

/**
 * MODEL. Abstract parent of every character in the game world.
 * It owns the shared state (position, speed, facing, images, selection) and
 * delegates HOW it moves to two injected MovementStrategy objects:
 * one for its own behavior and one for when the user has selected it.
 * It knows nothing about Swing painting, keyboards, or timers.
 */
public abstract class GameObject {

	private int x;
	private int y;
	private final int speed;
	private int direction = Direction.NONE;
	private int facing;
	private boolean selected = false;

	private final Map<Integer, Icon> images = new HashMap<Integer, Icon>();
	private final MovementStrategy autonomousMovement;
	private final MovementStrategy userControlledMovement;

	/**
	 * @param imagePrefix     e.g. "Type_A" loads images/Type_A_Up.png, images/Type_A_Down.png, ...
	 * @param imageDirections the directions this object has images for; the first one is the
	 *                        initial facing (e.g. A: UP, DOWN; C: LEFT, RIGHT; B and D: all four)
	 */
	protected GameObject(int x, int y, int speed, String imagePrefix,
			MovementStrategy autonomousMovement, MovementStrategy userControlledMovement,
			int... imageDirections) {
		this.x = x;
		this.y = y;
		this.speed = speed;
		this.autonomousMovement = autonomousMovement;
		this.userControlledMovement = userControlledMovement;
		for (int imageDirection : imageDirections) {
			images.put(imageDirection,
					loadIcon(imagePrefix + "_" + Direction.label(imageDirection) + ".png"));
		}
		this.facing = imageDirections[0];
	}

	/**
	 * Loads an image from the project's images folder (working directory), falling back
	 * to the classpath (e.g. a source folder named images). Fails loudly if not found,
	 * because ImageIcon otherwise fails silently and the object is simply invisible.
	 */
	private static Icon loadIcon(String fileName) {
		ImageIcon icon = new ImageIcon("images/" + fileName);
		if (icon.getImageLoadStatus() != MediaTracker.COMPLETE) {
			URL url = GameObject.class.getResource("/images/" + fileName);
			if (url != null) {
				icon = new ImageIcon(url);
			}
		}
		if (icon.getImageLoadStatus() != MediaTracker.COMPLETE) {
			throw new IllegalStateException("Image not found: "
					+ new File("images/" + fileName).getAbsolutePath());
		}
		return icon;
	}

	/** Polymorphic call: the active strategy decides how this object moves. */
	public void move(Dimension bounds) {
		MovementStrategy active = selected ? userControlledMovement : autonomousMovement;
		active.move(this, bounds);
	}

	/** Chooses the image that matches the way the object is facing (if it has one for that way). */
	public void setImage() {
		if (images.containsKey(direction)) {
			facing = direction;
		}
	}

	// ---- selection ----

	public boolean isSelected() {
		return selected;
	}

	public void setSelected(boolean selected) {
		this.selected = selected;
		this.direction = Direction.NONE; // clear any stale input or heading on every switch
	}

	// ---- getters / setters ----

	public int getX() { return x; }
	public void setX(int x) { this.x = x; }
	public int getY() { return y; }
	public void setY(int y) { this.y = y; }
	public int getSpeed() { return speed; }
	public int getDirection() { return direction; }
	public void setDirection(int direction) { this.direction = direction; }

	public Icon getCurrentImage() { return images.get(facing); }
	public int getWidth() { return Math.max(0, getCurrentImage().getIconWidth()); }
	public int getHeight() { return Math.max(0, getCurrentImage().getIconHeight()); }
}