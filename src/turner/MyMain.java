package turner;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class MyMain {

	public static void main(String[] args) {
		SwingUtilities.invokeLater(new Runnable() {
			public void run() {
				GameWorld world = new GameWorld();
				world.addGameObject(new Type_A_GameObject(500, 50));  // first = selected by default
				world.addGameObject(new Type_B_GameObject(100, 200));
				world.addGameObject(new Type_C_GameObject(150, 350));
				world.addGameObject(new Type_D_GameObject(300, 500));

				Canvas canvas = new Canvas(world);
				GameController controller = new GameController(world, canvas);

				JFrame frame = new JFrame("Game World");
				frame.setSize(800, 800);
				frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
				frame.add(canvas);
				frame.setVisible(true);

				controller.start();
			}
		});
	}
}
