package turner;

import java.awt.Color;
import java.awt.Graphics;
import javax.swing.Icon;
import javax.swing.JComponent;

/**
 * VIEW. Draws the GameWorld. It only reads the model; it never changes it,
 * and it owns no timer, window, or key handling.
 */
public class Canvas extends JComponent {

	private static final long serialVersionUID = 1L;
	private static final int HIGHLIGHT_PADDING = 4;

	private final GameWorld world;

	public Canvas(GameWorld world) {
		this.world = world;
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		for (GameObject object : world.getGameObjects()) {
			Icon icon = object.getCurrentImage();
			icon.paintIcon(this, g, object.getX(), object.getY());
			if (object.isSelected()) {
				g.setColor(Color.RED);
				g.drawRect(object.getX() - HIGHLIGHT_PADDING, object.getY() - HIGHLIGHT_PADDING,
						icon.getIconWidth() + 2 * HIGHLIGHT_PADDING,
						icon.getIconHeight() + 2 * HIGHLIGHT_PADDING);
			}
		}
	}
}
