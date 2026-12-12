package turner;

import java.awt.Dimension;

/**
 * STRATEGY PATTERN - the abstraction every movement behavior implements.
 * GameObject depends only on this interface, never on a concrete behavior.
 */
public interface MovementStrategy {

	/**
	 * Advances the object by one game tick.
	 *
	 * @param object the object to move
	 * @param bounds the size of the area the object must stay inside
	 */
	void move(GameObject object, Dimension bounds);
}
