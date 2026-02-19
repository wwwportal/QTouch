package qtouch;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Main entry point for the QTouch card game application.
 * This class initializes the MVC components and launches the GUI on the Event Dispatch Thread.
 *
 * @author Yassine Amraoui
 * @version 1.0
 */
public class QTouchGUI extends JFrame {
	/** Serialization identifier for this JFrame. */
	private static final long serialVersionUID = -6784904236778611860L;

	/**
	 * Private constructor to prevent instantiation.
	 * This class only contains a static main method.
	 */
	private QTouchGUI() {
		// Private constructor - this class is not meant to be instantiated
	}

	/**
	 * Application entry point. Creates the Model-View-Controller components,
	 * initializes a new game, and displays the GUI window.
	 *
	 * @param args command-line arguments (not used)
	 */
    public static void main(String[] args) {
    	SwingUtilities.invokeLater(() -> {
        	QTouchModel model = new QTouchModel();
        	QTouchController controller = new QTouchController(model);
        	QTouchView view = new QTouchView(model, controller);
        	view.createGUI();
        	controller.newGame();
        	view.updateFromModel();
    	});
    }
}
