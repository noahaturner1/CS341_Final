package turner;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.HashMap;
import java.util.Map;
import javax.swing.Timer;

/**
 * CONTROLLER. Turns time (the game-loop timer) and keyboard input into calls on
 * the model, then asks the view to repaint. It holds no game rules of its own.
 */
public class GameController implements ActionListener, KeyListener {

	private static final int TICK_MILLIS = 25;
	/** Shared system constant: keyboard controls. */
	private static final Map<Integer, Integer> KEY_TO_DIRECTION = new HashMap<Integer, Integer>();
	static {
		KEY_TO_DIRECTION.put(KeyEvent.VK_UP, Direction.UP);
		KEY_TO_DIRECTION.put(KeyEvent.VK_DOWN, Direction.DOWN);
		KEY_TO_DIRECTION.put(KeyEvent.VK_LEFT, Direction.LEFT);
		KEY_TO_DIRECTION.put(KeyEvent.VK_RIGHT, Direction.RIGHT);
	}

	private final GameWorld world;
	private final Canvas canvas;
	private final Timer gameLoopTimer;

	public GameController(GameWorld world, Canvas canvas) {
		this.world = world;
		this.canvas = canvas;
		this.gameLoopTimer = new Timer(TICK_MILLIS, this);

		canvas.setFocusable(true);
		canvas.setFocusTraversalKeysEnabled(false); // let us receive TAB
		canvas.addKeyListener(this);
	}

	public void start() {
		gameLoopTimer.start();
		canvas.requestFocusInWindow();
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		world.update(canvas.getSize());
		canvas.repaint();
	}

	@Override
	public void keyPressed(KeyEvent e) {
		Integer direction = KEY_TO_DIRECTION.get(e.getKeyCode());
		if (direction != null) {
			world.steerSelected(direction);
		}
	}

	@Override
	public void keyReleased(KeyEvent e) {
		if (e.getKeyCode() == KeyEvent.VK_TAB) {
			world.selectNext();
		} else if (KEY_TO_DIRECTION.containsKey(e.getKeyCode())) {
			world.releaseSelected();
		}
	}

	@Override
	public void keyTyped(KeyEvent e) {
	}
}
