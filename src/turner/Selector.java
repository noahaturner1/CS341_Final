package turner;

import java.util.List;

/**
 * MODEL. Tracks which GameObject is currently selected and cycles the selection.
 * Its single responsibility is selection state: it does not move, draw, or read keys.
 * The first object in the list is selected by default.
 */
public class Selector {

	private final List<GameObject> objects; // read-only live view supplied by GameWorld
	private int selectedIndex = -1;

	public Selector(List<GameObject> objects) {
		this.objects = objects;
		syncSelection();
	}

	/** Selects the first object if nothing is selected yet (call after objects are added). */
	public final void syncSelection() {
		if (selectedIndex < 0 && !objects.isEmpty()) {
			selectedIndex = 0;
			objects.get(0).setSelected(true);
		}
	}

	/** TAB behavior: the current object loses its highlight, the next one gains it. */
	public void selectNext() {
		if (objects.isEmpty()) {
			return;
		}
		objects.get(selectedIndex).setSelected(false); // returns to its original behavior
		selectedIndex = (selectedIndex + 1) % objects.size();
		objects.get(selectedIndex).setSelected(true);
	}

	/** Returns the selected object, or null if the world is empty. */
	public GameObject getSelected() {
		return selectedIndex < 0 ? null : objects.get(selectedIndex);
	}

	/** Steers the selected object (movement restrictions are enforced by its strategy). */
	public void steerSelected(int direction) {
		GameObject selected = getSelected();
		if (selected != null) {
			selected.setDirection(direction);
		}
	}

	/** Stops the selected object when the user lets go of a key. */
	public void releaseSelected() {
		steerSelected(Direction.NONE);
	}
}
