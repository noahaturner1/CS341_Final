package turner;

import java.awt.Dimension;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * MODEL (facade). Owns every GameObject and the Selector, and exposes simple
 * behavior-driven methods so the controller and view never touch the internals.
 */
public class GameWorld {

	private final List<GameObject> gameObjects = new LinkedList<GameObject>();
	private final Selector selector = new Selector(Collections.unmodifiableList(gameObjects));

	public void addGameObject(GameObject object) {
		gameObjects.add(object);
		selector.syncSelection();
	}

	/** One game tick: every object moves (polymorphically) and updates its image. */
	public void update(Dimension bounds) {
		for (GameObject object : gameObjects) {
			object.move(bounds);
			object.setImage();
		}
	}

	public List<GameObject> getGameObjects() {
		return Collections.unmodifiableList(gameObjects);
	}

	public void selectNext() {
		selector.selectNext();
	}

	public void steerSelected(int direction) {
		selector.steerSelected(direction);
	}

	public void releaseSelected() {
		selector.releaseSelected();
	}
}
